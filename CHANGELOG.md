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

## Unreleased — M2 project workflow and playback hardening

- Connected the local project library to the Compose UI: create, list/open, rename, duplicate and delete projects.
- Replaced the single hard-coded project file flow with per-project `.aivx` files and debounced background autosave.
- Added piano-roll long-press note-length editing while preserving the 16-step model bounds.
- Updated AudioTrack preview to request the Android device's output sample rate and low-latency performance mode; reduced render block size and guarded AudioTrack release while the writer thread is still active.
- Reviewed Resound's Apache-2.0 draft/recovery implementation as a design reference only. No Resound code or dependency was imported.
- Physical playback quality, lifecycle interruption and audio routing still require testing on a real Android device.

## Unreleased — M3 multitrack foundation

- Added V2 `.aivx` multitrack archive with independent track IDs, names, colors, waveforms, volume, pan, mute, solo and note data.
- Added in-memory migration from V1 `notes.csv` projects into a default instrument track; saving writes V2.
- Added a 16-track / 100,000-note safety limit and archive-entry validation.
- Added a pure mute/solo render policy with unit tests.
- Reworked the main screen for per-track selection, add/remove/rename, per-track piano roll, volume/pan and mute/solo.
- Reworked streaming playback to mix audible tracks into one stereo AudioTrack stream.
- MixForge timeline/mixer/model inspected as architecture references; no UI or model code copied. Existing DSP adaptation remains credited under MIT.
- Physical device audio, interruption, thermal and long-session tests are still required.
