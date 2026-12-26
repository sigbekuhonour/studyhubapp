import Shared
import SwiftUI

struct NoteListScreen: View {
    let store: NoteListStore
    let startsWithNewNote: Bool

    @State private var searchText = ""
    @State private var hasStartedNewNote = false
    @State private var createdNoteId: EntityIdentifier?
    @State private var isConfirmingEmptyTrash = false

    var body: some View {
        List {
            if store.uiState.isEmpty {
                emptyStateRow
            }
            ForEach(store.uiState.notes, id: \.identifier) { note in
                noteRow(for: note)
            }
        }
        .listStyle(.plain)
        .scrollContentBackground(.hidden)
        .background(EditorialColors.background)
        .navigationTitle(screenTitle)
        .navigationBarTitleDisplayMode(.inline)
        .searchable(text: $searchText, prompt: Text("notes_search_prompt"))
        .onChange(of: searchText) { _, updatedQuery in
            store.updateSearchQuery(updatedQuery)
        }
        .toolbar { toolbarContent }
        .errorBanner(message: errorMessage, onDismiss: store.dismissError)
        .navigationDestination(item: $createdNoteId) { noteId in
            DestinationView(destination: .noteEditor(noteId: noteId))
        }
        .onChange(of: pendingNavigationNoteId) { _, pendingNoteId in
            openCreatedNote(pendingNoteId)
        }
        .task { startNewNoteIfRequested() }
        .confirmationDialog("trash_empty_title", isPresented: $isConfirmingEmptyTrash, titleVisibility: .visible) {
            Button("trash_empty_action", role: .destructive, action: store.emptyTrash)
            Button("action_cancel", role: .cancel) {}
        } message: {
            Text("trash_empty_message")
        }
    }

    private var screenTitle: String {
        FolderDisplayName.title(for: store.uiState)
    }

    private var errorMessage: String? {
        store.uiState.error.map(DomainErrorMapper.message(for:))
    }

    private var pendingNavigationNoteId: EntityIdentifier? {
        store.uiState.pendingNavigationNoteId.map { EntityIdentifier(rawValue: $0) }
    }

    private var sortSelection: Binding<NoteSortOrder> {
        Binding(
            get: { store.uiState.sortOrder },
            set: { store.selectSortOrder($0) }
        )
    }

    private func startNewNoteIfRequested() {
        guard startsWithNewNote, hasStartedNewNote == false else { return }
        hasStartedNewNote = true
        store.createNote()
    }

    private func openCreatedNote(_ noteId: EntityIdentifier?) {
        guard let noteId else { return }
        createdNoteId = noteId
        store.consumePendingNavigationNoteId()
    }

    private var emptyStateRow: some View {
        HStack {
            Spacer()
            EmptyStateCard(
                systemImageName: store.uiState.isTrash ? "trash" : "note.text",
                title: String(localized: store.uiState.isTrash ? "trash_empty_state_title" : "notes_empty_title"),
                message: String(localized: store.uiState.isTrash ? "trash_empty_state_message" : "notes_empty_message")
            )
            Spacer()
        }
        .listRowSeparator(.hidden)
        .listRowBackground(Color.clear)
    }

    private func noteRow(for note: NoteListItem) -> some View {
        NavigationLink(value: NavigationDestination.noteEditor(noteId: note.identifier)) {
            NoteRow(
                title: note.title.isEmpty ? String(localized: "note_untitled") : note.title,
                contentPreview: note.contentPreview,
                updatedDescription: TimestampFormatter.relativeDescription(epochMilliseconds: note.updatedAtEpochMilliseconds),
                isPinned: note.isPinned,
                flashcardCount: Int(note.flashcardCount)
            )
        }
        .buttonStyle(.plain)
        .listRowSeparator(.hidden)
        .listRowBackground(Color.clear)
        .swipeActions(edge: .leading) {
            if store.uiState.isTrash == false {
                Button(pinActionTitle(for: note)) { store.togglePin(note.identifier) }
                    .tint(EditorialColors.primary)
            }
        }
        .swipeActions(edge: .trailing) {
            trailingActions(for: note)
        }
    }

    private func pinActionTitle(for note: NoteListItem) -> LocalizedStringKey {
        note.isPinned ? "note_unpin" : "note_pin"
    }

    @ViewBuilder
    private func trailingActions(for note: NoteListItem) -> some View {
        if store.uiState.isTrash {
            Button("note_delete_permanently", role: .destructive) { store.deletePermanently(note.identifier) }
            Button("note_restore") { store.restoreNote(note.identifier) }
                .tint(EditorialColors.primary)
        } else {
            Button("note_move_to_trash", role: .destructive) { store.moveToTrash(note.identifier) }
        }
    }

    @ToolbarContentBuilder
    private var toolbarContent: some ToolbarContent {
        if store.uiState.isTrash {
            ToolbarItem(placement: .topBarTrailing) {
                Button("trash_empty_action", role: .destructive) { isConfirmingEmptyTrash = true }
                    .disabled(store.uiState.notes.isEmpty)
            }
        } else {
            ToolbarItemGroup(placement: .topBarTrailing) {
                sortMenu
                Button(action: store.createNote) {
                    Image(systemName: "square.and.pencil")
                }
                .disabled(store.uiState.isCreatingNote)
                .accessibilityLabel("notes_create_accessibility")
            }
        }
    }

    private var sortMenu: some View {
        Menu {
            Picker("notes_sort_menu", selection: sortSelection) {
                Text("notes_sort_recent").tag(NoteSortOrder.updatedDesc)
                Text("notes_sort_title").tag(NoteSortOrder.titleAsc)
            }
        } label: {
            Image(systemName: "arrow.up.arrow.down")
        }
        .accessibilityLabel("notes_sort_accessibility")
    }
}
