import Shared
import SwiftUI

struct FlashcardFlipCard: View {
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
            .frame(maxWidth: .infinity, maxHeight: .infinity)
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
            GeometryReader { proxy in
                ScrollView {
                    Text(bodyText)
                        .font(bodyFont)
                        .foregroundStyle(EditorialColors.onBackground)
                        .multilineTextAlignment(.center)
                        .frame(maxWidth: .infinity, minHeight: proxy.size.height)
                }
            }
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
