import Shared
import SwiftUI

struct SettingsSheet: View {
    let themePreference: ThemePreference
    let onSelectThemePreference: (ThemePreference) -> Void
    let onClose: () -> Void

    var body: some View {
        NavigationStack {
            Form {
                Section("settings_appearance_section") {
                    Picker("settings_theme_picker", selection: themeSelection) {
                        ForEach(ThemePreference.allCases, id: \.self) { preference in
                            Text(preference.localizedName).tag(preference)
                        }
                    }
                    .pickerStyle(.segmented)
                    .accessibilityLabel("settings_theme_picker_accessibility")
                }
                Section("settings_storage_section") {
                    Label("settings_storage_description", systemImage: "internaldrive")
                        .foregroundStyle(EditorialColors.onSurfaceVariant)
                }
            }
            .scrollContentBackground(.hidden)
            .background(EditorialColors.background)
            .navigationTitle("settings_title")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button("action_done", action: onClose)
                }
            }
        }
        .presentationDetents([.medium])
    }

    private var themeSelection: Binding<ThemePreference> {
        Binding(
            get: { themePreference },
            set: { onSelectThemePreference($0) }
        )
    }
}

#Preview {
    SettingsSheet(themePreference: .system, onSelectThemePreference: { _ in }, onClose: {})
}
