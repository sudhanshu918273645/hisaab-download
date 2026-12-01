# Hisaab release guide

## Permanent download link

```
https://github.com/sudhanshu918273645/hisaab-download/releases/latest/download/hisaab.apk
```

Ye link **kabhi nahi badalta**. Har nayi release ke baad wahi link naya APK deta hai.

---

## Naya version kaise bhejein

```powershell
cd C:\Users\ACER\Projects\Hisaab
.\release.ps1 -Version 1.0.1 -Notes "Kya naya hai, ek line me"
```

Script ye sab khud karta hai:

```
versionCode +1  ->  versionName = -Version  ->  tests  ->  signed release APK
       ->  GitHub Release publish  ->  version bump commit + push
```

Publish hone ke baad purane install wale users ko app kholte hi update dialog milta hai.

---

## Users ko kya dikhta hai

| Situation | Behaviour |
|---|---|
| Naya version hai | App khulte hi dialog (din me max 1 baar check) |
| "Baad me" dabaya | 3 din tak chup |
| "Update" dabaya | Download -> system installer -> khata safe |
| Internet nahi | Kuch nahi dikhta, koi error nahi |
| Profile -> "Check for updates" | Turant force check |

---

## Release ke baad checklist

1. `releases/latest` pe naya tag dikh raha hai
2. APK download ho raha hai (7-8 MB)
3. Purane app ke upar install ho raha hai (uninstall nahi maangta)
4. Khata data waisa hi hai

---

## ⚠️ Keystore (sabse important)

```
keystore/hisaab-release.jks
```

- Ye file **kabhi git me commit nahi hoti** (`.gitignore` me hai)
- Backup: Google Drive + pendrive, dono jagah
- **Kho gayi to app kabhi update nahi hoga** — naya package name lena padega aur saare users chale jayenge

Password aur alias: `keystore/CREDENTIALS.txt`

---

## Signing CI me kaise chalti hai

GitHub Actions is account pe **disabled** hai, isliye release local machine se hoti hai.
`.github/workflows/build-apk.yml` rakha hua hai — agar Actions kabhi enable ho jaye to wahi
pipeline kaam karegi (secrets already set hain: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`,
`KEY_ALIAS`, `KEY_PASSWORD`).

Local build ke liye signing values `keystore.properties` se aati hain (gitignored).

---

## Common problems

| Problem | Reason | Fix |
|---|---|---|
| "App not installed" | APK kisi doosri key se signed | Wahi keystore use karo, uninstall mat karwao |
| Update dialog nahi aaya | 24 ghante ka window, ya "Baad me" | Profile -> Check for updates |
| Download fail | Internet nahi / GitHub down | Dobara try, error message dikhega |
| Install blocked | "Install unknown apps" off | Dialog settings khol dega, ON karo |
| Play Protect warning | Sideloaded APK | "Install anyway" — normal hai |

---

## Version rules

- `versionName` badhna **zaroori** hai, warna app ko update nahi dikhega
- `versionCode` har build me +1 (script karta hai)
- Tag format: `v1.2.3` (app `v` hata ke compare karta hai)
