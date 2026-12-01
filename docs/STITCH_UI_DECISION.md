# Stitch UI adoption — decisions

Source (owner-made, Stitch export): `D:\downloads\stitch_new_project (1)\stitch_new_project`

## What was reviewed
- `home_dashboard/{screen.png,code.html}`
- `parties_customers_directory/{screen.png,code.html}`
- `party_ledger_transaction_detail/{screen.png,code.html}`
- `hisaab_pin_lock_light_pro/{screen.png,code.html}`
- `vyapar_ledger/DESIGN.md` (palette, type scale, radii, elevation, component notes)
- `vyapar_ledger_brand_logo/screen.png` (shield + ₹ + amber spark on deep teal)

The exported HTML/CSS is a **visual reference only**. It cannot be dropped into a Compose app;
every piece must be rebuilt with Compose and existing tokens/components.

## Owner decisions (locked, do not re-ask)
1. **Target look = Stitch screens.** Clean corporate-fintech card layout: white cards on slate
   canvas `#F8FAFC`, deep emerald hero `#004D40 → #00796B`, amber `#F59E0B` for the voice FAB,
   16dp card radius, 48dp search, 64dp bottom nav with a mint selected pill.
2. **Remove false claims.** No "Auto Sync", "100% Synced", "Cloud", "Bank-grade vault",
   "256-bit SSL", "RBI compliant", "4.9 Trusted", "Live Auto-Sync On". Hisaab is offline-first
   and has no INTERNET permission. Replace with a plain "Sirf aapke phone me" line.
3. **English is the default UI language.** The owner does not read Hindi. Keep `values-hi/`
   for future use, but the app must open in English. Onboarding language step should default
   to English, not Hindi.
4. **Drop ruled paper and the likhai write-in motion entirely.** No decorative paper texture,
   no write-in reveal on save. Keep only short functional motion (press scale, screen fade).
5. **Adopt the new logo.** Original shield + ₹ + amber spark. Use it for the launcher icon,
   splash mark and any brand slot. Do not copy artwork from any other khata app.

## Not in V1 — show nothing or a disabled placeholder
QR Scan, Request UPI, Bulk SMS, WhatsApp reminder sending, PDF export, voice-note entries,
real-photo avatars, "Settle karein", "Trusted 4.9", cloud backup status. The owner may add
them in later steps; until then they must not appear as working features.

## Hard constraints that stay
- Money is `Long` paise through `MoneyFormat`; never Double/Float. Indian grouping.
- `net = Σ GAVE − Σ GOT`; positive = "You will receive", negative = "You will pay", zero = settled.
- Room + SQLCipher, no mocks. Hilt, Coroutines/Flow, WorkManager where already used.
- `HisaabScaffold` for every screen; tokens + `stringResource` in both locales.
- 48dp touch targets, 200% font scale must not clip amounts, AA contrast, reduced motion.
- No new dependency without asking. No INTERNET permission.
- All 118 tests stay green; no test deleted or weakened.

## Typography note
Stitch specifies Plus Jakarta Sans (UI) + Inter (numbers). Plus Jakarta Sans has no Devanagari
coverage, and the owner wants English by default. Reuse the already bundled **Mukta + Manrope**:
they give the same clean feel, support Hindi if it is ever enabled, and are already contrast/AA
verified. Bundling new fonts would need a separate approval.

## Order of work
1. Finish Step 6 completely (Slice 6 strings, final build, 118 tests, device verification).
2. Then create a new UI slice that maps the four Stitch screens onto the existing feature folders,
   using subagents per screen (Dashboard, Parties, Ledger, Lock) and a shared token/logo owner.
