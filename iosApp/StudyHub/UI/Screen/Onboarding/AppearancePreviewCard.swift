import Shared
import SwiftUI

struct AppearancePreviewCard: View {
    let themePreference: ThemePreference

    private struct PreviewPalette {
        let paper: Color
        let card: Color
        let ink: Color
    }

    private static let lightPalette = PreviewPalette(
        paper: EditorialColors.previewLightPaper,
        card: EditorialColors.previewLightCard,
        ink: EditorialColors.previewLightInk
    )

    private static let darkPalette = PreviewPalette(
        paper: EditorialColors.previewDarkPaper,
        card: EditorialColors.previewDarkCard,
        ink: EditorialColors.previewDarkInk
    )

    var body: some View {
        HStack(spacing: 0) {
            ForEach(Array(palettes.enumerated()), id: \.offset) { _, palette in
                miniWorkspace(palette: palette)
            }
        }
        .frame(height: EditorialDimensions.onboardingPreviewHeight)
        .clipShape(RoundedRectangle(cornerRadius: EditorialDimensions.cardCornerRadius))
        .overlay {
            RoundedRectangle(cornerRadius: EditorialDimensions.cardCornerRadius)
                .strokeBorder(EditorialColors.outlineVariant, lineWidth: EditorialDimensions.cardBorderWidth)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("appearance_preview_accessibility")
        .accessibilityValue(themePreference.localizedName)
    }

    private var palettes: [PreviewPalette] {
        switch themePreference {
        case .system: [Self.lightPalette, Self.darkPalette]
        case .light: [Self.lightPalette]
        case .dark: [Self.darkPalette]
        }
    }

    private func miniWorkspace(palette: PreviewPalette) -> some View {
        ZStack {
            palette.paper
            RoundedRectangle(cornerRadius: EditorialDimensions.onboardingPreviewCardCornerRadius)
                .fill(palette.card)
                .padding(EditorialDimensions.spacingRegular)
                .overlay(alignment: .leading) {
                    VStack(alignment: .leading, spacing: EditorialDimensions.spacingSmall) {
                        previewLine(color: palette.ink, width: EditorialDimensions.onboardingPreviewLineWidth)
                        previewLine(color: palette.ink, width: EditorialDimensions.onboardingPreviewShortLineWidth)
                    }
                    .padding(EditorialDimensions.spacingLarge)
                }
        }
    }

    private func previewLine(color: Color, width: CGFloat) -> some View {
        Capsule()
            .fill(color)
            .frame(width: width, height: EditorialDimensions.onboardingPreviewLineHeight)
    }
}

#Preview {
    AppearancePreviewCard(themePreference: .system)
        .padding()
}
