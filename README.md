# AIVox Studio

Offline-first, editable Android music production workspace.

**Current status:** M3 multitrack foundation is under active validation. The app has a V2 `.aivx` format with up to 16 independent MIDI instrument tracks, V1 single-pattern migration, per-track piano rolls, volume/pan/mute/solo controls, autosave, and a mixed stereo AudioTrack preview. This is an early production prototype, not a finished DAW: physical-device audio validation, a dedicated arrangement timeline, undo/redo, MIDI import/export, WAV export, vocal synthesis, and local AI models remain unimplemented.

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
