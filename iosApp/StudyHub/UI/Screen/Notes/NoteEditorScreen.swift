import Shared
import SwiftUI

struct NoteEditorScreen: View {
    let store: NoteEditorStore

    @Environment(\.dismiss) private var dismiss
    @Environment(\.scenePhase) private var scenePhase
    @Environment(\.dynamicTypeSize) private var dynamicTypeSize
    @State private var draftTitle = ""
    @State private var draftContent = ""
    @State private var hasLoadedDraft = false
    @State private var isPresentingMoveSheet = false
    @State private var isPresentingFlashcardSheet = false
    @State private var isAwaitingFlashcardSubmission = false
    @State private var isConfirmingMoveToTrash = false

    var body: some View {
        editorContent
            .background(EditorialColors.background.ignoresSafeArea())
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { toolbarContent }
            .safeAreaInset(edge: .bottom, spacing: 0) { bottomBar }
            .errorBanner(message: errorMessage, onDismiss: store.dismissError)
            .sheet(isPresented: $isPresentingMoveSheet) { moveSheet }
            .sheet(isPresented: $isPresentingFlashcardSheet) { flashcardSheet }
            .confirmationDialog("editor_trash_title", isPresented: $isConfirmingMoveToTrash, titleVisibility: .visible) {
                Button("note_move_to_trash", role: .destructive, action: store.moveToTrash)
                Button("action_cancel", role: .cancel) {}
            } message: {
                Text("editor_trash_message")
            }
            .onAppear(perform: loadDraftIfNeeded)
            .onChange(of: store.uiState.isLoading) { loadDraftIfNeeded() }
            .onChange(of: store.uiState.flashcardCount) {
                if isAwaitingFlashcardSubmission { closeFlashcardSheet() }
            }
            .onChange(of: errorMessage) { _, updatedMessage in
                if updatedMessage != nil { isAwaitingFlashcardSubmission = false }
            }
            .onChange(of: draftTitle) { _, updatedTitle in store.updateTitle(updatedTitle) }
            .onChange(of: draftContent) { _, updatedContent in store.updateContent(updatedContent) }
            .onChange(of: store.uiState.shouldCloseEditor) { _, shouldClose in
                if shouldClose { dismiss() }
            }
            .onChange(of: scenePhase) { _, updatedPhase in
                if updatedPhase == .background { store.flushPendingSave() }
            }
            .onDisappear(perform: store.flushPendingSave)
    }

    private var errorMessage: String? {
        store.uiState.error.map(DomainErrorMapper.message(for:))
    }

    private var noteIdentifier: EntityIdentifier {
        EntityIdentifier(rawValue: store.uiState.noteId)
    }

    private var currentFolderIdentifier: EntityIdentifier? {
        store.uiState.folderId.map { EntityIdentifier(rawValue: $0) }
    }

    private var currentFolder: FolderListItem? {
        guard let currentFolderIdentifier else { return nil }
        return store.uiState.availableFolders.first { $0.identifier == currentFolderIdentifier }
    }

    private func loadDraftIfNeeded() {
        let uiState = store.uiState
        guard hasLoadedDraft == false, uiState.isLoading == false, uiState.isNoteMissing == false else { return }
        hasLoadedDraft = true
        draftTitle = uiState.title
        draftContent = uiState.content
    }

    @ViewBuilder
    private var editorContent: some View {
        if store.uiState.isNoteMissing {
            EmptyStateCard(
                systemImageName: "doc.questionmark",
                title: String(localized: "editor_missing_title"),
                message: String(localized: "editor_missing_message")
            )
        } else {
            ScrollView {
                VStack(alignment: .leading, spacing: EditorialDimensions.spacingRegular) {
                    metadataRow
                    TextField("editor_title_placeholder", text: $draftTitle, axis: .vertical)
                        .font(EditorialTypography.editorTitle)
                        .foregroundStyle(EditorialColors.onBackground)
                        .accessibilityLabel("editor_title_accessibility")
                    Divider()
                        .overlay(EditorialColors.outlineVariant)
                    TextField("editor_body_placeholder", text: $draftContent, axis: .vertical)
                        .font(EditorialTypography.body)
                        .foregroundStyle(EditorialColors.onBackground)
                        .lineLimit(EditorialDimensions.editorBodyMinimumLineCount...)
                        .accessibilityLabel("editor_body_accessibility")
                }
                .padding(.horizontal, EditorialDimensions.screenHorizontalPadding)
                .padding(.top, EditorialDimensions.spacingRegular)
            }
            .scrollDismissesKeyboard(.interactively)
        }
    }

    @ViewBuilder
    private var saveStatusPill: some View {
        switch store.uiState.saveStatus {
        case .idle:
            EmptyView()
        case .saving:
            EditorialPillBadge(
                title: "save_status_saving",
                containerColor: EditorialColors.savingBadgeContainer,
                contentColor: EditorialColors.onSavingBadge
            )
        case .saved:
            EditorialPillBadge(
                title: "save_status_saved",
                containerColor: EditorialColors.savedBadgeContainer,
                contentColor: EditorialColors.onSavedBadge
            )
        case .error:
            EditorialPillBadge(
                title: "save_status_error",
                containerColor: EditorialColors.errorContainer,
                contentColor: EditorialColors.onErrorContainer
            )
        }
    }

    @ToolbarContentBuilder
    private var toolbarContent: some ToolbarContent {
        ToolbarItem(placement: .principal) {
            saveStatusPill
        }
        ToolbarItemGroup(placement: .topBarTrailing) {
            Button(action: store.togglePin) {
                Image(systemName: store.uiState.isPinned ? "pin.fill" : "pin")
            }
            .accessibilityLabel(pinAccessibilityLabel)
            Menu {
                Button("editor_move_to_folder", systemImage: "folder") { isPresentingMoveSheet = true }
                if store.uiState.isInTrash == false {
                    Button("note_move_to_trash", systemImage: "trash", role: .destructive) {
                        isConfirmingMoveToTrash = true
                    }
                }
            } label: {
                Image(systemName: "ellipsis.circle")
            }
            .accessibilityLabel("editor_more_accessibility")
        }
    }

    private var pinAccessibilityLabel: LocalizedStringKey {
        store.uiState.isPinned ? "note_unpin" : "note_pin"
    }

    private var metadataRow: some View {
        HStack(spacing: EditorialDimensions.spacingMedium) {
            if store.uiState.isInTrash {
                EditorialPillBadge(
                    title: "editor_trash_readonly_badge",
                    containerColor: EditorialColors.errorContainer,
                    contentColor: EditorialColors.onErrorContainer
                )
            } else {
                folderChipButton
            }
            Spacer()
            Text("editor_word_count \(Int(store.uiState.wordCount))")
                .font(EditorialTypography.caption)
                .foregroundStyle(EditorialColors.onSurfaceVariant)
        }
    }

    private var resolvedFolderTitle: String {
        if let folder = currentFolder {
            return FolderDisplayName.title(for: folder)
        }
        let quickNotesId = EntityIdentifier(rawValue: SystemFolderIds.shared.quickNotesFolderId)
        if currentFolderIdentifier == quickNotesId {
            return String(localized: "folder_quick_notes")
        }
        return String(localized: "editor_folder_chip_fallback")
    }

    private var folderChipButton: some View {
        let folder = currentFolder
        let accentStyle: FolderAccentStyle? = if let folder, folder.isSystemFolder == false {
            FolderAccentStyle.resolve(accentKey: folder.accentKey, fallbackSeed: folder.name)
        } else {
            nil
        }
        let containerColor = accentStyle?.container ?? EditorialColors.surface
        let contentColor = accentStyle?.onContainer ?? EditorialColors.onSurfaceVariant

        return Button {
            isPresentingMoveSheet = true
        } label: {
            HStack(spacing: EditorialDimensions.spacingSmall) {
                if let accentStyle {
                    StatusDot(color: accentStyle.accent)
                } else {
                    Image(systemName: "folder")
                        .font(EditorialTypography.badge)
                        .foregroundStyle(contentColor)
                }
                Text(resolvedFolderTitle)
                    .font(EditorialTypography.badge)
                    .foregroundStyle(contentColor)
                    .lineLimit(1)
            }
            .padding(.horizontal, EditorialDimensions.badgeHorizontalPadding)
            .padding(.vertical, EditorialDimensions.badgeVerticalPadding)
            .background(containerColor, in: Capsule())
            .frame(minHeight: EditorialDimensions.minimumTouchTarget)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityHint("editor_move_to_folder")
    }

    private var bottomBar: some View {
        VStack(spacing: 0) {
            Divider()
                .overlay(EditorialColors.outlineVariant)
            Group {
                if dynamicTypeSize.isAccessibilitySize {
                    VStack(spacing: EditorialDimensions.spacingSmall) {
                        studyCardsAction
                        if store.uiState.isInTrash == false {
                            addCardAction(expandsFullWidth: true)
                        }
                    }
                } else {
                    HStack(spacing: EditorialDimensions.spacingMedium) {
                        studyCardsAction
                        if store.uiState.isInTrash == false {
                            addCardAction(expandsFullWidth: false)
                        }
                    }
                }
            }
            .padding(.horizontal, EditorialDimensions.screenHorizontalPadding)
            .padding(.vertical, EditorialDimensions.editorBottomBarPadding)
        }
        .background(EditorialColors.surfaceLow.ignoresSafeArea(edges: .bottom))
    }

    private var studyCardsAction: some View {
        NavigationLink(value: NavigationDestination.flashcards(noteId: noteIdentifier)) {
            Label("editor_study_cards \(Int(store.uiState.flashcardCount))", systemImage: "rectangle.stack")
                .font(EditorialTypography.button)
                .foregroundStyle(EditorialColors.onPrimaryContainer)
                .multilineTextAlignment(.center)
                .lineLimit(dynamicTypeSize.isAccessibilitySize ? nil : 1)
                .frame(maxWidth: .infinity, minHeight: EditorialDimensions.minimumTouchTarget)
                .padding(.horizontal, EditorialDimensions.spacingRegular)
                .padding(.vertical, EditorialDimensions.spacingTiny)
                .background(EditorialColors.primaryContainer, in: Capsule())
        }
        .buttonStyle(.plain)
    }

    private func addCardAction(expandsFullWidth: Bool) -> some View {
        Button {
            isPresentingFlashcardSheet = true
        } label: {
            Label("editor_add_card", systemImage: "plus")
                .font(EditorialTypography.button)
                .foregroundStyle(EditorialColors.onPrimary)
                .multilineTextAlignment(.center)
                .lineLimit(dynamicTypeSize.isAccessibilitySize ? nil : 1)
                .frame(
                    maxWidth: expandsFullWidth ? .infinity : nil,
                    minHeight: EditorialDimensions.minimumTouchTarget
                )
                .padding(.horizontal, EditorialDimensions.spacingRegular)
                .padding(.vertical, EditorialDimensions.spacingTiny)
                .background(EditorialColors.primary, in: Capsule())
        }
        .buttonStyle(.plain)
    }

    private var moveSheet: some View {
        MoveToFolderSheet(
            folders: store.uiState.availableFolders,
            currentFolderId: currentFolderIdentifier,
            onSelect: { targetFolderId in
                store.moveToFolder(targetFolderId)
                isPresentingMoveSheet = false
            },
            onCancel: { isPresentingMoveSheet = false }
        )
    }

    private func closeFlashcardSheet() {
        isAwaitingFlashcardSubmission = false
        isPresentingFlashcardSheet = false
    }

    private var flashcardSheet: some View {
        FlashcardFormSheet(
            errorMessage: errorMessage,
            onDismissError: store.dismissError,
            onSave: { prompt, answer in
                store.dismissError()
                isAwaitingFlashcardSubmission = true
                store.quickAddFlashcard(prompt: prompt, answer: answer)
            },
            onCancel: closeFlashcardSheet
        )
    }
}
