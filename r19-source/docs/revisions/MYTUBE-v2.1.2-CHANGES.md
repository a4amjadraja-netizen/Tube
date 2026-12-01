# MyTube v2.1.2 changes

- Dedicated **Force Portrait** toggle directly next to native-player Fullscreen, also in Player Settings. Both are independently switchable. Sensor rotation resumes on unlock, the existing Rotate control remains available, and original orientation is restored on exit. PiP is exempt from orientation locking.
- Infinite-feed continuation: separate cursor epochs allow pagination after the 360-card rolling window reaches constant length. Duplicate-only search pages are skipped in bounded batches; the provider's real end-of-feed cursor remains authoritative.
- Mobile feed, TV shelves, movie/collection lanes, desktop grid, category list, compact list and cinema rows can request more results when scrolling. Static 12-item and 3-row display caps have been removed in favour of virtualized viewports.
- Across all themes, the top toolbar respects Android safe-drawing insets, including landscape cutouts and punched-camera areas, and avoids duplicate status padding.
- YouTube Desktop theme text receives a stronger font scale; media titles and metadata have larger minimum sizes, improved line spacing and safer contrast against card surfaces.
- Based on verified MyTube v2.1.1 source commit f85814ebe375d1f0c1fbdedc75347d218e928ac2.

**Status:** source upgrade, not a device-tested APK. Run the GitHub workflow to compile and validate both APKs. Force Portrait is available in the native player and web-player overlay; an embedded video may temporarily hide app overlays during its own HTML fullscreen mode. The preview uses package `com.aistudio.tubedeck.kxmvd.preview212`, distinct from the old preview, because the other GitHub account has a different signing key.
