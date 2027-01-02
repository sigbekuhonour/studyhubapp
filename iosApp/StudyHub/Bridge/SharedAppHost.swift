import Shared

@MainActor
final class SharedAppHost {
    static let shared = SharedAppHost()

    private let bridge = IosKoinBridge()

    private init() {}

    func makeAppEntryStore() -> AppEntryStore {
        AppEntryStore(owner: bridge.createAppEntryViewModelOwner())
    }

    func makeOnboardingStore() -> OnboardingStore {
        OnboardingStore(owner: bridge.createOnboardingViewModelOwner())
    }

    func makeFoldersStore() -> FoldersStore {
        FoldersStore(owner: bridge.createFoldersViewModelOwner())
    }

    func makeNoteListStore(folderId: EntityIdentifier) -> NoteListStore {
        NoteListStore(owner: bridge.createNoteListViewModelOwner(folderId: folderId.rawValue))
    }

    func makeNoteEditorStore(noteId: EntityIdentifier) -> NoteEditorStore {
        NoteEditorStore(owner: bridge.createNoteEditorViewModelOwner(noteId: noteId.rawValue))
    }

    func makeFlashcardsStore(noteId: EntityIdentifier) -> FlashcardsStore {
        FlashcardsStore(owner: bridge.createFlashcardsViewModelOwner(noteId: noteId.rawValue))
    }
}
