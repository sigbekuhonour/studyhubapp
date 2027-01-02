import SwiftUI

enum FolderAccentStyle: String, CaseIterable, Identifiable {
    case sage
    case ocean
    case terracotta
    case amber
    case plum
    case slate

    var id: String { rawValue }

    var accent: Color {
        switch self {
        case .sage: Color("AccentSage")
        case .ocean: Color("AccentOcean")
        case .terracotta: Color("AccentTerracotta")
        case .amber: Color("AccentAmber")
        case .plum: Color("AccentPlum")
        case .slate: Color("AccentSlate")
        }
    }

    var container: Color {
        switch self {
        case .sage: Color("AccentSageContainer")
        case .ocean: Color("AccentOceanContainer")
        case .terracotta: Color("AccentTerracottaContainer")
        case .amber: Color("AccentAmberContainer")
        case .plum: Color("AccentPlumContainer")
        case .slate: Color("AccentSlateContainer")
        }
    }

    var onContainer: Color {
        switch self {
        case .sage: Color("AccentOnSageContainer")
        case .ocean: Color("AccentOnOceanContainer")
        case .terracotta: Color("AccentOnTerracottaContainer")
        case .amber: Color("AccentOnAmberContainer")
        case .plum: Color("AccentOnPlumContainer")
        case .slate: Color("AccentOnSlateContainer")
        }
    }

    var localizedName: LocalizedStringKey {
        switch self {
        case .sage: "accent_sage"
        case .ocean: "accent_ocean"
        case .terracotta: "accent_terracotta"
        case .amber: "accent_amber"
        case .plum: "accent_plum"
        case .slate: "accent_slate"
        }
    }

    static func resolve(accentKey: String?, fallbackSeed: String) -> FolderAccentStyle {
        let normalizedKey = accentKey?.trimmingCharacters(in: .whitespaces).lowercased()
        if let matchedStyle = allCases.first(where: { $0.rawValue == normalizedKey }) {
            return matchedStyle
        }
        return fallbackStyle(for: fallbackSeed)
    }

    private static func fallbackStyle(for seed: String) -> FolderAccentStyle {
        guard seed.isEmpty == false else { return .sage }
        let seedTotal = seed.unicodeScalars.reduce(0) { total, scalar in total &+ Int(scalar.value) }
        return allCases[seedTotal % allCases.count]
    }
}
