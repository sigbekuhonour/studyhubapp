# Flashcards

Each note has a linked active-recall flashcard deck supporting quick card creation from the editor, an interactive Study mode (flip card, progress indicator, Previous/Next), and a Manage mode (create, edit, and delete cards) on both Android and iOS.

## Sub-features

- `flashcards-quick-add` adds a flashcard directly from the note editor via `+ Add Card`.
- `flashcards-study` opens `Study Cards (N)`, flips between `QUESTION` and `ANSWER`, and steps through cards with `Next` / `Previous`.
- `flashcards-manage` switches to `Manage`, adds a card via `New Card`, edits an existing card, and deletes a card.

## How to get to it (user POV)

- Inside any non-trashed note in `NoteEditorScreen`, tap `+ Add Card` to add a card inline, or tap `Study Cards (N)` to open `FlashcardsScreen`.

## Driving it with verify-studyhub

### Android

Preconditions:

- A saved note is open in `NoteEditorScreen`.
- `doctor --run-id "$RUN_ID"` returns `DOCTOR_OK`.

- **Quick-add a card from editor.** Tap `+ Add Card`. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-text --run-id "$RUN_ID" --text "+ Add Card"`. Sheet `Add flashcard` appears.
- **Fill prompt and answer.** Tap `What concept or question are you testing?`, run `type --value "What is ATP?"`, tap `Write a clear, concise answer…`, run `type --value "Cellular energy currency"`, and tap `Save`. Editor pill updates to `Study Cards (1)`.
- **Open Study mode and flip.** Tap `Study Cards (1)`. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-text --run-id "$RUN_ID" --text "Study Cards (1)"`. `FlashcardsScreen` shows `QUESTION`, `What is ATP?`, and `1 / 1`. Tap `Flip` (`tap-text --text "Flip"`). Face updates to `ANSWER` and `Cellular energy currency`.
- **Switch to Manage mode (create, edit, delete).** Tap `Manage` (`tap-text --text "Manage"`). Verify the card row appears with `Edit flashcard` and `Delete flashcard` actions; test adding a second card via `New Card`, editing an existing card, and deleting a card.
- **Proof & persistence.** Capture `layout` + `screenshot` in `/tmp/studyhub-verify-evidence/$RUN_ID/flashcards/`, then `restart`, reopen the note, and confirm `Study Cards (1)` persists.

### iOS Simulator (`iPhone 17`)

Preconditions:

- Boot the `iPhone 17` simulator before running `verify-studyhub.sh ios-smoke --run-id "$RUN_ID"` (since `ios-smoke` shuts down a simulator it starts), or boot and launch the app again afterward via `xcrun simctl boot "iPhone 17"` and `xcrun simctl launch booted com.honoursigbeku.studyhubapp`.
- A saved note is open in `NoteEditorScreen`.

- **Quick-add & open Flashcards.** Tap `+ Add Card` in `NoteEditorScreen`, enter a question and answer, and tap `Save`. Confirm the pill updates to `Study Cards (1)` and tap it to navigate to `FlashcardsScreen`.
- **Study mode.** Tap `+` in the toolbar to create a second card so both navigation controls are enabled. Verify the `QUESTION` face, progress indicator (`1 / 2`), card flip to `ANSWER`, and `Next` / `Previous` navigation across both cards.
- **Manage mode.** Switch to `Manage` to verify editing an existing card via `FlashcardFormSheet`, adding another card via `+`, and deleting a card via swipe action.
- **Proof & persistence.** Capture screenshots with `xcrun simctl io booted screenshot <path>` for Study and Manage modes, terminate and relaunch `com.honoursigbeku.studyhubapp`, and confirm the deck persists from `studyhub_local.db`.

## Gotchas

- Blank prompt or answer keeps validation errors visible inside the sheet (`Enter a question for the flashcard.` / `Enter an answer for the flashcard.`).
