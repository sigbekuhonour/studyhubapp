import Observation
import Shared

@MainActor
@Observable
final class AppEntryStore {
    private(set) var uiState: any AppEntryUiState
    private(set) var themePreference: ThemePreference

    @ObservationIgnored private let lifecycle: ViewModelLifecycle<AppEntryViewModel>

    init(owner: IosViewModelOwner<AppEntryViewModel>) {
        let viewModel = owner.viewModel
        uiState = viewModel.uiState.value
        themePreference = viewModel.themePreference.value
        lifecycle = ViewModelLifecycle(owner: owner)
        lifecycle.observe(viewModel.uiState) { [weak self] state in self?.uiState = state }
        lifecycle.observe(viewModel.themePreference) { [weak self] preference in self?.themePreference = preference }
    }
}
