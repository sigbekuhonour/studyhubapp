import Observation
import Shared

@MainActor
@Observable
final class FoldersStore {
    private(set) var uiState: FoldersUiState

    @ObservationIgnored private let viewModel: FoldersViewModel
    @ObservationIgnored private let lifecycle: ViewModelLifecycle<FoldersViewModel>

    init(owner: IosViewModelOwner<FoldersViewModel>) {
        let viewModel = owner.viewModel
        self.viewModel = viewModel
        uiState = viewModel.uiState.value
        lifecycle = ViewModelLifecycle(owner: owner)
        lifecycle.observe(viewModel.uiState) { [weak self] state in self?.uiState = state }
    }

    func updateSearchQuery(_ query: String) {
        viewModel.updateSearchQuery(query: query)
    }

    func createFolder(name: String, accentKey: String?) {
        viewModel.createFolder(name: name, accentKey: accentKey)
    }

    func renameFolder(_ folderId: EntityIdentifier, to newName: String) {
        viewModel.renameFolder(folderId: folderId.rawValue, newName: newName)
    }

    func deleteFolder(_ folderId: EntityIdentifier) {
        viewModel.deleteFolder(folderId: folderId.rawValue)
    }

    func updateThemePreference(_ preference: ThemePreference) {
        viewModel.updateThemePreference(preference: preference)
    }

    func dismissError() {
        viewModel.dismissError()
    }
}
