# Roadmap

- [x] M0 — Android starter, project metadata baseline, unit tests, cloud debug build definition.
- [~] M1 — Editable 16-step piano roll, tempo controls, local project format, and transport preview prototype. MIDI import/export, undo/redo and robust transport lifecycle remain open.
- [~] M2 — Local project library (create/open/rename/duplicate/delete), autosave, note-length editing, and streaming AudioTrack preview. Physical-device latency and lifecycle validation remain open.
- [~] M3 — Multitrack project format v2, v1 single-pattern migration, up to 16 independent instrument tracks, per-track piano roll, volume/pan/mute/solo controls, and mixed stereo preview. Remaining: physical-device multitrack validation, track arrangement timeline, velocity editor, undo/redo, and WAV export.
- [ ] M4 — Vocal tracks, lyric/note editor, Japanese phonemizer, expression curves.
- [ ] M5 — Voicebank import and tested vocal rendering; neural synthesis research.
- [ ] M6 — Local model runtime and model manager with resource/license reporting.
- [ ] M7 — Prompt-to-editable symbolic composition.
- [ ] M8 — Lyric alignment, phoneme timing, vocal direction, scoped regeneration.
- [ ] M9 — Mixer effects, automation, export, backup, and recovery.
- [ ] M10 — Memory, latency, battery, thermal, recovery, and release validation.

A milestone is complete only when implementation and tests exist and relevant CI checks pass. M3 remains partial until its latest CI run succeeds and multitrack playback is checked on a real Android device.
