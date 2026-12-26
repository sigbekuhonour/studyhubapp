import Observation
import Shared

@MainActor
@Observable
final class NoteEditorStore {
    private(set) var uiState: NoteEditorUiState

    @ObservationIgnored private let viewModel: NoteEditorViewModel
    @ObservationIgnored private let lifecycle: ViewModelLifecycle<NoteEditorViewModel>

    init(owner: IosViewModelOwner<NoteEditorViewModel>) {
        let viewModel = owner.viewModel
        self.viewModel = viewModel
        uiState = viewModel.uiState.value
        lifecycle = ViewModelLifecycle(owner: owner)
        lifecycle.observe(viewModel.uiState) { [weak self] state in self?.uiState = state }
    }

    func updateTitle(_ value: String) {
        viewModel.updateTitle(value: value)
    }

    func updateContent(_ value: String) {
        viewModel.updateContent(value: value)
    }

    func flushPendingSave() {
        viewModel.flushPendingSave()
    }

    func togglePin() {
        viewModel.togglePin()
    }

    func moveToFolder(_ targetFolderId: EntityIdentifier) {
        viewModel.moveToFolder(targetFolderId: targetFolderId.rawValue)
    }

    func moveToTrash() {
        viewModel.moveToTrash()
    }

    func quickAddFlashcard(prompt: String, answer: String) {
        viewModel.quickAddFlashcard(prompt: prompt, answer: answer)
    }

    func dismissError() {
        viewModel.dismissError()
    }
}
