import Foundation
import Shared

enum DomainErrorMapper {
    static func message(for error: any DomainError) -> String {
        switch onEnum(of: error) {
        case .validationError(let validationError):
            return validationMessage(for: validationError)
        case .ruleViolation(let ruleViolation):
            return ruleViolationMessage(for: ruleViolation)
        case .storageError:
            return String(localized: "error_storage")
        }
    }

    private static func validationMessage(for error: any DomainErrorValidationError) -> String {
        switch onEnum(of: error) {
        case .blankFolderName: String(localized: "error_blank_folder_name")
        case .folderNameTooLong: String(localized: "error_folder_name_too_long")
        case .duplicateFolderName: String(localized: "error_duplicate_folder_name")
        case .blankCardPrompt: String(localized: "error_blank_card_prompt")
        case .blankCardAnswer: String(localized: "error_blank_card_answer")
        }
    }

    private static func ruleViolationMessage(for error: any DomainErrorRuleViolation) -> String {
        switch onEnum(of: error) {
        case .systemFolderProtected: String(localized: "error_system_folder_protected")
        case .noteNotFound: String(localized: "error_note_not_found")
        case .folderNotFound: String(localized: "error_folder_not_found")
        case .flashcardNotFound: String(localized: "error_flashcard_not_found")
        }
    }
}
