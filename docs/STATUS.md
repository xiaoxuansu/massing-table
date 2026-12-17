# STATUS

Single source of truth for this project. Newest entry first.

## Decision log

- 2026-12-16 Project created from the PICO `volumetric` template (Spatial SDK 6.3.4). Direction fixed after three consult rounds (Claude, Codex, Gemini; notes in `pico-space-program/docs/consult-*.md`): tabletop building-massing negotiation tool, with an agent-proposal loop borrowed from the 2026 personal-agent trend (proposal → metric change → violation turns red → fix).

## Scope, v1 (3 weeks)

- One fictional site on the coffee table, volumetric bounded space.
- Three parameters per building: footprint, height, setback. Three rules: max height, min setback, max floor-area ratio.
- Two scheme slots side by side, metrics attached to the geometry, undo.
- Agent proposal loop with pre-authored proposals (model-backed only if cheap and stable).
- Out: real zoning codes, BIM/IFC import, sun studies, generative design, networking.

## Hero clip (first 10 s of the video)

Pull a tower up; the part over the height limit turns red. Switch scheme: a second massing appears beside it, its metrics floating off the building. "Keep the daylight, gain the area."

## Done

- Scaffold builds (see Build in README).
- Added to the PICO Space portal (2026-12-16); repo public; `scripts/emulator-run.sh` does build, install, launch, screenshot.

## Next

1. Research + locked references (locked-reference-build workflow): tabletop MR references, architectural model aesthetics, Spatial UI patterns.
2. Build tools: screenshot fixture via pico-cli capture, metric validator.
3. Builder/critic rounds.

## Deadlines

- Internal: submittable build by 2027-01-10.
- Hackathon: 2027-02-01 12:00 PT.

## 2026-12-17 — first functional slice (portal asked for a change)

Portal reviewer marked the repo "still the starter template". Added the smallest real slice, direction still open:

- `model/`: Site (Harbor Block 12, 40x30 m, 24 m limit, 3 m setback, FAR 2.5), MassingParams, MassingEvaluator (footprint, floors, GFA, FAR, three rules), ProposalEngine (rule-based advisor), MassingState (Compose state, two scheme slots).
- `scene/`: MassingScene builds the volume: site plate, setback plate, massing block (colour flips on rule failure), four max-height posts, one directional light. SceneLayout fits the site into the SpatialView.
- `ui/ControlPanel`: three sliders, rule checklist, metrics, Save/Load A/B, Ask advisor / Apply.
- Tests: 10 unit tests on evaluator and advisor pass. `assembleDebug` passes. Not yet re-run on the emulator after this change.

Scope is deliberately frozen here until the project direction is confirmed.
