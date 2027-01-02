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
