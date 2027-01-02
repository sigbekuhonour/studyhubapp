# Folders & Workspace

The Workspace home screen provides quick access to system folders (`Quick Notes` and `Trash`), lets users create, rename, delete, and search custom subject folders with color accents, and opens local workspace settings.

## Sub-features

- `folders-quick-access` opens `Quick Notes` or `Trash` directly from the Quick Access cards.
- `folders-create` creates a new custom subject folder with a chosen accent.
- `folders-rename` renames an existing custom folder and updates its accent.
- `folders-delete` deletes a custom folder and moves any notes inside it to `Trash`.
- `folders-search` filters subject folders by name and clears the query.
- `folders-settings` opens `Workspace Settings` and switches appearance mode (`System`, `Light`, `Dark`).

## How to get to it (user POV)

- Complete or skip Onboarding to land on `Workspace`.
- Return to `Workspace` via the back button from any folder's note list.

## Driving it with verify-studyhub

Preconditions:

- Onboarding is complete and `Workspace` is visible.
- `doctor --run-id "$RUN_ID"` returns `DOCTOR_OK`.

- **Create custom folder.** Tap `New Folder`. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-text --run-id "$RUN_ID" --text "New Folder"`, tap `e.g. Microeconomics`, run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh type --run-id "$RUN_ID" --value "Physics"`, tap `Create`. `Physics` appears under `SUBJECT FOLDERS`.
- **Search folders.** Tap `Search folders…` and type `Phys`. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-text --run-id "$RUN_ID" --text "Search folders…"` and `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh type --run-id "$RUN_ID" --value "Phys"`. Only matching folder(s) remain visible. Clear via `tap-desc --desc "Clear search query"`.
- **Rename custom folder.** Open the overflow menu for `Physics`. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-desc --run-id "$RUN_ID" --desc "More actions for Physics"`, tap `Rename`, edit name, and tap `Save`. Updated folder name appears in the list.
- **Open settings.** Tap settings icon. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-desc --run-id "$RUN_ID" --desc "Open workspace settings"`. Sheet displays `Workspace Settings` and `100% On-Device SQLite Database`.
- **Delete custom folder.** Open `More actions for <folder>`, tap `Delete`, and confirm `Delete` in the confirmation dialog. Folder disappears from `SUBJECT FOLDERS`.
- **Proof & persistence.** Capture `layout` + `screenshot` into `/tmp/studyhub-verify-evidence/$RUN_ID/folders/`, then `restart` and verify the folder list matches.

## Gotchas

- System folders (`Quick Notes`, `Trash`) cannot be renamed or deleted; do not expect overflow actions on them.
- Duplicate folder names (case-insensitive) trigger `A folder with that name already exists.` inside the sheet and must not close the sheet.
