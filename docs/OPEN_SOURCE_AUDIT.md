# Open-source DAW and audio component audit

Audit date: 2026-12-13. This is an integration assessment, not an endorsement of upstream quality or a guarantee that every upstream build works in our CI.

## Product constraints that govern selection

AIVox Studio is an Android-first, offline-first, editable music-production workspace. The core project must remain structured and non-destructive: tempo, meter, tracks, MIDI notes, arrangement, lyrics, phonemes, expression, automation and mix settings are editable data. Audio is a render output. Target device is Infinix GT 30 Pro; the project is developed through GitHub mobile + remote CI, with no local Android Studio or terminal. Local AI must not depend on paid API calls.

## Candidates inspected

| Project | License / platform | Useful pieces | Gaps and integration risks | Decision |
|---|---|---|---|---|
| [MixForge](https://github.com/Rustys90/mixforge) | MIT; Android, Compose | Piano roll, 4-track timeline, mixer/EQ UI, pure-math synth/drums, playback and WAV render | minSdk 29 (AIVox currently targets 26); compileSdk 36; build config pins an offline-only local Maven mirror path; no MIDI import/export; one note per pitch/step cell; AudioTrack static full-loop render is a prototype approach, not our final low-latency engine | Best source to study and selectively port from after adapting its build, project model, tests and audio lifecycle. Do not wholesale replace AIVox. Preserve MIT notice for any copied/adapted code. |
| [Resound](https://github.com/MikereDD/Resound) | Apache-2.0; Android, Kotlin, Compose; minSdk 26 | Local-first waveform editing, multitrack clip arrangement, recording, recovery drafts, FFmpeg operations, library/export workflows | Audio-editor-first, not a MIDI/vocal-roll DAW; large FFmpeg native dependency and separate third-party notices; not a substitute for symbolic composition | Study its recovery, file publication, waveform and clip editing patterns. Do not import its full app or FFmpeg stack unless a specific AIVox requirement justifies the size and license audit. |
| [Google Oboe](https://github.com/google/oboe) | Apache-2.0; Android C++ library | Low-latency audio streams, API-level backend selection, audio tuning and test tools | Native NDK/JNI integration and real-device audio testing required; not a DAW or instrument library | Preferred long-term low-latency audio I/O foundation. Add as a separate engine module only after a minimal audio-stream spike passes CI and device validation. |
| [Maqam](https://github.com/taqsim/maqam) | MIT; Android graph audio library, JUCE + Oboe + AMidi | Compose-friendly audio graph, sampler, effects nodes, parameter/state patterns | JNI/C++/JUCE build complexity; must audit JUCE and bundled DSP/sample code and all notices; not a ready DAW | Strong candidate for a later DSP graph/sampler experiment. Keep optional until native builds and ABI footprint are proven. |
| [EchoInMirror](https://github.com/eimsound/EchoInMirror) | GPL-3.0; desktop Kotlin/JVM, Java 21 | Broad desktop DAW concepts and plugin/MIDI/audio roadmap | Not an Android app; GPL-3.0 changes distribution obligations for a combined derivative | Research only. No source import into the current app. |

## Integration strategy

1. Keep AIVox's own project format and editable data model as the source of truth.
2. Reuse MIT/Apache-2.0 code only after inspecting the exact files and transitive dependencies. Preserve license, copyright and NOTICE requirements.
3. **In use:** AIVox adapts isolated oscillator, envelope, panning and synthesized-drum math from MixForge `DawModel.kt` (MIT). The adapted primitives are covered by unit tests and credited in `THIRD_PARTY_NOTICES.md`. The upstream AudioTrack engine and UI were not copied. AIVox's Kotlin AudioTrack preview now requests the device output sample rate and low-latency mode; this request is not proof of low latency on every device.
4. **Reviewed, not imported:** Resound's Apache-2.0 project was inspected for draft/recovery and atomic-publication patterns. Its `DraftStore` and `ArrangementStore` are not copied or linked as dependencies. AIVox retains its smaller project-library implementation; a dual-slot recovery journal is a future hardening task.
5. Prototype Oboe in a separate native module for streaming playback and measure latency, underruns, CPU, battery and thermal behavior on the target phone before replacing any current backend.
5. Evaluate Maqam only if the simpler Oboe + AIVox DSP graph cannot meet the sampler/effect requirements. JUCE's own license and bundled node/sample sources require a separate review.
6. Treat sample packs, SoundFonts, voicebanks, pretrained weights and training datasets as independent licensed assets. A permissive app-code license does not grant rights to music samples, voices, datasets or model weights.

## Explicit non-goals

- Do not copy BandLab branding, logos, artwork, proprietary UI assets, sounds or source code. Use its professional interaction quality as a design reference only.
- Do not bundle a model or voicebank just because it is downloadable. Record source, exact version, checksum, license, commercial-use terms, attribution and redistribution rights first.
- Do not add network-dependent or paid-API features to the offline composition path.


## M3 integration note

MixForge's MIT-licensed `DawModel.kt`, `TimelineScreen.kt`, and `MixerScreen.kt` were inspected as architecture references. The AIVox V2 `ProjectTrack`, ZIP migration, Compose multitrack controls and AudioTrack mixer path are independently implemented; no MixForge UI/model source was copied into those files. The existing adapted DSP helpers remain the only MixForge-derived source currently included, as listed in `THIRD_PARTY_NOTICES.md`.
