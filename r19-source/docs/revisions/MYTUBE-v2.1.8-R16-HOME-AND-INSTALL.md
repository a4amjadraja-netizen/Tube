# R16 — Home, downloads and installation diagnostics
- Download Library and Queue open in tile mode by default; explicit list mode remains available.
- Library tiles use adaptive columns, 16:9 art, 14sp wrapped titles, duration badges and weighted metadata.
- YouTube Classic on non-TV devices uses the lazy, responsive feed with category chips and full-width portrait art. Desktop feed retains its adaptive grid. Titles use Android SansSerif, 16sp/22sp, medium weight; metadata 13sp/18sp. Other theme layouts and explicit list/tile controls remain available.
- R13 and R15 AndroidManifest.xml identical; Gradle application ID, preview suffix, minSdk, targetSdk, signing config, ABI filters and legacy native packaging unchanged. R16 increments version to 125, keeps existing local signing key.
- Builder verifies Android 7.0+ signature compatibility, minimum/target API, native ABI set, package version, alignment and copied SHA-256. Saves per-APK signing and badging reports for troubleshooting.
- Actual Windows compilation and XY Auto installation not executed in this environment. No guarantee of exact visual parity or resolved installation failure without the failed APK/device test.
