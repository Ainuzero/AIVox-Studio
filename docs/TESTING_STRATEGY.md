# Testing Strategy

## M0
- JVM unit tests validate project metadata defaults and invalid inputs.
- GitHub Actions runs `:android:app:testDebugUnitTest` before APK assembly.

## Later milestones
Add deterministic tests for project serialization/migrations, MIDI timing and ordering, quantization, Japanese mora/phoneme conversion, scoped regeneration, and recovery. Audio latency, thermal behavior, and vocal quality require physical-device tests.
