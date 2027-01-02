import Shared
import SwiftUI

struct FoldersScreen: View {
    let store: FoldersStore
    let onOpenDestination: (NavigationDestination) -> Void

    @State private var searchText = ""
    @State private var isPresentingCreateSheet = false
    @State private var isPresentingSettings = false
    @State private var renameTarget: FolderEditTarget?
    @State private var deleteTarget: FolderEditTarget?
    @State private var isAwaitingFolderSubmission = false

    var body: some View {
        List {
            offlineBadgeRow
            quickAccessSection
            customFoldersSection
        }
        .listStyle(.plain)
        .scrollContentBackground(.hidden)
        .contentMargins(.bottom, EditorialDimensions.listSearchBottomInset, for: .scrollContent)
        .background(EditorialColors.background)
        .navigationTitle("folders_title")
        .searchable(text: $searchText, prompt: Text("folders_search_prompt"))
        .onChange(of: searchText) { _, updatedQuery in
            store.updateSearchQuery(updatedQuery)
        }
        .toolbar { toolbarContent }
        .errorBanner(message: errorMessage, onDismiss: store.dismissError)
        .onChange(of: store.uiState.customFolders) {
            if isAwaitingFolderSubmission { closeFolderSheets() }
        }
        .onChange(of: errorMessage) { _, updatedMessage in
            if updatedMessage != nil { isAwaitingFolderSubmission = false }
        }
        .sheet(isPresented: $isPresentingCreateSheet) { createSheet }
        .sheet(item: $renameTarget) { target in renameSheet(for: target) }
        .sheet(isPresented: $isPresentingSettings) { settingsSheet }
        .alert(
            "folder_delete_title",
            isPresented: isPresentingDeleteAlert,
            presenting: deleteTarget
        ) { target in
            Button("action_delete", role: .destructive) { store.deleteFolder(target.folderId) }
            Button("action_cancel", role: .cancel) {}
        } message: { _ in
            Text("folder_delete_message")
        }
    }

    private var errorMessage: String? {
        store.uiState.error.map(DomainErrorMapper.message(for:))
    }

    private var isPresentingDeleteAlert: Binding<Bool> {
        Binding(
            get: { deleteTarget != nil },
            set: { isPresenting in
                if isPresenting == false { deleteTarget = nil }
            }
        )
    }

    private var offlineBadgeRow: some View {
        HStack {
            OfflineBadge()
            Spacer()
        }
        .listRowSeparator(.hidden)
        .listRowBackground(Color.clear)
    }

    private var quickAccessSection: some View {
        Section {
            HStack(spacing: EditorialDimensions.spacingMedium) {
                ForEach(store.uiState.quickAccessFolders, id: \.identifier) { folder in
                    Button {
                        onOpenDestination(.noteList(folderId: folder.identifier, startsWithNewNote: false))
                    } label: {
                        quickAccessCard(for: folder)
                    }
                    .buttonStyle(.plain)
                }
            }
            .listRowSeparator(.hidden)
            .listRowBackground(Color.clear)
        } header: {
            sectionHeader("folders_quick_access_section")
        }
    }

    private func quickAccessCard(for folder: FolderListItem) -> some View {
        QuickAccessCard(
            title: folder.type == .trash ? "folder_trash" : "folder_quick_notes",
            systemImageName: folder.type == .trash ? "trash.fill" : "bolt.fill",
            noteCount: Int(folder.noteCount)
        )
    }

    private var customFoldersSection: some View {
        Section {
            if store.uiState.customFolders.isEmpty && store.uiState.isLoading == false && searchText.isEmpty {
                emptyFoldersRow
            }
            ForEach(store.uiState.customFolders, id: \.identifier) { folder in
                customFolderRow(for: folder)
            }
        } header: {
            sectionHeader("folders_subjects_section")
        }
    }

    private var emptyFoldersRow: some View {
        HStack {
            Spacer()
            EmptyStateCard(
                systemImageName: "folder.badge.plus",
                title: String(localized: "folders_empty_title"),
                message: String(localized: "folders_empty_message"),
                actionTitle: String(localized: "folders_empty_action"),
                onAction: { isPresentingCreateSheet = true }
            )
            Spacer()
        }
        .listRowSeparator(.hidden)
        .listRowBackground(Color.clear)
    }

    private func customFolderRow(for folder: FolderListItem) -> some View {
        let editTarget = FolderEditTarget(folder: folder)
        return FolderRow(
            name: folder.name,
            accentStyle: FolderAccentStyle.resolve(accentKey: folder.accentKey, fallbackSeed: folder.name),
            noteCount: Int(folder.noteCount),
            flashcardCount: Int(folder.flashcardCount)
        )
        .background {
            NavigationLink(value: NavigationDestination.noteList(folderId: folder.identifier, startsWithNewNote: false)) {
                EmptyView()
            }
            .opacity(0)
        }
        .listRowSeparator(.hidden)
        .listRowBackground(Color.clear)
        .swipeActions(edge: .trailing) {
            Button("action_delete", role: .destructive) { deleteTarget = editTarget }
            Button("action_rename") { renameTarget = editTarget }
                .tint(EditorialColors.primary)
        }
        .contextMenu {
            Button("action_rename", systemImage: "pencil") { renameTarget = editTarget }
            Button("action_delete", systemImage: "trash", role: .destructive) { deleteTarget = editTarget }
        }
    }

    private func sectionHeader(_ title: LocalizedStringKey) -> some View {
        Text(title)
            .font(EditorialTypography.sectionLabel)
            .foregroundStyle(EditorialColors.onSurfaceVariant)
            .textCase(nil)
    }

    @ToolbarContentBuilder
    private var toolbarContent: some ToolbarContent {
        ToolbarItem(placement: .topBarLeading) {
            Button {
                isPresentingSettings = true
            } label: {
                Image(systemName: "gearshape")
            }
            .accessibilityLabel("folders_settings_accessibility")
        }
        ToolbarItemGroup(placement: .topBarTrailing) {
            NavigationLink(value: NavigationDestination.noteList(folderId: quickNotesIdentifier, startsWithNewNote: true)) {
                Image(systemName: "square.and.pencil")
            }
            .accessibilityLabel("folders_quick_note_accessibility")
            Button {
                isPresentingCreateSheet = true
            } label: {
                Image(systemName: "folder.badge.plus")
            }
            .accessibilityLabel("folders_create_accessibility")
        }
    }

    private var quickNotesIdentifier: EntityIdentifier {
        EntityIdentifier(rawValue: SystemFolderIds.shared.quickNotesFolderId)
    }

    private var createSheet: some View {
        FolderFormSheet(
            title: "folder_form_create_title",
            confirmTitle: "action_create",
            initialName: "",
            initialAccent: .sage,
            showsAccentSelection: true,
            errorMessage: errorMessage,
            onDismissError: store.dismissError,
            onConfirm: { name, accentStyle in
                store.dismissError()
                isAwaitingFolderSubmission = true
                store.createFolder(name: name, accentKey: accentStyle.rawValue)
            },
            onCancel: closeFolderSheets
        )
    }

    private func closeFolderSheets() {
        isAwaitingFolderSubmission = false
        isPresentingCreateSheet = false
        renameTarget = nil
    }

    private func submitRename(of target: FolderEditTarget, to name: String) {
        guard name.trimmingCharacters(in: .whitespacesAndNewlines) != target.name else {
            closeFolderSheets()
            return
        }
        store.dismissError()
        isAwaitingFolderSubmission = true
        store.renameFolder(target.folderId, to: name)
    }

    private func renameSheet(for target: FolderEditTarget) -> some View {
        FolderFormSheet(
            title: "folder_form_rename_title",
            confirmTitle: "action_save",
            initialName: target.name,
            initialAccent: FolderAccentStyle.resolve(accentKey: target.accentKey, fallbackSeed: target.name),
            showsAccentSelection: false,
            errorMessage: errorMessage,
            onDismissError: store.dismissError,
            onConfirm: { name, _ in submitRename(of: target, to: name) },
            onCancel: closeFolderSheets
        )
    }

    private var settingsSheet: some View {
        SettingsSheet(
            themePreference: store.uiState.themePreference,
            onSelectThemePreference: store.updateThemePreference,
            onClose: { isPresentingSettings = false }
        )
    }
}

private struct FolderEditTarget: Identifiable {
    let folderId: EntityIdentifier
    let name: String
    let accentKey: String?

    var id: EntityIdentifier { folderId }

    init(folder: FolderListItem) {
        folderId = folder.identifier
        name = folder.name
        accentKey = folder.accentKey
    }
}
