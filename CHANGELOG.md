# Changelog

## Unreleased
- Initialize the Android Kotlin and Jetpack Compose application shell.
- Add validated project metadata and MIDI-note models with JVM unit tests.
- Add an interactive 16-step piano-roll prototype, tempo controls, and transport-state preview.
- Add GitHub Actions debug build and APK artifact workflow.
- Add architecture, roadmap, project-format, compatibility, and testing documentation.

## Unreleased — M2 foundation

- Added a local project-library service with create, list, open, save, rename, duplicate and delete operations using opaque project IDs.
- Made `.aivx` archive replacement atomic to reduce the risk of losing an existing project during save.
- Added unit tests for project-library lifecycle and path-safety behavior.
- Adapted MixForge's MIT-licensed oscillator, envelope, equal-power panning and synthesized drum primitives; attribution and license text are recorded in `THIRD_PARTY_NOTICES.md`.
- Added a streaming Android `AudioTrack` preview backend and connected the piano-roll PLAY/STOP controls to sine-instrument playback.
- This remains an M2 prototype: no multitrack mixing, drum UI, MIDI file exchange, Oboe backend, or final low-latency claim yet.
