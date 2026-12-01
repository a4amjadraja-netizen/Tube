# MyTube v2.1.3 · Auto quality and Offline Vault continuation

- Auto quality downshifts on stalls even on low-resource devices.
- Downshifts may occur after 6–9 seconds; upgrades require 24+ seconds of stable readings and at least 35 seconds since the last switch.
- Next/previous controls in downloaded videos follow actual local files; no online fallback.
- Uses the same existing AUTO_NEXT/LOOP_CURRENT/EPISODES control.
- Source is experimental until compiled and tested on Android.
- IMPORTANT: full cache-to-Offline-Vault promotion is NOT implemented by this patch. Existing yt-dlp automatic downloads may still download again.
- Extracted progressive URL changes still reinitialize the stream; true seamless YouTube-equivalent ABR needs a multi-representation HLS/DASH manifest.
