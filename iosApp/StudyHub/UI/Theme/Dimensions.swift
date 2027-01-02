import CoreFoundation

enum EditorialDimensions {
    static let spacingTiny: CGFloat = 4
    static let spacingSmall: CGFloat = 8
    static let spacingMedium: CGFloat = 12
    static let spacingRegular: CGFloat = 16
    static let spacingLarge: CGFloat = 24

    static let screenHorizontalPadding: CGFloat = 20
    static let cardPadding: CGFloat = 16
    static let cardCornerRadius: CGFloat = 20
    static let cardBorderWidth: CGFloat = 1
    static let compactCornerRadius: CGFloat = 12

    static let badgeHorizontalPadding: CGFloat = 10
    static let badgeVerticalPadding: CGFloat = 5
    static let statusDotSize: CGFloat = 8

    static let accentSwatchSize: CGFloat = 40
    static let accentSwatchSelectedRingWidth: CGFloat = 3
    static let folderIconSize: CGFloat = 44
    static let folderAccentStripeWidth: CGFloat = 3
    static let folderAccentStripeHeight: CGFloat = 36
    static let quickAccessCardMinimumHeight: CGFloat = 96
    static let listSearchBottomInset: CGFloat = 88

    static let emptyStateIconSize: CGFloat = 44
    static let emptyStateMaximumWidth: CGFloat = 360

    static let noteTitleLineLimit = 1
    static let notePreviewLineLimit = 2

    static let editorBodyMinimumLineCount = 12
    static let editorBottomBarPadding: CGFloat = 12

    static let chipMinimumWidth: CGFloat = 120
    static let onboardingPreviewHeight: CGFloat = 132
    static let onboardingPreviewCardCornerRadius: CGFloat = 14
    static let onboardingPreviewLineHeight: CGFloat = 8
    static let onboardingPreviewLineWidth: CGFloat = 80
    static let onboardingPreviewShortLineWidth: CGFloat = 48
    static let onboardingHeroIconSize: CGFloat = 96
    static let onboardingHeroContainerSize: CGFloat = 128
    static let onboardingHeroContainerCornerRadius: CGFloat = 32
    static let onboardingStepIndicatorDotSize: CGFloat = 8
    static let onboardingStepIndicatorSpacing: CGFloat = 8
    static let onboardingPageIndicatorBottomInset: CGFloat = 56

    static let minimumTouchTarget: CGFloat = 44
    static let flashcardStudyMinimumHeight: CGFloat = 280
    static let flashcardActiveBorderWidth: CGFloat = 2
    static let flashcardFlipHalfAngle: Double = 90
    static let flashcardFlipFullAngle: Double = 180
    static let flashcardFlipPerspective: CGFloat = 0.5
    static let flashcardFlipDuration: Double = 0.42
    static let flashcardCrossfadeDuration: Double = 0.2
}
