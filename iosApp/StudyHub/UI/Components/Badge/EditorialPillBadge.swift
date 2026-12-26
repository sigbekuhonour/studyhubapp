import SwiftUI

struct EditorialPillBadge: View {
    let title: LocalizedStringKey
    let containerColor: Color
    let contentColor: Color
    var dotColor: Color?

    var body: some View {
        HStack(spacing: EditorialDimensions.spacingSmall) {
            if let dotColor {
                StatusDot(color: dotColor)
            }
            Text(title)
                .font(EditorialTypography.badge)
                .foregroundStyle(contentColor)
        }
        .padding(.horizontal, EditorialDimensions.badgeHorizontalPadding)
        .padding(.vertical, EditorialDimensions.badgeVerticalPadding)
        .background(containerColor, in: Capsule())
    }
}

#Preview {
    EditorialPillBadge(
        title: "save_status_saved",
        containerColor: EditorialColors.savedBadgeContainer,
        contentColor: EditorialColors.onSavedBadge,
        dotColor: EditorialColors.offlineDot
    )
}
