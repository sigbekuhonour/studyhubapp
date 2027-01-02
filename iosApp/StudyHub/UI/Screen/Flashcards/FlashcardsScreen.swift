import Shared
import SwiftUI

private enum FlashcardSheetMode: Identifiable {
    case create
    case edit(FlashcardItem)

    var id: String {
        switch self {
        case .create:
            "create"
        case .edit(let card):
            "edit-\(card.identifier.hashValue)"
        }
    }
}

struct FlashcardsScreen: View {
    let store: FlashcardsStore

    @State private var activeSheetMode: FlashcardSheetMode?
    @State private var cardPendingDeletion: FlashcardItem?

    var body: some View {
        VStack(spacing: EditorialDimensions.spacingSmall) {
            modePicker
                .padding(.horizontal, EditorialDimensions.screenHorizontalPadding)
                .padding(.top, EditorialDimensions.spacingSmall)
            mainContent
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(EditorialColors.background.ignoresSafeArea())
        .navigationTitle(screenTitle)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar { toolbarContent }
        .errorBanner(message: errorMessage, onDismiss: store.dismissError)
        .sheet(item: $activeSheetMode) { mode in
            flashcardSheet(for: mode)
        }
        .onChange(of: store.uiState.completedMutationCount) { _, _ in
            activeSheetMode = nil
        }
        .confirmationDialog(
            "flashcards_delete_title",
            isPresented: isConfirmingDelete,
            titleVisibility: .visible
        ) {
            Button("action_delete", role: .destructive, action: confirmDelete)
            Button("action_cancel", role: .cancel) { cardPendingDeletion = nil }
        } message: {
            Text("flashcards_delete_message")
        }
    }

    private var screenTitle: String {
        let trimmed = store.uiState.noteTitle.trimmingCharacters(in: .whitespacesAndNewlines)
        return trimmed.isEmpty ? String(localized: "flashcards_title") : trimmed
    }

    private var errorMessage: String? {
        store.uiState.error.map(DomainErrorMapper.message(for:))
    }

    private var modeSelection: Binding<FlashcardMode> {
        Binding(
            get: { store.uiState.mode },
            set: { store.selectMode($0) }
        )
    }

    private var isConfirmingDelete: Binding<Bool> {
        Binding(
            get: { cardPendingDeletion != nil },
            set: { isPresented in
                if isPresented == false { cardPendingDeletion = nil }
            }
        )
    }

    private var modePicker: some View {
        Picker("flashcards_mode_picker_label", selection: modeSelection) {
            Text("flashcards_mode_study").tag(FlashcardMode.study)
            Text("flashcards_mode_manage").tag(FlashcardMode.manage)
        }
        .pickerStyle(.segmented)
    }

    @ViewBuilder
    private var mainContent: some View {
        if store.uiState.isLoading {
            loadingView
        } else if store.uiState.flashcards.isEmpty {
            emptyStateView
        } else if store.uiState.mode == .study, let currentCard = store.uiState.currentCard {
            FlashcardStudyContent(
                card: currentCard,
                currentNumber: Int(store.uiState.currentIndex) + 1,
                totalCount: Int(store.uiState.cardCount),
                isAnswerVisible: store.uiState.isAnswerVisible,
                canGoPrevious: store.uiState.canGoToPreviousCard,
                canGoNext: store.uiState.canGoToNextCard,
                onFlip: store.flipCard,
                onPrevious: store.previousCard,
                onNext: store.nextCard
            )
        } else {
            FlashcardManageList(
                flashcards: store.uiState.flashcards,
                onEdit: { card in activeSheetMode = .edit(card) },
                onRequestDelete: { card in cardPendingDeletion = card }
            )
        }
    }

    private var loadingView: some View {
        ProgressView()
            .tint(EditorialColors.primary)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .accessibilityLabel("flashcards_loading_accessibility")
    }

    private var emptyStateView: some View {
        EmptyStateCard(
            systemImageName: "rectangle.stack",
            title: String(localized: "flashcards_empty_title"),
            message: String(localized: "flashcards_empty_message"),
            actionTitle: String(localized: "flashcards_create_first_action"),
            onAction: { activeSheetMode = .create }
        )
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    @ToolbarContentBuilder
    private var toolbarContent: some ToolbarContent {
        ToolbarItem(placement: .topBarTrailing) {
            Button {
                activeSheetMode = .create
            } label: {
                Image(systemName: "plus")
            }
            .accessibilityLabel("flashcards_add_card_accessibility")
        }
    }

    @ViewBuilder
    private func flashcardSheet(for mode: FlashcardSheetMode) -> some View {
        switch mode {
        case .create:
            FlashcardFormSheet(
                title: "flashcard_form_title",
                confirmTitle: "action_create",
                errorMessage: errorMessage,
                onDismissError: store.dismissError,
                onSave: { prompt, answer in
                    store.createFlashcard(prompt: prompt, answer: answer)
                },
                onCancel: { activeSheetMode = nil }
            )
        case .edit(let card):
            FlashcardFormSheet(
                title: "flashcard_form_edit_title",
                confirmTitle: "action_save",
                initialPrompt: card.prompt,
                initialAnswer: card.answer,
                errorMessage: errorMessage,
                onDismissError: store.dismissError,
                onSave: { prompt, answer in
                    store.updateFlashcard(card.identifier, prompt: prompt, answer: answer)
                },
                onCancel: { activeSheetMode = nil }
            )
        }
    }

    private func confirmDelete() {
        guard let card = cardPendingDeletion else { return }
        store.deleteFlashcard(card.identifier)
        cardPendingDeletion = nil
    }
}
