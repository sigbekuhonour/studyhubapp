# Onboarding

Onboarding introduces first-time users to StudyHub's offline-first workspace, lets them pick starter subject folders or add a custom folder, choose an appearance preference, and enter the Workspace without seeing onboarding again on subsequent launches.

## Sub-features

- `onboarding-welcome` displays the offline welcome screen and advances to Step 2.
- `onboarding-folders` toggles starter folders and adds a custom subject folder.
- `onboarding-appearance` selects a theme mode (`System`, `Light`, or `Dark`) and updates the live editorial preview.
- `onboarding-complete` finishes onboarding into `Workspace` and persists completion across cold restart.
- `onboarding-skip` skips directly to `Workspace` from any step.

## How to get to it (user POV)

- Launch StudyHub on a fresh install (or after clearing app storage).

## Driving it with verify-studyhub

Preconditions:

- Launched with `--fresh` (`pm clear com.honoursigbeku.studyhubapp`).
- `doctor --run-id "$RUN_ID"` returns `DOCTOR_OK`.

- **Capture welcome state.** Capture Step 1 before acting. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh layout --run-id "$RUN_ID" --out "/tmp/studyhub-verify-evidence/$RUN_ID/onboarding/step1-welcome.json"` and `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh screenshot --run-id "$RUN_ID" --out "/tmp/studyhub-verify-evidence/$RUN_ID/onboarding/step1-welcome.png"`. Layout contains `A quiet desk for deep study.` and `100% Offline • Stored on Device`.
- **Advance to Step 2.** Choose `Continue`. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-text --run-id "$RUN_ID" --text "Continue"`. Layout shows `Choose starter folders` and starter folder chips.
- **Select starter folder and add custom folder.** Tap a starter chip (e.g. `Lectures`) and add a custom folder. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-text --run-id "$RUN_ID" --text "Lectures"`, then `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-text --run-id "$RUN_ID" --text "Add custom folder (e.g. Organic Chemistry)"`, `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh type --run-id "$RUN_ID" --value "Linear Algebra"`, and `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-text --run-id "$RUN_ID" --text "Add"`. `Linear Algebra` appears in the selected folder list.
- **Advance to Step 3.** Choose `Continue`. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-text --run-id "$RUN_ID" --text "Continue"`. Layout shows `Set your reading surface` and options `System`, `Light`, and `Dark`.
- **Select theme and complete.** Choose `Dark` then `Start Studying`. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-text --run-id "$RUN_ID" --text "Dark"` and `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh tap-text --run-id "$RUN_ID" --text "Start Studying"`. `Workspace` appears with `Quick Notes`, `Trash`, `Lectures`, and `Linear Algebra`.
- **Confirm persistence across cold restart.** Restart without clearing data and check DB. Run `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh restart --run-id "$RUN_ID"`, `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh layout --run-id "$RUN_ID" --out "/tmp/studyhub-verify-evidence/$RUN_ID/onboarding/after-restart.json"`, `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh screenshot --run-id "$RUN_ID" --out "/tmp/studyhub-verify-evidence/$RUN_ID/onboarding/after-restart.png"`, and `.agents/skills/verify-studyhub/scripts/verify-studyhub.sh db-check --run-id "$RUN_ID"`. App opens directly to `Workspace` (not Onboarding) and `studyhub_local.db` exists.

## Gotchas

- `onboarding-skip` must be verified on a separate `--fresh` launch because completing onboarding persists `hasCompletedOnboarding = true` in `workspace_settings`.
- If the software keyboard covers `Continue` after typing a custom folder name, send `back` once to dismiss the keyboard before tapping `Continue`.
