import Shared
import SwiftUI

struct MoveToFolderSheet: View {
    let folders: [FolderListItem]
    let currentFolderId: EntityIdentifier?
    let onSelect: (EntityIdentifier) -> Void
    let onCancel: () -> Void

    var body: some View {
        NavigationStack {
            List(folders, id: \.identifier) { folder in
                Button {
                    onSelect(folder.identifier)
                } label: {
                    HStack {
                        Text(FolderDisplayName.title(for: folder))
                            .foregroundStyle(EditorialColors.onBackground)
                        Spacer()
                        if folder.identifier == currentFolderId {
                            Image(systemName: "checkmark")
                                .foregroundStyle(EditorialColors.primary)
                                .accessibilityLabel("move_sheet_current_folder_accessibility")
                        }
                    }
                }
            }
            .scrollContentBackground(.hidden)
            .background(EditorialColors.background)
            .navigationTitle("move_sheet_title")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("action_cancel", action: onCancel)
                }
            }
        }
        .presentationDetents([.medium, .large])
    }
}
