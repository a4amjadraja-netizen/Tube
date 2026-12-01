# MyTube v2.1.4: larger controls and moveable toolbar

- Larger default readable text, player transport targets, video titles and navigation buttons.
- All theme layouts retain their distinct appearance while offering **Auto, Top, Bottom, Left and Right** toolbar positioning.
- Toolbar position is saved as an independent global preference, applied instantly, and can also be changed via the move icon on the toolbar.
- Left/right docking uses real layout space; it never floats over the video.
- Cutout/notch-safe Scaffold and top-bar padding inherited from the v2.1.2 fix.
- Legacy settings migrate to Auto, so old user preferences still work.
- Also includes earlier portrait lock, continued pagination, conservative Auto quality and local-only Offline Vault next.
- No cache-to-Offline Vault promotion yet. APKs require full Gradle compilation and physical-device testing.
