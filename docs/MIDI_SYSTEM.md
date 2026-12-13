# MIDI System

MIDI editing and import/export are not implemented in M0.

Planned events use integer ticks in a project-wide PPQ timebase. Tempo and time-signature maps remain separate from note events. Notes preserve pitch, start tick, duration, velocity, and stable identity. Add deterministic ordering and round-trip tests before exposing MIDI import/export.
