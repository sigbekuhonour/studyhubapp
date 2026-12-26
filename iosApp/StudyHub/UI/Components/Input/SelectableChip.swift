import SwiftUI

struct SelectableChip: View {
    let title: String
    let isSelected: Bool
    let onToggle: () -> Void

    var body: some View {
        Button(action: onToggle) {
            HStack(spacing: EditorialDimensions.spacingSmall) {
                if isSelected {
                    Image(systemName: "checkmark")
                        .accessibilityHidden(true)
                }
                Text(title)
                    .font(EditorialTypography.badge)
            }
            .foregroundStyle(isSelected ? EditorialColors.onPrimaryContainer : EditorialColors.onBackground)
            .padding(.horizontal, EditorialDimensions.spacingRegular)
            .padding(.vertical, EditorialDimensions.spacingMedium)
            .frame(maxWidth: .infinity)
            .background(
                isSelected ? EditorialColors.primaryContainer : EditorialColors.surface,
                in: Capsule()
            )
            .overlay {
                Capsule().strokeBorder(
                    isSelected ? EditorialColors.primary : EditorialColors.outlineVariant,
                    lineWidth: EditorialDimensions.cardBorderWidth
                )
            }
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }
}

#Preview {
    SelectableChip(title: String(localized: "accent_sage"), isSelected: true, onToggle: {})
        .padding()
}
