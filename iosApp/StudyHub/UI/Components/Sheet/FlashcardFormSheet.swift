import SwiftUI

struct FlashcardFormSheet: View {
    let errorMessage: String?
    let onDismissError: () -> Void
    let onSave: (String, String) -> Void
    let onCancel: () -> Void

    @State private var prompt = ""
    @State private var answer = ""

    var body: some View {
        NavigationStack {
            Form {
                Section("flashcard_form_front_section") {
                    TextField("flashcard_form_front_placeholder", text: $prompt, axis: .vertical)
                        .accessibilityLabel("flashcard_form_front_accessibility")
                }
                Section("flashcard_form_back_section") {
                    TextField("flashcard_form_back_placeholder", text: $answer, axis: .vertical)
                        .accessibilityLabel("flashcard_form_back_accessibility")
                }
            }
            .scrollContentBackground(.hidden)
            .background(EditorialColors.background)
            .navigationTitle("flashcard_form_title")
            .navigationBarTitleDisplayMode(.inline)
            .errorBanner(message: errorMessage, onDismiss: onDismissError)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("action_cancel", action: onCancel)
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("action_save") { onSave(prompt, answer) }
                        .disabled(isIncomplete)
                }
            }
        }
        .presentationDetents([.medium, .large])
    }

    private var isIncomplete: Bool {
        prompt.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
            || answer.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
    }
}

#Preview {
    FlashcardFormSheet(errorMessage: nil, onDismissError: {}, onSave: { _, _ in }, onCancel: {})
}
