import SwiftUI

@main
struct StudyHubApp: App {
    @State private var appEntryStore = SharedAppHost.shared.makeAppEntryStore()

    var body: some Scene {
        WindowGroup {
            RootScreen(store: appEntryStore, onRetry: retryAppEntry)
                .preferredColorScheme(appEntryStore.themePreference.preferredColorScheme)
        }
    }

    private func retryAppEntry() {
        appEntryStore = SharedAppHost.shared.makeAppEntryStore()
    }
}
