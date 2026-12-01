# MyTube 2.1.8 R18 — Android source

Repository-root edition of the R18 Search Workspace release. The application source, resources, tests, Gradle wrapper, dependency versions and app identity are preserved from R18. The preview label has been corrected from R17 to R18. Previous revision notes are under `docs/revisions/`.

## GitHub build (ARM64 and Universal)

1. Create a repository (private recommended). Extract this ZIP and upload its **contents**, including `.github` and `.gitignore`, to the repository root. Do not upload the ZIP itself. Alternatively use Git locally: `git init -b main`, `git add .`, `git commit -m "Import MyTube R18"`, add your remote and push.
2. If you need updates over an existing preview APK, configure the signing key **before** building (see below).
3. Open **Actions → MyTube R18 Android APKs → Run workflow**. Pushes to `main` or `master` also trigger a build. If GitHub disables workflows, enable them in Actions settings first.
4. Open the successful run and download `MyTube-R18-ARM64` or `MyTube-R18-Universal` from Artifacts. Extract the artifact ZIP to obtain the APK and verification reports.

CI installs SDK 36 / build-tools 36.0.0, prepares and checksum-verifies the offline Whisper model, runs variant unit tests, builds each APK sequentially, and checks signatures, alignment, package identity, version, API levels and native ABIs before upload. Dependencies and model download need internet access. No GitHub workflow run has been executed in the packaging environment.

## Signing and XY Auto

The original preview package ID `com.aistudio.tubedeck.kxmvd.preview218`, minSdk 24, targetSdk 36 and ABI filters are retained. ARM64 is `arm64-v8a`; Universal includes `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64`. Use Universal for the XY Auto on which R13 Universal worked. Installation over R13 requires the same signing certificate. Keep the working installation and data intact.

For a stable preview signing identity, add a repository Actions secret named `MYTUBE_PREVIEW_KEYSTORE_BASE64` containing the base64-encoded **original** Windows `%USERPROFILE%\.android\debug.keystore`. The preview Gradle configuration expects alias `androiddebugkey` and store/key password `android`. On Windows PowerShell, the following copies the encoded key directly to the clipboard; paste into the GitHub secret field, then clear the clipboard. Never commit or post the key.

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$env:USERPROFILE\.android\debug.keystore")) | Set-Clipboard
```

Without that secret, CI uses a runner-local preview signing key. It may install as a fresh preview but cannot be assumed to update an existing installation or a future CI build. Production signing uses the separate `MYTUBE_RELEASE_*` inputs defined in `app/build.gradle.kts`; CI builds preview APKs only. No private signing key or OAuth client secret is included. The existing public OAuth client ID is retained; Google sign-in needs the matching Android package/certificate registration in Google Cloud. See `OAUTH_SETUP.md` (historical registration details).

## Local development

Open the repository root in Android Studio with JDK 17 or 21, Android SDK 36 and build-tools 36.0.0. The Gradle wrapper is included. Linux/macOS developers with curl and sha1sum can prepare the model and build using:

```bash
bash scripts/prepare-model.sh
bash gradlew :app:testArm64DebugUnitTest :app:assembleArm64Debug
bash gradlew :app:testUniversalDebugUnitTest :app:assembleUniversalDebug
```

On Windows, the separate R18 self-contained BAT remains the recommended automatic build route. For manual Gradle builds, download the model to `app/src/main/assets/models/ggml-tiny-q5_1.bin` using the URL and SHA-1 in `scripts/prepare-model.sh`, verify it and run `gradlew.bat` with the same tasks. The model is intentionally excluded from Git and downloaded at build time.

## Validation and scope

R18 source-policy results are recorded in `docs/R18-source-validation.txt` (original archive, not this restructured package). Git packaging and workflow syntax are checked separately. Actual Android compilation, Google sign-in, physical-device behavior and XY Auto installation still require a successful build and testing. See `THIRD_PARTY_NOTICES.md` before distribution. Historical documents may describe earlier versions; this README and the current Gradle configuration supersede their build instructions.
