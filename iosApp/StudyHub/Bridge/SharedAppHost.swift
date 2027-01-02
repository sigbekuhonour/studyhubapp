import Shared

@MainActor
final class SharedAppHost {
    static let shared = SharedAppHost()

    private let container = IosAppContainer()

    private init() {}

    func makeAppEntryStore() -> AppEntryStore {
        AppEntryStore(owner: container.createAppEntryViewModelOwner())
    }

    func makeOnboardingStore() -> OnboardingStore {
        OnboardingStore(owner: container.createOnboardingViewModelOwner())
    }

    func makeFoldersStore() -> FoldersStore {
        FoldersStore(owner: container.createFoldersViewModelOwner())
    }

    func makeNoteListStore(folderId: EntityIdentifier) -> NoteListStore {
        NoteListStore(owner: container.createNoteListViewModelOwner(folderId: folderId.rawValue))
    }

    func makeNoteEditorStore(noteId: EntityIdentifier) -> NoteEditorStore {
        NoteEditorStore(owner: container.createNoteEditorViewModelOwner(noteId: noteId.rawValue))
    }
}
