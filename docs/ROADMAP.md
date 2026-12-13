# Roadmap

- [x] M0 — Android starter, project metadata baseline, unit tests, cloud debug build definition.
- [~] M1 — Early prototype: 16-step piano roll note toggling, tempo controls, and transport-state UI. Remaining: persistence, tracks, real transport, MIDI import/export, undo/redo, autosave.
- [~] M2 — Streaming sine-instrument preview is connected to PLAY/STOP; MIT-credited oscillator/envelope/drum primitives adapted from MixForge. Remaining: multitrack rendering, drum UI, metronome, WAV export, low-latency engine evaluation.
- [ ] M3 — Vocal tracks, lyric/note editor, Japanese phonemizer, expression curves.
- [ ] M4 — Voicebank import and tested vocal rendering; neural synthesis research.
- [ ] M5 — Local model runtime and model manager with resource/license reporting.
- [ ] M6 — Prompt-to-editable symbolic composition.
- [ ] M7 — Lyric alignment, phoneme timing, vocal direction, scoped regeneration.
- [ ] M8 — Mixer, effects, automation, export, backup.
- [ ] M9 — Memory, latency, battery, thermal, recovery, and release validation.

A milestone is complete only when implementation and tests exist and relevant CI checks pass. M0 remains pending until a successful APK artifact is verified. M1 is explicitly partial until persistence, MIDI exchange, and functional transport are implemented.
