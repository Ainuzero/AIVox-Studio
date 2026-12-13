# Native Project Format

## Current format: V2

A `.aivx` file is a ZIP-compatible archive containing:

- `project.properties`: format version, project ID, display name, tempo, and time signature.
- `tracks.csv`: ordered channel definitions (opaque ID, Base64 URL-safe name, ARGB color, oscillator waveform, volume, pan, mute and solo state).
- `track_<id>.csv`: editable MIDI note events for each track (start step, MIDI pitch, duration and velocity).

Each project is bounded to 16 tracks and 100,000 total notes. The archive is written to a temporary file and atomically moved into place when supported by the filesystem.

## V1 migration

Version-1 archives contain `project.properties` and `notes.csv`. Opening one maps its note list into a single default instrument track in memory. Saving the project writes V2. The migration does not delete or rewrite the original archive until a normal save is requested.

## Validation

The loader validates archive size, entry names, duplicate entries, format version, track IDs, track count, note count, numeric ranges, and note rows. Unsupported future versions are rejected instead of overwritten.

## Future extensions

Arrangement clips, automation, lyrics, phonemes, expression, sample references and render metadata are not part of V2 yet. They must be introduced with a new format version and migration tests. Unknown archive entries are currently rejected; future extension work must define a preservation policy before adding plugin or AI data.
