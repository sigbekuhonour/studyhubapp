import SwiftUI

struct EmptyStateCard: View {
    let systemImageName: String
    let title: String
    let message: String
    var actionTitle: String?
    var onAction: (() -> Void)?

    @ScaledMetric private var iconSize = EditorialDimensions.emptyStateIconSize

    var body: some View {
        VStack(spacing: EditorialDimensions.spacingRegular) {
            Image(systemName: systemImageName)
                .font(.system(size: iconSize))
                .foregroundStyle(EditorialColors.primary)
                .accessibilityHidden(true)
            Text(title)
                .font(EditorialTypography.sectionTitle)
                .foregroundStyle(EditorialColors.onBackground)
            Text(message)
                .font(EditorialTypography.body)
                .foregroundStyle(EditorialColors.onSurfaceVariant)
                .multilineTextAlignment(.center)
            if let actionTitle, let onAction {
                Button(action: onAction) {
                    Text(actionTitle)
                        .font(EditorialTypography.button)
                        .padding(.horizontal, EditorialDimensions.spacingLarge)
                        .padding(.vertical, EditorialDimensions.spacingMedium)
                }
                .buttonStyle(.borderedProminent)
                .tint(EditorialColors.primary)
            }
        }
        .padding(EditorialDimensions.spacingLarge)
        .frame(maxWidth: EditorialDimensions.emptyStateMaximumWidth)
        .accessibilityElement(children: .contain)
    }
}

#Preview {
    EmptyStateCard(
        systemImageName: "folder",
        title: String(localized: "folders_empty_title"),
        message: String(localized: "folders_empty_message")
    )
}
