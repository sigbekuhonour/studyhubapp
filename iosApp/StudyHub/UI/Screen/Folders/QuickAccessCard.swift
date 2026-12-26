import SwiftUI

struct QuickAccessCard: View {
    let title: LocalizedStringKey
    let systemImageName: String
    let noteCount: Int

    var body: some View {
        VStack(alignment: .leading, spacing: EditorialDimensions.spacingSmall) {
            Image(systemName: systemImageName)
                .font(EditorialTypography.cardIcon)
                .foregroundStyle(EditorialColors.primary)
                .accessibilityHidden(true)
            Spacer(minLength: 0)
            Text(title)
                .font(EditorialTypography.cardTitle)
                .foregroundStyle(EditorialColors.onBackground)
            Text("folder_note_count \(noteCount)")
                .font(EditorialTypography.caption)
                .foregroundStyle(EditorialColors.onSurfaceVariant)
        }
        .padding(EditorialDimensions.cardPadding)
        .frame(maxWidth: .infinity, minHeight: EditorialDimensions.quickAccessCardMinimumHeight, alignment: .leading)
        .background(EditorialColors.surface, in: RoundedRectangle(cornerRadius: EditorialDimensions.cardCornerRadius))
        .overlay {
            RoundedRectangle(cornerRadius: EditorialDimensions.cardCornerRadius)
                .strokeBorder(EditorialColors.outlineVariant, lineWidth: EditorialDimensions.cardBorderWidth)
        }
        .accessibilityElement(children: .combine)
    }
}

#Preview {
    QuickAccessCard(title: "folder_quick_notes", systemImageName: "bolt.fill", noteCount: 3)
        .padding()
}
