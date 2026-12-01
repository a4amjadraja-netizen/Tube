# R11 targeted Kotlin compilation repair

Windows R10 log: both Kotlin tasks failed at PlayerScreen.kt:4925:60.
Replaced Int * Dp with Dp * Float. All theme layouts, playback and offline features are unchanged.
Version 120 / 2.1.8-r11. Existing preview application ID and signing key policy unchanged.
Windows builder checks the corrected expression before Gradle and reuses a verified R10 Whisper model where present.
Full Android compile and device validation still required.
