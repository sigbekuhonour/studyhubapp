import SwiftUI

struct FolderRow: View {
    let name: String
    let accentStyle: FolderAccentStyle
    let noteCount: Int
    let flashcardCount: Int

    var body: some View {
        HStack(spacing: EditorialDimensions.spacingMedium) {
            Capsule()
                .fill(accentStyle.accent)
                .frame(
                    width: EditorialDimensions.folderAccentStripeWidth,
                    height: EditorialDimensions.folderAccentStripeHeight
                )
                .accessibilityHidden(true)
            Image(systemName: "folder.fill")
                .font(EditorialTypography.rowIcon)
                .foregroundStyle(accentStyle.accent)
                .frame(width: EditorialDimensions.folderIconSize, height: EditorialDimensions.folderIconSize)
                .background(accentStyle.container, in: RoundedRectangle(cornerRadius: EditorialDimensions.compactCornerRadius))
                .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: EditorialDimensions.spacingTiny) {
                Text(name)
                    .font(EditorialTypography.editorialCardTitle)
                    .foregroundStyle(EditorialColors.onBackground)
                HStack(spacing: EditorialDimensions.spacingSmall) {
                    Text("folder_note_count \(noteCount)")
                        .font(EditorialTypography.caption)
                        .foregroundStyle(EditorialColors.onSurfaceVariant)
                    EditorialPillBadge(
                        title: "folder_flashcard_count \(flashcardCount)",
                        containerColor: accentStyle.container,
                        contentColor: accentStyle.onContainer
                    )
                }
            }
            Spacer()
            Image(systemName: "chevron.right")
                .font(EditorialTypography.caption)
                .foregroundStyle(EditorialColors.outline)
                .accessibilityHidden(true)
        }
        .padding(EditorialDimensions.cardPadding)
        .background(EditorialColors.surfaceLow, in: RoundedRectangle(cornerRadius: EditorialDimensions.cardCornerRadius))
        .overlay {
            RoundedRectangle(cornerRadius: EditorialDimensions.cardCornerRadius)
                .strokeBorder(EditorialColors.outlineVariant, lineWidth: EditorialDimensions.cardBorderWidth)
        }
        .accessibilityElement(children: .combine)
    }
}

#Preview {
    FolderRow(name: String(localized: "accent_ocean"), accentStyle: .ocean, noteCount: 4, flashcardCount: 12)
        .padding()
}
