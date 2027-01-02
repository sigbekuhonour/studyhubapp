import SwiftUI

struct NoteRow: View {
    let title: String
    let contentPreview: String
    let updatedDescription: String
    let isPinned: Bool
    let flashcardCount: Int

    var body: some View {
        VStack(alignment: .leading, spacing: EditorialDimensions.spacingSmall) {
            HStack(spacing: EditorialDimensions.spacingSmall) {
                if isPinned {
                    Image(systemName: "pin.fill")
                        .foregroundStyle(EditorialColors.onPinnedContainer)
                        .accessibilityLabel("note_pinned_accessibility")
                }
                Text(title)
                    .font(EditorialTypography.editorialCardTitle)
                    .foregroundStyle(EditorialColors.onBackground)
                    .lineLimit(EditorialDimensions.noteTitleLineLimit)
            }
            if contentPreview.isEmpty == false {
                Text(contentPreview)
                    .font(EditorialTypography.body)
                    .foregroundStyle(EditorialColors.onSurfaceVariant)
                    .lineLimit(EditorialDimensions.notePreviewLineLimit)
            }
            HStack(spacing: EditorialDimensions.spacingMedium) {
                Text(updatedDescription)
                if flashcardCount > 0 {
                    Text("note_flashcard_count \(flashcardCount)")
                }
            }
            .font(EditorialTypography.caption)
            .foregroundStyle(EditorialColors.outline)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(EditorialDimensions.cardPadding)
        .background(
            isPinned ? EditorialColors.pinnedContainer : EditorialColors.surfaceLow,
            in: RoundedRectangle(cornerRadius: EditorialDimensions.cardCornerRadius)
        )
        .overlay {
            RoundedRectangle(cornerRadius: EditorialDimensions.cardCornerRadius)
                .strokeBorder(EditorialColors.outlineVariant, lineWidth: EditorialDimensions.cardBorderWidth)
        }
        .accessibilityElement(children: .combine)
    }
}

#Preview {
    NoteRow(
        title: String(localized: "note_untitled"),
        contentPreview: String(localized: "folders_empty_message"),
        updatedDescription: TimestampFormatter.relativeDescription(epochMilliseconds: 0),
        isPinned: true,
        flashcardCount: 2
    )
    .padding()
}
