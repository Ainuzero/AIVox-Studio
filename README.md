# AIVox Studio

Offline-first, editable Android music production workspace.

**Current status: M0 foundation.** This milestone establishes a Kotlin/Jetpack Compose Android application shell, a versioned project-metadata model, baseline tests, documentation, and a GitHub Actions debug APK workflow. It is not yet a functional DAW: MIDI editing, audio playback, vocal synthesis, local AI inference, and audio export are future milestones.

## Build and download

1. Open the repository's **Actions** tab.
2. Select **Android Debug** and open the latest successful run.
3. Download the `aivox-debug-apk` artifact.
4. Extract the ZIP to access the debug APK.

The build is intended to run remotely in GitHub Actions; no Android Studio or local terminal is required.

## Project map

- `android/`: Android app and Gradle configuration.
- `docs/`: architecture, roadmap, project format, compatibility, and testing.
- `.github/workflows/`: cloud build and test workflows.
- `CHANGELOG.md`: meaningful project changes.

## License

No project-wide license has been selected yet. Third-party models, datasets, soundfonts, and voicebanks require individual license review.
