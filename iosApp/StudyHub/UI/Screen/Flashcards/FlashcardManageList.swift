import Shared
import SwiftUI

struct FlashcardManageList: View {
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
