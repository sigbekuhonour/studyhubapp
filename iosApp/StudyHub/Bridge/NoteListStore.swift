import Observation
import Shared

@MainActor
@Observable
final class NoteListStore {
    private(set) var uiState: NoteListUiState

    @ObservationIgnored private let viewModel: NoteListViewModel
    @ObservationIgnored private let lifecycle: ViewModelLifecycle<NoteListViewModel>

    init(owner: IosViewModelOwner<NoteListViewModel>) {
        let viewModel = owner.viewModel
        self.viewModel = viewModel
        uiState = viewModel.uiState.value
        lifecycle = ViewModelLifecycle(owner: owner)
        lifecycle.observe(viewModel.uiState) { [weak self] state in self?.uiState = state }
    }

    func updateSearchQuery(_ query: String) {
        viewModel.updateSearchQuery(query: query)
    }

    func selectSortOrder(_ sortOrder: NoteSortOrder) {
        viewModel.selectSortOrder(sortOrder: sortOrder)
    }

    func togglePin(_ noteId: EntityIdentifier) {
        viewModel.togglePin(noteId: noteId.rawValue)
    }

    func moveToTrash(_ noteId: EntityIdentifier) {
        viewModel.moveToTrash(noteId: noteId.rawValue)
    }

    func restoreNote(_ noteId: EntityIdentifier) {
        viewModel.restoreNote(noteId: noteId.rawValue)
    }

    func deletePermanently(_ noteId: EntityIdentifier) {
        viewModel.deletePermanently(noteId: noteId.rawValue)
    }

    func emptyTrash() {
        viewModel.emptyTrash()
    }

    func createNote() {
        viewModel.createNote()
    }

    func consumePendingNavigationNoteId() {
        viewModel.consumePendingNavigationNoteId()
    }

    func dismissError() {
        viewModel.dismissError()
    }
}
