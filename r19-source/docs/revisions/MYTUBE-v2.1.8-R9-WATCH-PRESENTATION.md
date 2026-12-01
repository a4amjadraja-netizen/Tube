# R9 watch presentation upgrade (preview version 118)

## Implemented in the existing R8 app
- Desktop watch helper asset: landscape viewport, independent secondary scroll, full titles, separate DOM player and playlist/recommendations readiness, explicit retry without reloading the page. Native YouTube controls own mode, autoplay, buffering, and quality. No timer forces theater mode.
- Standard/Theater command invokes the original website control only on user action. Fullscreen custom view is removed using the captured view reference on exit.
- Native watch presentation policy for all eleven themes: panel width, heading, thumbnail density, artwork/row presentation, portrait ratio, spacing. On sufficiently wide devices (at least 720dp and wider than tall), side companion is enabled for online videos or playlists if companion options are on. Fullscreen and PiP hide the companion. Narrow layouts keep existing fullscreen landscape behavior; portrait uses the lower companion.
- Native recommendation fallback starts after the first frame if enabled; the attempt state no longer cancels its own coroutine. Results are reused for next-video selection and companion lists. Explicit retry available in the empty companion or existing floating cards. No claim of infinite native pagination.
- Native playlist index is highlighted and scrolled into view on change; duplicate IDs use unique index keys; episode and playlist titles wrap.
- R8 home themes, List/Tiles override, single Downloads entry, thumbnail recovery and EQ/car-settings integration retained.

## Validation
Identical R8 embedded and standalone ZIP verified. Four modified/new Kotlin files parsed with Kotlin compiler PSI (syntax only). Eleven distinct watch presentation configurations and landscape/portrait/fullscreen/PiP policy executed using Kotlin/JVM. Desktop JS checked with Node and tested against synthetic DOM fixtures for readiness, queue counts, viewport restoration, no repeated theater clicks, and retry without seeking. Full Android compilation, real YouTube WebView, playback, recommendations/playlist continuation, sign-in, TV remote and head-unit tests remain pending. Android SDK/Gradle dependencies are not installed here. Actual website markup and server behavior can change. Native themes are original theme-specific implementations, not copies of proprietary apps or guarantees of complete parity.
