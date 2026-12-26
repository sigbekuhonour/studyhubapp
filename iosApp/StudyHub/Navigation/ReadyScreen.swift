import SwiftUI

struct ReadyScreen: View {
    var body: some View {
        NavigationStack {
            StoreScopedView(makeStore: { SharedAppHost.shared.makeFoldersStore() }) { store in
                FoldersScreen(store: store)
            }
            .navigationDestination(for: NavigationDestination.self) { destination in
                DestinationView(destination: destination)
            }
        }
    }
}
