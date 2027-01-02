import SwiftUI

struct DestinationView: View {
    let destination: NavigationDestination

    var body: some View {
        switch destination {
        case .noteList(let folderId, let startsWithNewNote):
            StoreScopedView(makeStore: { SharedAppHost.shared.makeNoteListStore(folderId: folderId) }) { store in
                NoteListScreen(store: store, startsWithNewNote: startsWithNewNote)
            }
        case .noteEditor(let noteId):
            StoreScopedView(makeStore: { SharedAppHost.shared.makeNoteEditorStore(noteId: noteId) }) { store in
                NoteEditorScreen(store: store)
            }
        case .flashcards(let noteId):
            StoreScopedView(makeStore: { SharedAppHost.shared.makeFlashcardsStore(noteId: noteId) }) { store in
                FlashcardsScreen(store: store)
            }
        }
    }
}
