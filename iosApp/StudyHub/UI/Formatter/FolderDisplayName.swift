import Foundation
import Shared

enum FolderDisplayName {
    static func title(for folder: FolderListItem) -> String {
        switch folder.type {
        case .quickNotes: String(localized: "folder_quick_notes")
        case .trash: String(localized: "folder_trash")
        case .custom: folder.name
        }
    }

    static func title(for noteListState: NoteListUiState) -> String {
        if noteListState.isTrash {
            return String(localized: "folder_trash")
        }
        if isQuickNotes(noteListState.folderId) {
            return String(localized: "folder_quick_notes")
        }
        return noteListState.folderName
    }

    private static func isQuickNotes(_ folderId: Any) -> Bool {
        EntityIdentifier(rawValue: folderId) == EntityIdentifier(rawValue: SystemFolderIds.shared.quickNotesFolderId)
    }
}
