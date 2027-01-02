import Observation
import Shared

@MainActor
@Observable
final class FlashcardsStore {
    private(set) var uiState: FlashcardsUiState

    @ObservationIgnored private let viewModel: FlashcardsViewModel
    @ObservationIgnored private let lifecycle: ViewModelLifecycle<FlashcardsViewModel>

    init(owner: IosViewModelOwner<FlashcardsViewModel>) {
        let viewModel = owner.viewModel
        self.viewModel = viewModel
        uiState = viewModel.uiState.value
        lifecycle = ViewModelLifecycle(owner: owner)
        lifecycle.observe(viewModel.uiState) { [weak self] state in self?.uiState = state }
    }

    func selectMode(_ mode: FlashcardMode) {
        viewModel.selectMode(mode: mode)
    }

    func flipCard() {
        viewModel.flipCard()
    }

    func nextCard() {
        viewModel.nextCard()
    }

    func previousCard() {
        viewModel.previousCard()
    }

    func createFlashcard(prompt: String, answer: String) {
        viewModel.createFlashcard(prompt: prompt, answer: answer)
    }

    func updateFlashcard(_ flashcardId: EntityIdentifier, prompt: String, answer: String) {
        viewModel.updateFlashcard(flashcardId: flashcardId.rawValue, prompt: prompt, answer: answer)
    }

    func deleteFlashcard(_ flashcardId: EntityIdentifier) {
        viewModel.deleteFlashcard(flashcardId: flashcardId.rawValue)
    }

    func dismissError() {
        viewModel.dismissError()
    }
}
