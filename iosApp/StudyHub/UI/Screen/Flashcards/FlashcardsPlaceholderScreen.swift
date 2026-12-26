import SwiftUI

struct FlashcardsPlaceholderScreen: View {
    var body: some View {
        EmptyStateCard(
            systemImageName: "rectangle.stack",
            title: String(localized: "flashcards_placeholder_title"),
            message: String(localized: "flashcards_placeholder_message")
        )
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(EditorialColors.background.ignoresSafeArea())
        .navigationTitle("flashcards_title")
        .navigationBarTitleDisplayMode(.inline)
    }
}

#Preview {
    NavigationStack {
        FlashcardsPlaceholderScreen()
    }
}
