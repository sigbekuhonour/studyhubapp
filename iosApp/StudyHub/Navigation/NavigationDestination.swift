enum NavigationDestination: Hashable {
    case noteList(folderId: EntityIdentifier, startsWithNewNote: Bool)
    case noteEditor(noteId: EntityIdentifier)
    case flashcards(noteId: EntityIdentifier)
}
