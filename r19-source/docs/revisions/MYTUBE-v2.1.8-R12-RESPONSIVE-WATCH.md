# MyTube v2.1.8 R12 - Native responsive watch overhaul

Built from the user-provided R11 archive, identical to the embedded R11 BAT payload.

- Theme-aware titles, channel metadata, comments, and rich descriptions; contrast-safe button foregrounds; white retained on dark video surfaces and duration badges.
- Desktop typography no longer inflated; compact native queue header and icon-triggered search, accessible action menu, up-next-first compact presentation.
- Safe-drawing insets applied to native non-fullscreen watch and embedded Web player; draggable split and stacked layouts, independent scroll, saved per-theme preferences, separate portrait/landscape sizing, left/right queue, compact/comfortable options and theater mode with the queue underneath. Fullscreen and PiP retained.
- Supplemental watch-next retrieval after scrolling near the end; results merged/deduplicated by ID and normalized title/duration for display; episode retry and early companion readiness on stream resolution. Genuine user playlist order/indices are preserved. Provider results are finite; server continuation tokens are not implemented. Existing Coil thumbnails and lazy lists retained.
- Version code 121, version name 2.1.8-r12; unchanged preview app ID, signing configuration, playback engine and quality/download implementations. Theme layout changes affect native watch surfaces; the optional actual YouTube desktop website is externally controlled.
- Validation in preparation environment: Kotlin PSI syntax parse of five changed source/test files; standalone compiled Kotlin policy test for 4,604 sizing combinations plus orientation/PiP and duplicate checks. Windows/Gradle/Android runtime verification not performed here; the BAT runs both variants' existing unit tests and APK checks.
