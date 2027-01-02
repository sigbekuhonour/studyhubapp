import SwiftUI

enum EditorialTypography {
    static let displayTitle = Font.system(.largeTitle, design: .serif, weight: .semibold)
    static let screenTitle = Font.system(.title2, design: .serif, weight: .semibold)
    static let sectionTitle = Font.system(.headline, design: .serif, weight: .semibold)
    static let editorialCardTitle = Font.system(.headline, design: .serif, weight: .semibold)
    static let cardTitle = Font.system(.headline, design: .default, weight: .semibold)
    static let body = Font.system(.body, design: .default)
    static let editorTitle = Font.system(.title, design: .serif, weight: .semibold)
    static let editorBody = Font.system(.body, design: .serif)
    static let caption = Font.system(.caption, design: .default)
    static let badge = Font.system(.caption, design: .default, weight: .semibold)
    static let sectionLabel = Font.system(.footnote, design: .default, weight: .semibold)
    static let button = Font.system(.body, design: .default, weight: .semibold)
    static let rowIcon = Font.system(.title3)
    static let cardIcon = Font.system(.title2)
}
