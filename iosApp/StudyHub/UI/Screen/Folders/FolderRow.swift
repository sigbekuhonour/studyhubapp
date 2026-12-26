import SwiftUI

struct FolderRow: View {
    let name: String
    let accentStyle: FolderAccentStyle
    let noteCount: Int
    let flashcardCount: Int

    var body: some View {
        HStack(spacing: EditorialDimensions.spacingRegular) {
            Image(systemName: "folder.fill")
                .font(EditorialTypography.rowIcon)
                .foregroundStyle(accentStyle.accent)
                .frame(width: EditorialDimensions.folderIconSize, height: EditorialDimensions.folderIconSize)
                .background(accentStyle.container, in: RoundedRectangle(cornerRadius: EditorialDimensions.compactCornerRadius))
                .accessibilityHidden(true)
            VStack(alignment: .leading, spacing: EditorialDimensions.spacingTiny) {
                Text(name)
                    .font(EditorialTypography.cardTitle)
                    .foregroundStyle(EditorialColors.onBackground)
                HStack(spacing: EditorialDimensions.spacingMedium) {
                    Text("folder_note_count \(noteCount)")
                    Text("folder_flashcard_count \(flashcardCount)")
                }
                .font(EditorialTypography.caption)
                .foregroundStyle(EditorialColors.onSurfaceVariant)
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
