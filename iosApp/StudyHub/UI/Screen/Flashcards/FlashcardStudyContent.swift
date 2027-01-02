import Shared
import SwiftUI

struct FlashcardStudyContent: View {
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
            .layoutPriority(1)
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
                .foregroundStyle(EditorialColors.onPrimary)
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
