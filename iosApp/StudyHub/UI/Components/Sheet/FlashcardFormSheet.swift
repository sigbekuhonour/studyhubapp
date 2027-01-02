import SwiftUI

struct FlashcardFormSheet: View {
    let title: LocalizedStringKey
    let confirmTitle: LocalizedStringKey
    let errorMessage: String?
    let onDismissError: () -> Void
    let onSave: (String, String) -> Void
    let onCancel: () -> Void

    @State private var prompt: String
    @State private var answer: String

    init(
        title: LocalizedStringKey = "flashcard_form_title",
        confirmTitle: LocalizedStringKey = "action_save",
        initialPrompt: String = "",
        initialAnswer: String = "",
        errorMessage: String?,
        onDismissError: @escaping () -> Void,
        onSave: @escaping (String, String) -> Void,
        onCancel: @escaping () -> Void
    ) {
        self.title = title
        self.confirmTitle = confirmTitle
        self.errorMessage = errorMessage
        self.onDismissError = onDismissError
        self.onSave = onSave
        self.onCancel = onCancel
        _prompt = State(initialValue: initialPrompt)
        _answer = State(initialValue: initialAnswer)
    }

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
            .navigationTitle(title)
            .navigationBarTitleDisplayMode(.inline)
            .errorBanner(message: errorMessage, onDismiss: onDismissError)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("action_cancel", action: onCancel)
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(confirmTitle) { onSave(prompt, answer) }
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
