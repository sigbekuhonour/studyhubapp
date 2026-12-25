import Shared
import SwiftUI

enum SmokeTestState: Equatable {
    case loading
    case succeeded(String)
    case failed(String)
}

struct ContentView: View {
    @State private var state: SmokeTestState = .loading

    var body: some View {
        NavigationStack {
            VStack(spacing: 16) {
                switch state {
                case .loading:
                    ProgressView()
                        .accessibilityLabel(String(localized: "smoke_test_loading_accessibility"))
                    Text("smoke_test_loading")
                        .font(.body)
                        .foregroundStyle(.secondary)
                case .succeeded(let message):
                    Image(systemName: "checkmark.circle.fill")
                        .font(.largeTitle)
                        .foregroundStyle(.green)
                        .accessibilityLabel(String(localized: "smoke_test_success_accessibility"))
                    Text("smoke_test_success_title")
                        .font(.headline)
                    Text(message)
                        .font(.body)
                        .multilineTextAlignment(.center)
                        .foregroundStyle(.secondary)
                case .failed(let errorMessage):
                    Image(systemName: "exclamationmark.triangle.fill")
                        .font(.largeTitle)
                        .foregroundStyle(.red)
                        .accessibilityLabel(String(localized: "smoke_test_error_accessibility"))
                    Text("smoke_test_error_title")
                        .font(.headline)
                    Text(errorMessage)
                        .font(.body)
                        .multilineTextAlignment(.center)
                        .foregroundStyle(.secondary)
                }
            }
            .padding()
            .navigationTitle(Text("app_title"))
            .task {
                await runDatabaseSmokeTest()
            }
        }
    }

    @MainActor
    private func runDatabaseSmokeTest() async {
        state = .loading
        do {
            let helper = IosBootstrapHelper()
            let result = try await helper.verifyWorkspaceBootstrap()
            state = .succeeded(result)
        } catch {
            state = .failed(error.localizedDescription)
        }
    }
}

#Preview {
    ContentView()
}
