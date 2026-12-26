import SwiftUI

struct OfflineBadge: View {
    var body: some View {
        EditorialPillBadge(
            title: "offline_badge",
            containerColor: EditorialColors.offlineBadgeContainer,
            contentColor: EditorialColors.onOfflineBadge,
            dotColor: EditorialColors.offlineDot
        )
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("offline_badge_accessibility")
    }
}

#Preview {
    OfflineBadge()
}
