import SwiftUI

private struct ErrorBannerInset: ViewModifier {
    let message: String?
    let onDismiss: () -> Void

    func body(content: Content) -> some View {
        content
            .safeAreaInset(edge: .top, spacing: 0) {
                if let message {
                    ErrorBanner(message: message, onDismiss: onDismiss)
                        .padding(.horizontal, EditorialDimensions.screenHorizontalPadding)
                        .padding(.vertical, EditorialDimensions.spacingSmall)
                }
            }
            .onChange(of: message) { _, updatedMessage in
                if let updatedMessage {
                    AccessibilityNotification.Announcement(updatedMessage).post()
                }
            }
    }
}

extension View {
    func errorBanner(message: String?, onDismiss: @escaping () -> Void) -> some View {
        modifier(ErrorBannerInset(message: message, onDismiss: onDismiss))
    }
}
