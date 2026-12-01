# MyTube v2.1.8 R5 — Offline Vault visibility correction

- Open the app labeled MyTube 2.1.8 R5 Preview. Its package remains com.aistudio.tubedeck.kxmvd.preview218; version code 114; version name 2.1.8-r5.
- Open Offline Vault, not Pending/Queue or Activity/History. Show 3 Categories is pinned in the top header: inline on wide landscape, immediately below the title on portrait or narrow layouts. Its entire labeled row is switchable, including D-pad/keyboard interaction. Default ON on first R5 launch; later choices persist in the R5 preference.
- Three group headings remain visible for an empty vault. Each media item is assigned to exactly one group. Legacy items with no autoSaved flag are treated as manual downloads, not guessed to be automatic.
- Portrait stacks groups; landscape places them in three independently scrolling columns, with horizontal scrolling if the available width is too narrow. List/tile view and existing file operations are retained.
- Local video preview recovery tries multiple frame positions, validates cached JPEGs and bounds cache growth. Corrupt/unsupported or inaccessible media may still need the existing thumbnail/icon fallback.
- Existing EQ and separate XY AUTO Car Settings shortcuts remain unchanged.
- No media database migration or deletion. R5 updates the R4 preview only when signed with the same debug certificate. Original production/older package remains separate; do not uninstall it to install the preview.

Validation here: actual pure Kotlin classification compiled and executed successfully; all modified Kotlin files passed Kotlin compiler PSI syntax parsing; both embedded source input copies were identical. Full Android/Compose compilation, APK verification and target-device layout tests still require the Windows builder/device. No APK is claimed as already compiled.
