# Architecture

## M0 implementation
- Kotlin Android app with Jetpack Compose and Material 3.
- Module: `android/app`; application ID: `com.aivox.studio`.
- Minimum SDK 26; compile/target SDK 35.
- JDK 17, Gradle 8.9, AGP 8.7.3, Kotlin 2.0.21.
- A small validated project metadata model.

## Planned boundaries
As working features arrive, separate presentation, project persistence, MIDI, audio engine, vocal processing, and AI runtime behind clear interfaces. Avoid empty modules without implementation.

## Threading
Compose state belongs on the main thread. Audio callbacks and inference need dedicated execution paths; no blocking I/O or model inference in UI composition.
