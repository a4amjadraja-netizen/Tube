# MyTube v2.1.7 — XY AUTO original EQ autodiscovery, no ADB

- The in-app graphic EQ is no longer offered in Player Settings.
- No internal Android `Equalizer` DSP is attached to the Media3 player audio session.
- Car native player controls display a one-tap **XY AUTO EQ** button.
- Tries OEM freeform-window launch bounds only if Android advertises that feature;
  when unsupported, opening OEM Car Settings remains fullscreen (with video
  PiP through existing player lifecycle where available).
- If only the Car Settings launcher is exported, users open Sound Settings
  there; Android cannot navigate a vendor-internal screen via generic intents.
- When player chrome hides, a small accessible floating XY EQ shortcut remains.
- The first tap automatically scans launchable OEM sound and car-settings activities.
- Unambiguous Sound Settings screens launch without setup, and the choice is remembered.
- When multiple OEM candidates exist, a one-time in-app chooser allows selection.
- No ADB, root, accessibility service, or manually entered component is required.
- Dedicated manual shortcut icon, manual in-player selection and reset/relink functionality.
- Optional complete accessible-app list lets users choose unusually named OEM Car Settings apps.
- MyTube NEVER falls back to a generic Android EQ or its old internal equalizer.
- XY AUTO 8227L firmware differs: manufacturer EQ launch depends on an exported Activity.
  If the Activity is non-exported, Android prevents third-party launch without OEM support.
- All previous v2.1.4 readability, movable toolbar, portrait, offline autoplay, and
  conservative Auto quality patches remain included.
- Android compilation and physical-device verification are still required.
