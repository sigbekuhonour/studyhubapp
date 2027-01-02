import Shared

final class ViewModelLifecycle<ViewModel: AnyObject> {
    private var observationTasks: [Task<Void, Never>] = []
    private let owner: IosViewModelOwner<ViewModel>

    init(owner: IosViewModelOwner<ViewModel>) {
        self.owner = owner
    }

    @MainActor
    func observe<State>(
        _ flow: SkieSwiftStateFlow<State>,
        onChange: @escaping @MainActor (State) -> Void
    ) {
        let observationTask = Task { @MainActor in
            for await state in flow {
                onChange(state)
            }
        }
        observationTasks.append(observationTask)
    }

    deinit {
        observationTasks.forEach { $0.cancel() }
        owner.clear()
    }
}
