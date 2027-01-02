import Observation
import Shared

@MainActor
@Observable
final class OnboardingStore {
    private(set) var uiState: OnboardingUiState

    @ObservationIgnored private let viewModel: OnboardingViewModel
    @ObservationIgnored private let lifecycle: ViewModelLifecycle<OnboardingViewModel>

    init(owner: IosViewModelOwner<OnboardingViewModel>) {
        let viewModel = owner.viewModel
        self.viewModel = viewModel
        uiState = viewModel.uiState.value
        lifecycle = ViewModelLifecycle(owner: owner)
        lifecycle.observe(viewModel.uiState) { [weak self] state in self?.uiState = state }
    }

    func selectStep(_ step: OnboardingStep) {
        viewModel.selectStep(step: step)
    }

    func toggleStarterFolder(named name: String) {
        viewModel.toggleStarterFolder(name: name)
    }

    func updateCustomFolderInput(_ value: String) {
        viewModel.updateCustomFolderInput(value: value)
    }

    func addCustomFolder() {
        viewModel.addCustomFolder()
    }

    func selectThemePreference(_ preference: ThemePreference) {
        viewModel.selectThemePreference(preference: preference)
    }

    func skip() {
        viewModel.skip()
    }

    func completeOnboarding() {
        viewModel.completeOnboarding()
    }

    func dismissError() {
        viewModel.dismissError()
    }
}
