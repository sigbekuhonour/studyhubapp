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
                    activeSheetMode = nil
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
                    activeSheetMode = nil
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

private struct FlashcardStudyContent: View {
    let card: FlashcardItem
    let currentNumber: Int
    let totalCount: Int
    let isAnswerVisible: Bool
    let canGoPrevious: Bool
    let canGoNext: Bool
    let onFlip: () -> Void
    let onPrevious: () -> Void
    let onNext: () -> Void

    var body: some View {
        VStack(spacing: EditorialDimensions.spacingLarge) {
            progressHeader
            FlashcardFlipCard(
                card: card,
                currentNumber: currentNumber,
                totalCount: totalCount,
                isAnswerVisible: isAnswerVisible,
                onFlip: onFlip
            )
            .id(card.identifier)
            studyControls
        }
        .padding(.horizontal, EditorialDimensions.screenHorizontalPadding)
        .padding(.vertical, EditorialDimensions.spacingRegular)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    private var progressHeader: some View {
        VStack(spacing: EditorialDimensions.spacingSmall) {
            HStack {
                Text("flashcards_progress_label")
                    .font(EditorialTypography.sectionLabel)
                    .foregroundStyle(EditorialColors.onSurfaceVariant)
                Spacer()
                Text("flashcards_progress_count \(currentNumber) \(totalCount)")
                    .font(EditorialTypography.sectionLabel)
                    .foregroundStyle(EditorialColors.onBackground)
            }
            ProgressView(value: Double(currentNumber), total: Double(max(totalCount, 1)))
                .tint(EditorialColors.primary)
        }
        .accessibilityElement(children: .combine)
    }

    private var studyControls: some View {
        ViewThatFits(in: .horizontal) {
            HStack(spacing: EditorialDimensions.spacingMedium) {
                previousButton
                flipButton
                nextButton
            }
            VStack(spacing: EditorialDimensions.spacingSmall) {
                flipButton
                HStack(spacing: EditorialDimensions.spacingMedium) {
                    previousButton
                        .frame(maxWidth: .infinity)
                    nextButton
                        .frame(maxWidth: .infinity)
                }
            }
        }
    }

    private var previousButton: some View {
        Button(action: onPrevious) {
            Label("flashcards_previous", systemImage: "chevron.left")
                .font(EditorialTypography.button)
                .frame(minHeight: EditorialDimensions.minimumTouchTarget)
        }
        .buttonStyle(.bordered)
        .disabled(canGoPrevious == false)
        .accessibilityLabel("flashcards_previous_accessibility")
    }

    private var flipButton: some View {
        Button(action: onFlip) {
            Label("flashcards_flip", systemImage: "arrow.triangle.2.circlepath")
                .font(EditorialTypography.button)
                .frame(maxWidth: .infinity, minHeight: EditorialDimensions.minimumTouchTarget)
        }
        .buttonStyle(.borderedProminent)
        .tint(EditorialColors.primary)
        .accessibilityLabel("flashcards_flip_accessibility")
        .accessibilityHint(
            isAnswerVisible
                ? String(localized: "flashcards_card_hint_question")
                : String(localized: "flashcards_card_hint_reveal")
        )
    }

    private var nextButton: some View {
        Button(action: onNext) {
            HStack(spacing: EditorialDimensions.spacingTiny) {
                Text("flashcards_next")
                Image(systemName: "chevron.right")
            }
            .font(EditorialTypography.button)
            .frame(minHeight: EditorialDimensions.minimumTouchTarget)
        }
        .buttonStyle(.bordered)
        .disabled(canGoNext == false)
        .accessibilityLabel("flashcards_next_accessibility")
    }
}

private struct FlashcardFlipCard: View {
    let card: FlashcardItem
    let currentNumber: Int
    let totalCount: Int
    let isAnswerVisible: Bool
    let onFlip: () -> Void

    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    var body: some View {
        Button(action: onFlip) {
            ZStack {
                frontFace
                backFace
            }
            .frame(maxWidth: .infinity, minHeight: EditorialDimensions.flashcardStudyMinimumHeight, maxHeight: .infinity)
        }
        .buttonStyle(.plain)
        .animation(flipAnimation, value: isAnswerVisible)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(accessibilityLabel)
        .accessibilityHint(accessibilityHint)
    }

    private var flipAnimation: Animation {
        if reduceMotion {
            .easeInOut(duration: EditorialDimensions.flashcardCrossfadeDuration)
        } else {
            .spring(duration: EditorialDimensions.flashcardFlipDuration)
        }
    }

    @ViewBuilder
    private var frontFace: some View {
        let face = FlashcardFaceView(
            badgeTitle: "flashcards_face_question",
            badgeContainerColor: EditorialColors.surface,
            badgeContentColor: EditorialColors.onSurfaceVariant,
            bodyText: card.prompt,
            bodyFont: EditorialTypography.screenTitle,
            hintTitle: "flashcards_tap_to_reveal_answer",
            cardFillColor: EditorialColors.surfaceLow,
            borderColor: EditorialColors.outlineVariant,
            borderWidth: EditorialDimensions.cardBorderWidth
        )
        if reduceMotion {
            face.opacity(isAnswerVisible ? 0 : 1)
        } else {
            face.modifier(
                FlipCardFaceModifier(
                    angle: isAnswerVisible ? EditorialDimensions.flashcardFlipFullAngle : .zero
                )
            )
        }
    }

    @ViewBuilder
    private var backFace: some View {
        let face = FlashcardFaceView(
            badgeTitle: "flashcards_face_answer",
            badgeContainerColor: EditorialColors.primaryContainer,
            badgeContentColor: EditorialColors.onPrimaryContainer,
            bodyText: card.answer,
            bodyFont: EditorialTypography.editorBody,
            hintTitle: "flashcards_tap_to_show_question",
            cardFillColor: EditorialColors.surface,
            borderColor: EditorialColors.primary,
            borderWidth: EditorialDimensions.flashcardActiveBorderWidth
        )
        if reduceMotion {
            face.opacity(isAnswerVisible ? 1 : 0)
        } else {
            face.modifier(
                FlipCardFaceModifier(
                    angle: isAnswerVisible ? .zero : -EditorialDimensions.flashcardFlipFullAngle
                )
            )
        }
    }

    private var accessibilityLabel: String {
        let faceName = String(
            localized: isAnswerVisible ? "flashcards_face_answer" : "flashcards_face_question"
        )
        let activeText = isAnswerVisible ? card.answer : card.prompt
        return String(
            localized: "flashcards_card_accessibility \(currentNumber) \(totalCount) \(faceName) \(activeText)"
        )
    }

    private var accessibilityHint: String {
        String(
            localized: isAnswerVisible ? "flashcards_card_hint_question" : "flashcards_card_hint_reveal"
        )
    }
}

private struct FlashcardFaceView: View {
    let badgeTitle: LocalizedStringKey
    let badgeContainerColor: Color
    let badgeContentColor: Color
    let bodyText: String
    let bodyFont: Font
    let hintTitle: LocalizedStringKey
    let cardFillColor: Color
    let borderColor: Color
    let borderWidth: CGFloat

    var body: some View {
        VStack(spacing: EditorialDimensions.spacingLarge) {
            EditorialPillBadge(
                title: badgeTitle,
                containerColor: badgeContainerColor,
                contentColor: badgeContentColor
            )
            ScrollView {
                Text(bodyText)
                    .font(bodyFont)
                    .foregroundStyle(EditorialColors.onBackground)
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: .infinity)
            }
            .defaultScrollAnchor(.center)
            Text(hintTitle)
                .font(EditorialTypography.caption)
                .foregroundStyle(EditorialColors.outline)
        }
        .padding(EditorialDimensions.spacingLarge)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(
            cardFillColor,
            in: RoundedRectangle(cornerRadius: EditorialDimensions.cardCornerRadius)
        )
        .overlay {
            RoundedRectangle(cornerRadius: EditorialDimensions.cardCornerRadius)
                .strokeBorder(borderColor, lineWidth: borderWidth)
        }
    }
}

private struct FlipCardFaceModifier: ViewModifier, Animatable {
    var angle: Double

    var animatableData: Double {
        get { angle }
        set { angle = newValue }
    }

    func body(content: Content) -> some View {
        content
            .opacity(abs(angle) < EditorialDimensions.flashcardFlipHalfAngle ? 1 : 0)
            .rotation3DEffect(
                .degrees(angle),
                axis: (x: 0, y: 1, z: 0),
                perspective: EditorialDimensions.flashcardFlipPerspective
            )
    }
}

private struct FlashcardManageList: View {
    let flashcards: [FlashcardItem]
    let onEdit: (FlashcardItem) -> Void
    let onRequestDelete: (FlashcardItem) -> Void

    var body: some View {
        List {
            ForEach(flashcards, id: \.identifier) { card in
                FlashcardManageRow(card: card, onTap: { onEdit(card) })
                    .listRowSeparator(.hidden)
                    .listRowBackground(Color.clear)
                    .listRowInsets(
                        EdgeInsets(
                            top: EditorialDimensions.spacingSmall,
                            leading: EditorialDimensions.screenHorizontalPadding,
                            bottom: EditorialDimensions.spacingSmall,
                            trailing: EditorialDimensions.screenHorizontalPadding
                        )
                    )
                    .swipeActions(edge: .trailing, allowsFullSwipe: false) {
                        Button("action_delete", role: .destructive) {
                            onRequestDelete(card)
                        }
                    }
            }
        }
        .listStyle(.plain)
        .scrollContentBackground(.hidden)
        .background(EditorialColors.background)
    }
}

private struct FlashcardManageRow: View {
    let card: FlashcardItem
    let onTap: () -> Void

    var body: some View {
        Button(action: onTap) {
            VStack(alignment: .leading, spacing: EditorialDimensions.spacingSmall) {
                Text("flashcards_face_question")
                    .font(EditorialTypography.sectionLabel)
                    .foregroundStyle(EditorialColors.primary)
                Text(card.prompt)
                    .font(EditorialTypography.editorialCardTitle)
                    .foregroundStyle(EditorialColors.onBackground)
                Divider()
                    .overlay(EditorialColors.outlineVariant)
                Text("flashcards_face_answer")
                    .font(EditorialTypography.sectionLabel)
                    .foregroundStyle(EditorialColors.onSurfaceVariant)
                Text(card.answer)
                    .font(EditorialTypography.body)
                    .foregroundStyle(EditorialColors.onSurfaceVariant)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(EditorialDimensions.cardPadding)
            .background(
                EditorialColors.surfaceLow,
                in: RoundedRectangle(cornerRadius: EditorialDimensions.cardCornerRadius)
            )
            .overlay {
                RoundedRectangle(cornerRadius: EditorialDimensions.cardCornerRadius)
                    .strokeBorder(EditorialColors.outlineVariant, lineWidth: EditorialDimensions.cardBorderWidth)
            }
        }
        .buttonStyle(.plain)
        .accessibilityElement(children: .combine)
        .accessibilityHint("flashcards_edit_card_hint")
    }
}
