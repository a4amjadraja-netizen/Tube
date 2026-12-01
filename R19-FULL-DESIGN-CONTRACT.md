# MyTube R19 — complete approved visual design contract

The complete detailed visual overhaul approved in the project chat is the acceptance baseline. The R19 branch is a candidate and must not be called final solely on successful compilation. No functional regression or loss of user data is acceptable.

## Featured experiences
- YouTube Classic: native mobile layout, familiar search suggestions/results/back, text hierarchy, thumbnails, navigation and player recommendations. Compare actual screenshots at fixed portrait and landscape sizes.
- YouTube Desktop Pro: authentic desktop-style grid, compact rail and search, independently scrolling wrapped-title sidebar, adjustable player/queue proportions and keyboard navigation.
- Smart TV Pro: horizontal shelves, focus restoration, D-pad navigation, focus feedback and cinematic player.
- Cinema Premium: featured artwork, editorial text, cinematic rows, atmospheric gradients, refined transport controls.
- Aurora Glass: layered translucent panels, atmospheric accents and floating navigation. Genuine bounded blur still needs implementation/validation; do not equate tonal gradients with blur.
- AMOLED Infinity: true black canvas, borderless thumbnails by default, compact media library, high-contrast typography.
- Material Expressive: rounded featured composition, dynamic system accent on supported Android, expressive motion and adaptive layouts.
- DriveDeck Automotive Pro: compact landscape composition, generous touch targets, readable day/night options, low-cost effects, no distracting animated previews by default. Real XY Auto testing required.

## Full interaction requirements
- Responsive card/thumbnail geometry and type scale, consistent icon family, spacing and elevations; full titles readable. Avoid cropped controls or search covering content.
- Portrait content-first layout; landscape rail, compact search and independent watch queue; tablet/TV/car layout policies; preserve manually selected navigation positions.
- Theme Studio: selectable presets, meaningful live preview, light/dark/system, accent, roundness, compact/comfortable/spacious, motion/ambient, reset, font scaling, navigation placement, sidebar position, thumbnail proportions, performance tiers.
- Motion: thumbnail-to-player transition, theme crossfade, skeletons, sliding settings, TV focus scaling, collapsing toolbar/search, expanding mini-player, download progress and tactile feedback. Each must be tested with reduced motion and disabled effects.
- Ambient playback: optional frame-derived tint, not just a static color; no sampling in blackout, PiP, full-screen or car mode; no second decoder. Native frame sampling is a candidate and needs device validation; web-player parity is not established.
- Performance: low-cost static fallback, balanced effects, premium effects with selective animation/blur; thumbnail cache and adaptive layouts always preserved. Validate frame timing, memory, battery and thermal behavior on constrained devices. No claim of benchmark success without measurements.
- Apply to home, search results, suggestions, player, side playlist, offline vault, downloads, history, settings, dialogs, menus, mini-player and error screens. Preserve active playback, queue and preferences through appearance changes.

## Evidence and delivery
Run all existing and new regression tests. Verify both APK variants, ABIs, signatures, alignment and SHA-256. Capture and inspect representative actual screenshots and behavior across all eight themes, both orientations, tablet, TV and XY Auto; explicitly record gaps. Keep R18 main/release intact until accepted. Debug keys from separate CI runs may differ: do not claim in-place update compatibility or advise uninstalling without a backup. The reference images in the chat were inspiration, not screenshots of implemented MyTube. Pixel-level YouTube parity is a target requiring reference comparison, not established by compilation.

## Candidate limitations
The complete animation suite (shared-element transitions, theme crossfade, collapsing toolbar, mini-player motion, tactile feedback), true glass blur, configurable thumbnail proportions, Studio-wide sidebar controls, and comprehensive UI/device comparison remain release blockers unless separately implemented and verified. Do not downgrade these requirements to optional polish.
