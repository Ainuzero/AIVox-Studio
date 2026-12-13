# Asset and dependency provenance

Every bundled third-party component and creative asset must be traceable.

For each dependency or asset, record:
- project/creator and canonical source URL
- exact version, tag or commit
- license and required attribution/NOTICE text
- whether redistribution and commercial use are allowed
- SHA-256 checksum for downloaded binary assets
- modifications made by AIVox
- whether the item is included in APK, downloaded by the user, or optional

## Current audit

| Item | Source | License | Current status |
|---|---|---|---|
| MixForge synthesis primitives | https://github.com/Rustys90/mixforge | MIT | Oscillator, envelope, equal-power pan and synthesized drum helpers adapted; attribution and MIT terms in `THIRD_PARTY_NOTICES.md` |
| Resound code | https://github.com/MikereDD/Resound | Apache-2.0 | Audited as candidate; no code imported yet |
| Oboe | https://github.com/google/oboe | Apache-2.0 | Preferred audio I/O candidate; not yet added as dependency |
| Maqam | https://github.com/taqsim/maqam | MIT (repository); JUCE and bundled DSP assets require separate review | Candidate only; not yet added |
| App icon | Original AIVox vector artwork in this repository | AIVox project artwork | Added as launcher vector resources |

No third-party sample packs, SoundFonts, voicebanks, pretrained models or datasets are bundled at this stage.
