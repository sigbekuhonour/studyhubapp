import SwiftUI

@main
struct StudyHubApp: App {
    @State private var isLaunching = true

    var body: some Scene {
        WindowGroup {
            Group {
                if isLaunching {
                    SplashScreen()
                } else {
                    ContentView()
                }
            }
            .animation(.easeOut(duration: 0.25), value: isLaunching)
            .task {
                try? await Task.sleep(for: .milliseconds(350))
                isLaunching = false
            }
        }
    }
}
