import SwiftUI

struct FolderFormSheet: View {
    let title: LocalizedStringKey
    let confirmTitle: LocalizedStringKey
    let showsAccentSelection: Bool
    let errorMessage: String?
    let onDismissError: () -> Void
    let onConfirm: (String, FolderAccentStyle) -> Void
    let onCancel: () -> Void

    @State private var name: String
    @State private var selectedAccent: FolderAccentStyle

    init(
        title: LocalizedStringKey,
        confirmTitle: LocalizedStringKey,
        initialName: String,
        initialAccent: FolderAccentStyle,
        showsAccentSelection: Bool,
        errorMessage: String?,
        onDismissError: @escaping () -> Void,
        onConfirm: @escaping (String, FolderAccentStyle) -> Void,
        onCancel: @escaping () -> Void
    ) {
        self.title = title
        self.confirmTitle = confirmTitle
        self.showsAccentSelection = showsAccentSelection
        self.errorMessage = errorMessage
        self.onDismissError = onDismissError
        self.onConfirm = onConfirm
        self.onCancel = onCancel
        _name = State(initialValue: initialName)
        _selectedAccent = State(initialValue: initialAccent)
    }

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    TextField("folder_form_name_placeholder", text: $name)
                        .accessibilityLabel("folder_form_name_accessibility")
                }
                if showsAccentSelection {
                    Section("folder_form_accent_section") {
                        accentSwatches
                    }
                }
            }
            .scrollContentBackground(.hidden)
            .background(EditorialColors.background)
            .navigationTitle(title)
            .navigationBarTitleDisplayMode(.inline)
            .errorBanner(message: errorMessage, onDismiss: onDismissError)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("action_cancel", action: onCancel)
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(confirmTitle) { onConfirm(name, selectedAccent) }
                        .disabled(isNameBlank)
                }
            }
        }
        .presentationDetents([.medium])
    }

    private var isNameBlank: Bool {
        name.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
    }

    private var accentSwatches: some View {
        HStack(spacing: EditorialDimensions.spacingMedium) {
            ForEach(FolderAccentStyle.allCases) { accentStyle in
                swatch(for: accentStyle)
            }
        }
        .frame(maxWidth: .infinity)
    }

    private func swatch(for accentStyle: FolderAccentStyle) -> some View {
        let isSelected = accentStyle == selectedAccent
        return Button {
            selectedAccent = accentStyle
        } label: {
            Circle()
                .fill(accentStyle.accent)
                .frame(width: EditorialDimensions.accentSwatchSize, height: EditorialDimensions.accentSwatchSize)
                .overlay {
                    Circle().strokeBorder(
                        isSelected ? EditorialColors.onBackground : Color.clear,
                        lineWidth: EditorialDimensions.accentSwatchSelectedRingWidth
                    )
                }
        }
        .buttonStyle(.plain)
        .accessibilityLabel(accentStyle.localizedName)
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }
}

#Preview {
    FolderFormSheet(
        title: "folder_form_create_title",
        confirmTitle: "action_create",
        initialName: "",
        initialAccent: .sage,
        showsAccentSelection: true,
        errorMessage: nil,
        onDismissError: {},
        onConfirm: { _, _ in },
        onCancel: {}
    )
}
