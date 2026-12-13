# AIVox Studio

Offline-first, editable Android music production workspace.

**Current status:** M0 Android foundation is in place; an early M1 piano-roll interaction prototype is being added. The app currently supports an in-memory 16-step note grid, tempo adjustment, and a transport-state preview. It supports local `.aivx` save/autosave and an early streaming sine-instrument preview through PLAY/STOP. The audio preview is not yet a complete multitrack DAW engine. MIDI import/export, vocal synthesis, and local AI models are not implemented.

## Build and download

1. Open the repository's **Actions** tab.
2. Select **Android Debug** and open the latest successful run.
3. Download the `aivox-debug-apk` artifact.
4. Extract the ZIP to access the debug APK.

Builds run remotely in GitHub Actions; Android Studio and a local terminal are not required.

## Project map

- `docs/OPEN_SOURCE_AUDIT.md`: upstream DAW/audio-engine review and reuse plan.
- `docs/BRAND_AND_UI.md`: restrained graphite/slate design system.
- `docs/ASSET_PROVENANCE.md` and `THIRD_PARTY_NOTICES.md`: asset and license tracking.

- `android/`: Kotlin Android application and Gradle configuration.
- `docs/`: architecture, roadmap, project format, compatibility, and testing.
- `.github/workflows/`: cloud build and APK artifact workflow.
- `CHANGELOG.md`: project changes.

## Principles

Editable project data is the source of truth; audio is a render output. Changes should be incremental, tested, documented, and non-destructive. Model weights and unlicensed voicebanks are not stored in Git.

## License

No project-wide license has been selected. Third-party models, datasets, soundfonts, and voicebanks require individual license review.
