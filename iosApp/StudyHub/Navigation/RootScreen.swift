import Shared
import SwiftUI

struct RootScreen: View {
    let store: AppEntryStore
    let onRetry: () -> Void

    var body: some View {
        switch onEnum(of: store.uiState) {
        case .loading:
            SplashScreen()
        case .needsOnboarding:
            StoreScopedView(makeStore: { SharedAppHost.shared.makeOnboardingStore() }) { onboardingStore in
                OnboardingScreen(store: onboardingStore)
            }
        case .ready:
            ReadyScreen()
        case .failed(let failure):
            failureView(for: failure.error)
        }
    }

    private func failureView(for error: any DomainError) -> some View {
        EmptyStateCard(
            systemImageName: "exclamationmark.triangle",
            title: String(localized: "startup_failed_title"),
            message: DomainErrorMapper.message(for: error),
            actionTitle: String(localized: "action_retry"),
            onAction: onRetry
        )
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(EditorialColors.background.ignoresSafeArea())
    }
}
