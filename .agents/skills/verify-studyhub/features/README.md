# StudyHub verification map

This directory is the maintained source for verifying the user-facing behavior of StudyHub. Read this index before driving the app, then follow the matching feature file.

## Baseline preconditions

- Run from the StudyHub repository root with `RUN_ID="run-$(date +%Y%m%d-%H%M%S)"`.
- Start the app with `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh launch --run-id "$RUN_ID" --fresh`.
- Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh doctor --run-id "$RUN_ID"` and require `DOCTOR_OK`.
- Never drive an emulator locked by another verification run (`/tmp/studyhub-verify.lock`).
- Always run `cleanup --run-id "$RUN_ID"` when finished (and after failed attempts). Proof artifacts under `/tmp/studyhub-verify-evidence/$RUN_ID/` survive cleanup.

## Driving conventions

- Prefer accessible text (`tap-text`) and `contentDesc` (`tap-desc`) resolved live from `android layout` over raw coordinates.
- Treat every command and quoted label as literal.
- After entering text, confirm the field was focused before typing and verify the rendered value in a subsequent `layout` dump.
- Confirm every mutation persists by cold-restarting the app (`restart`) and checking both the UI and `db-check`.

## Proof and skip reporting

- Capture both action state and resulting state (layout JSON + PNG screenshot) under `/tmp/studyhub-verify-evidence/$RUN_ID/<feature-id>/`.
- Visually inspect every captured screenshot before marking a feature verified.
- Record the feature ID and entry point used with every artifact.
- Report any unreachable or skipped entry point with the attempted command and the unmet precondition. Do not claim an entry point passed via a different path.

## Feature entry contract

Each feature file starts with an H1 title and one paragraph describing the user-visible behavior, followed by four H2 sections in this exact order:
1. `Sub-features`
2. `How to get to it (user POV)`
3. `Driving it with verify-studyhub`
4. `Gotchas`

## Features

- [Onboarding](./onboarding.md) covers the 3-step first-run flow (Welcome, starter/custom folders, appearance preview, Skip, and persistence across restart).
- [Folders & Workspace](./folders.md) covers Quick Notes, Trash, custom folder create/rename/delete, folder search, and workspace settings.
- [Notes & Editor](./notes.md) covers creating notes, auto-save + word count, pinning, moving folders, search/sort, and Trash restore/permanent delete.
- [Flashcards](./flashcards.md) covers linked flashcards from the note editor, Study mode (flip, previous/next, progress), and Manage mode (create/edit/delete).
