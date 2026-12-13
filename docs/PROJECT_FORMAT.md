# Native Project Format

## M0 status
Only a validated in-memory `ProjectMetadata` header exists. No archive, JSON serializer, track model, MIDI store, or migration engine is implemented yet.

## Target archive
A future `.aivx` archive is ZIP-compatible and contains `project.json`, track definitions, editable MIDI, vocals/lyrics, automation, disposable audio cache, and user-requested exports.

## Compatibility
Never silently discard unknown user data. Validate format versions, migrate older versions transactionally, and preserve a backup before migration. Reject unsupported newer versions rather than overwriting them.
