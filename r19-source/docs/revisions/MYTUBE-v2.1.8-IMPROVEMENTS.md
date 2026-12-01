# MyTube v2.1.8 — Offline Vault & XY AUTO

- Toggle three categories directly in the Offline Vault: Auto-saved Videos,
  Downloaded Videos, Audio Downloads (both portrait and landscape).
- Auto-save provenance is persisted through queue, history and Offline Vault data.
  Legacy videos have no reliable provenance and appear under Downloaded Videos.
- Genuine video frames are generated as local JPEG thumbnails, cached in app storage;
  existing downloaded files are supported by on-demand backfill.
- Missing or unsupported local frames fall back to existing YouTube thumbnails,
  then a visible video icon; audio shows an audio icon.
- XY AUTO EQ remains the only EQ: a separate Car Settings action is available
  on the floating toolbar and inside player settings.
- If Car Settings cannot be discovered, the on-device manual app chooser appears.
- The manufacturer Sound Settings screen can only float if supported by firmware;
  Android forbids opening private or permission-protected OEM activities.
- No ADB or root required. No replacement/in-app equalizer.
- Not Android-compiled or device-verified: run the provided Windows compiler.
