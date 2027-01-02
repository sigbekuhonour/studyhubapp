import SwiftUI

struct ReadyScreen: View {
    @State private var navigationPath: [NavigationDestination] = []

    var body: some View {
        NavigationStack(path: $navigationPath) {
            StoreScopedView(makeStore: { SharedAppHost.shared.makeFoldersStore() }) { store in
                FoldersScreen(
                    store: store,
                    onOpenDestination: { navigationPath.append($0) }
                )
            }
            .navigationDestination(for: NavigationDestination.self) { destination in
                DestinationView(destination: destination)
            }
        }
    }
}
