import SwiftUI

struct ErrorBanner: View {
    let message: String
    let onDismiss: () -> Void

    var body: some View {
        HStack(alignment: .top, spacing: EditorialDimensions.spacingMedium) {
            Image(systemName: "exclamationmark.triangle.fill")
                .foregroundStyle(EditorialColors.error)
                .accessibilityHidden(true)
            Text(message)
                .font(EditorialTypography.body)
                .foregroundStyle(EditorialColors.onErrorContainer)
                .frame(maxWidth: .infinity, alignment: .leading)
            Button(action: onDismiss) {
                Image(systemName: "xmark")
                    .foregroundStyle(EditorialColors.onErrorContainer)
            }
            .accessibilityLabel("error_banner_dismiss_accessibility")
        }
        .padding(EditorialDimensions.cardPadding)
        .background(
            EditorialColors.errorContainer,
            in: RoundedRectangle(cornerRadius: EditorialDimensions.compactCornerRadius)
        )
        .accessibilityElement(children: .contain)
    }
}

#Preview {
    ErrorBanner(message: String(localized: "error_storage"), onDismiss: {})
        .padding()
}
