# R19 release acceptance contract

All nine approved requirements are required for the final release. An APK compiling successfully is not sufficient to declare completion.

| Requirement | Evidence / remaining acceptance |
|---|---|
| Eight distinct themes, complete screen coverage | Each featured profile must have a distinct home and watch presentation. Inspect home, search, player, queue, downloads, history, settings, dialogs, menus, PiP and error states. |
| YouTube mobile and desktop visual parity | Compare actual screens against current reference captures at identical sizes, including fonts, search and navigation. Do not claim exact parity from source inspection. |
| Central theme engine and customization studio | Verify persisted settings, live preview, day/night, accent, radius, spacing and migration after restart. |
| Professional typography, icons, spacing, hierarchy | Inspect screenshots and contrast at default and enlarged font scales. |
| Redesigned search, navigation and player | Verify focus, keyboard, voice, suggestions, back, scrolling, player and queue layout. |
| Dedicated automotive, tablet, TV, portrait, landscape | Validate phones in both orientations, tablets, TV D-pad and XY Auto head unit. |
| Smooth animations and performance | Verify loading and control transitions, disable motion in performance mode, measure scrolling and playback; advanced blur and video-derived lighting remain unimplemented. |
| Existing functions preserved | Run existing regression suite and device tests for downloading, offline playback, quality, history, account, background audio, PiP and playback continuation. |
| ARM64 and Universal APKs | Both variants compile, tests pass, signatures and alignment pass, actual ABIs and checksums verified. |

No final release or main branch merge solely on CI success. Record visual/device evidence and signing limitations. Preserve R18 and existing user data. R19 candidate uses debug signing; compatibility with an installed R18 APK is not established.
