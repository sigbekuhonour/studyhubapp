import Shared

extension FolderListItem {
    var identifier: EntityIdentifier {
        EntityIdentifier(rawValue: id)
    }
}

extension NoteListItem {
    var identifier: EntityIdentifier {
        EntityIdentifier(rawValue: id)
    }
}

extension FlashcardItem {
    var identifier: EntityIdentifier {
        EntityIdentifier(rawValue: id)
    }
}
