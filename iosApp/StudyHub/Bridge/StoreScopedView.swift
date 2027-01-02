import SwiftUI

struct StoreScopedView<Store: AnyObject, Content: View>: View {
    private let makeStore: () -> Store
    private let content: (Store) -> Content

    @State private var store: Store?

    init(makeStore: @escaping () -> Store, @ViewBuilder content: @escaping (Store) -> Content) {
        self.makeStore = makeStore
        self.content = content
    }

    var body: some View {
        if let store {
            content(store)
        } else {
            Color.clear.onAppear { store = makeStore() }
        }
    }
}
