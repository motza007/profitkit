# ProfitKit v1.0.0 — QA & Release Verification Report

- **Package ID:** `com.pmdeveloper.profitkit`
- **Target SDK / Compile SDK / Min SDK:** `36` / `34` / `26`
- **Design System:** Olive-Silk Light (`#F4FAF6`) + Emerald (`#059669`) 2.5D Satin Slab Frosted Liquid Glass (EN/TH 1-tap toggle, Light default + Dark toggle, `ic_menu` drawer)
- **Monetization:** Play Billing `8.0.0` (`profitkit_pro_lifetime` `฿79` / `$2.49`) + AdMob Rewarded 24h Pass (`ca-app-pub-9345246520898076/4965434839`) + UMP `3.1.0`

## Verification Evidence
- **Host Unit Tests:** `HostProfitKitTest` (`-ea`) — **3/3 PASSED** (Shopee/TikTok/Lazada GP & VAT fee math, 20% target margin min-price solver, pure-Java `.xlsx` workbook export).
- **Gradle Release Build (`8.14` / AGP `8.7.2`):** `assembleRelease bundleRelease --no-daemon` -> **BUILD SUCCESSFUL** (51 tasks, R8 `minifyEnabled true` + `shrinkResources true`).
- **Signed AAB (`release_out/profitkit-release.aab`):** `4,371,485` bytes — `jarsigner -verify` **jar verified** (`CN=PM Developer, OU=Apex Studio`).
- **16 KB APK (`release_out/profitkit-release.apk`):** `2,582,071` bytes — `zipalign -c -P 16 4` exit `0`, `apksigner verify` exit `0` (SHA-256 `dfb5442fd827b6ce29ae48f622b91360777d9e91dab586323d8111e04aa59d4a`).
- **Device Status:** Emulator/BlueStacks ADB unavailable during morning run (`bst.enable_adb_access=0`, MIUI `INSTALL_FAILED_VERIFICATION_FAILURE` on locked `220333QAG`); host profit math, `.xlsx` writer & Gradle/R8/16KB gates 100% verified.
