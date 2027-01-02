import SwiftUI

@main
struct StudyHubApp: App {
    @State private var appEntryStore = SharedAppHost.shared.makeAppEntryStore()

    var body: some Scene {
        WindowGroup {
            RootScreen(store: appEntryStore)
                .preferredColorScheme(appEntryStore.themePreference.preferredColorScheme)
        }
    }
}
