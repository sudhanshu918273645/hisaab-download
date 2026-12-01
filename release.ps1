<#
    Hisaab release

    Ek command me naya version build + publish:

        .\release.ps1 -Version 1.0.1 -Notes "Voice entry fix"

    Kya karta hai:
      1. versionCode apne aap +1
      2. versionName = -Version
      3. tests + signed release APK build
      4. GitHub Release publish (wahi link jo app check karta hai)
      5. version bump commit + push

    Zaroori: pehle ek baar `git push` kaam karna chahiye
    (credential Windows Credential Manager me saved hai).
#>

param(
    [Parameter(Mandatory = $true)][string]$Version,
    [string]$Notes = ""
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$gradleFile = Join-Path $repoRoot "app/build.gradle.kts"
$apkPath = Join-Path $repoRoot "app/build/outputs/apk/release/app-release.apk"
$ghRepo = "sudhanshu918273645/hisaab-download"

# ---------- validate ----------
if ($Version -notmatch '^\d+\.\d+\.\d+$') {
    Write-Host "Version '1.2.3' format me do (mila: $Version)" -ForegroundColor Red
    exit 1
}

$content = Get-Content $gradleFile -Raw
if ($content -notmatch 'versionCode\s*=\s*(\d+)') {
    Write-Host "versionCode build.gradle.kts me nahi mila" -ForegroundColor Red
    exit 1
}
$oldCode = [int]$Matches[1]
$newCode = $oldCode + 1

$content = $content -replace 'versionCode\s*=\s*\d+', "versionCode = $newCode"
$content = $content -replace 'versionName\s*=\s*"[^"]*"', "versionName = `"$Version`""
Set-Content -Path $gradleFile -Value $content -NoNewline

Write-Host ""
Write-Host "Hisaab $Version  (versionCode $oldCode -> $newCode)" -ForegroundColor Cyan
Write-Host ""

# ---------- build ----------
$env:JAVA_HOME = "D:\tools\rea\jdk\jdk-21.0.13.1+2"
$env:ANDROID_HOME = "D:\Android\Sdk"
Push-Location $repoRoot
try {
    & .\gradlew.bat :app:testDebugUnitTest :app:assembleRelease --console=plain
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Build fail hua - kuch publish nahi hua" -ForegroundColor Red
        exit 1
    }
} finally {
    Pop-Location
}

if (-not (Test-Path $apkPath)) {
    Write-Host "APK nahi bana: $apkPath" -ForegroundColor Red
    exit 1
}
$apkSize = [math]::Round((Get-Item $apkPath).Length / 1MB, 1)
Write-Host "APK ready: $apkSize MB" -ForegroundColor Green

# ---------- github token ----------
$cred = "protocol=https`nhost=github.com`n`n" | git credential fill 2>$null
$token = ($cred | Select-String -Pattern '^password=(.+)$').Matches.Groups[1].Value
if (-not $token) {
    Write-Host "GitHub login nahi mila. Ek baar `git push` chala ke login kar." -ForegroundColor Red
    exit 1
}

$headers = @{
    Authorization          = "Bearer $token"
    Accept                 = "application/vnd.github+json"
    "User-Agent"           = "Hisaab-Release"
}
$uploadHeaders = @{
    Authorization = "Bearer $token"
    "User-Agent"  = "Hisaab-Release"
}
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$apiBase = "https://api.github.com/repos/$ghRepo"
$tag = "v$Version"
if (-not $Notes) { $Notes = "Hisaab $Version" }

# ---------- release ----------
$release = $null
try {
    $release = Invoke-RestMethod "$apiBase/releases/tags/$tag" -Headers $headers
} catch {
    $release = $null
}

if (-not $release) {
    $body = @{
        tag_name         = $tag
        name             = "Hisaab $Version"
        body             = $Notes
        target_commitish = "main"
        draft            = $false
        prerelease       = $false
        # Without this GitHub keeps the previous release as "latest" and no one updates.
        make_latest      = "true"
    } | ConvertTo-Json
    $release = Invoke-RestMethod -Method Post "$apiBase/releases" -Headers $headers -Body $body -ContentType "application/json"
    Write-Host "Release banayi: $tag"
} else {
    Invoke-RestMethod -Method Patch "$apiBase/releases/$($release.id)" -Headers $headers `
        -Body (@{ make_latest = "true" } | ConvertTo-Json) -ContentType "application/json" | Out-Null
    Write-Host "Release pehle se hai: $tag - APK replace kar raha hoon"
}

# purana asset hatao (same naam)
foreach ($asset in @($release.assets)) {
    if ($asset -and $asset.name -eq "hisaab.apk") {
        Invoke-RestMethod -Method Delete "$apiBase/releases/assets/$($asset.id)" -Headers $headers | Out-Null
    }
}

$uploaded = Invoke-RestMethod -Method Post `
    "https://uploads.github.com/repos/$ghRepo/releases/$($release.id)/assets?name=hisaab.apk" `
    -Headers $uploadHeaders -InFile $apkPath `
    -ContentType "application/vnd.android.package-archive"

Write-Host "APK upload: $([math]::Round($uploaded.size / 1MB, 1)) MB" -ForegroundColor Green

# GitHub ignores make_latest at creation time, so the release quietly stays a draft-level
# "not latest" and no user ever sees the update. Patching after the asset is attached is the
# only reliable moment, and it must happen before we tell the world it is live.
Invoke-RestMethod -Method Patch "$apiBase/releases/$($release.id)" -Headers $headers `
    -Body (@{ make_latest = "true"; draft = $false } | ConvertTo-Json) -ContentType "application/json" | Out-Null

$latestTag = $null
for ($attempt = 0; $attempt -lt 5; $attempt++) {
    Start-Sleep -Seconds 2
    $latest = Invoke-RestMethod "$apiBase/releases/latest" -Headers $headers
    $latestTag = $latest.tag_name
    if ($latestTag -eq $tag) { break }
}

if ($latestTag -ne $tag) {
    Write-Host "WARNING: 'latest' abhi bhi $latestTag hai, $tag nahi. Users ko update nahi milega." -ForegroundColor Red
    Write-Host "Fix: gh api -X PATCH repos/$ghRepo/releases/$($release.id) -f make_latest=true" -ForegroundColor Yellow
} else {
    Write-Host "Latest release: $latestTag" -ForegroundColor Green
}

# ---------- commit ----------
Push-Location $repoRoot
try {
    git add app/build.gradle.kts
    git commit -q -m "Release $Version"
    git push -q origin main
} catch {
    Write-Host "Commit/push skip hua (release phir bhi live hai)" -ForegroundColor Yellow
} finally {
    Pop-Location
}

$link = "https://github.com/$ghRepo/releases/latest/download/hisaab.apk"
Write-Host ""
Write-Host "LIVE: $link" -ForegroundColor Cyan
Write-Host "Purani install wale users ko app khulte hi 'Update' dikhega." -ForegroundColor Gray
Write-Host ""
