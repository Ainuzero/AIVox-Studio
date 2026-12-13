# AIVox Studio — Master Specification

## Product goal
Build an offline-first Android DAW where generated music remains editable as structured project data. Audio is a render output, not a substitute for MIDI, lyrics, arrangement, or automation.

## Principles
- Local-first inference; no mandatory paid AI APIs.
- Non-destructive, region-scoped regeneration.
- Versioned project format and explicit migration.
- Audio processing and inference never block the UI thread.
- Model weights and unlicensed voicebanks never enter Git.
- Feature claims must match tested implementation.

## M0 baseline
A minimal Kotlin/Compose application, validated project metadata, unit tests, documentation, and remote debug APK workflow. M0 does not implement DAW editing or audio functionality.
