# Notes & Editor

Users can browse, search, sort, pin, create, edit (with debounced auto-save and live word count), move between folders, trash, restore, and permanently delete notes completely offline.

## Sub-features

- `notes-quick-create` creates a note directly from the `Quick Note` button on `Workspace`.
- `notes-folder-create` creates a note inside a chosen folder via `Create new note`.
- `notes-autosave` persists title and body edits locally with `Saved` status and word count.
- `notes-pin-sort-search` pins a note to the top, toggles `Sorted: Recent` / `Sorted: Title`, and filters by search query.
- `notes-move-folder` moves a note to another folder from the editor.
- `notes-trash-restore` moves a note to `Trash`, restores it to `Quick Notes`, or deletes it permanently.

## How to get to it (user POV)

- Tap `Quick Note` on `Workspace` to jump straight into a new note editor.
- Tap `Quick Notes`, `Trash`, or any custom folder on `Workspace` to open its note list, then tap `Create new note` or an existing note row.

## Driving it with verify-studyhub

Preconditions:

- `Workspace` is visible and at least one custom folder exists (or use `Quick Notes`).
- `doctor --run-id "$RUN_ID"` returns `DOCTOR_OK`.

- **Create Quick Note.** Tap `Quick Note`. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-text --run-id "$RUN_ID" --text "Quick Note"`. Editor opens with `Note title` and `Begin writing your study notes…`.
- **Type and auto-save.** Tap `Note title`, run `type --value "Cell Biology"`, tap `Begin writing your study notes…`, run `type --value "Mitochondria produce ATP"`. Wait 1 second for the 500ms debounced auto-save; layout shows `Saved` and `3 words`.
- **Pin note.** Tap `Pin note` via `tap-desc --desc "Pin note"`. Description changes to `Unpin note`.
- **Confirm persistence.** Send `back` to return to the list, run `restart`, open `Quick Notes`, and capture `layout` + `screenshot` in `/tmp/studyhub-verify-evidence/$RUN_ID/notes/`. `Cell Biology` appears with `PINNED` badge and opens with its full body.
- **Trash & restore.** From the note editor, tap `tap-desc --desc "Move note to Trash"`, confirm `Delete` / `Move to Trash`, open `Trash` from `Workspace`, open `More actions for Cell Biology`, and tap `Restore note`. Note returns to `Quick Notes`.

## Gotchas

- Auto-save is debounced by 500ms. Always wait at least 1 second (or confirm `Saved` in `android layout`) before force-stopping via `restart`.
- Notes in `Trash` open read-only with the `In Trash` badge; editing is intentionally disabled until restored.
