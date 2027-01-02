import Shared
import SwiftUI

struct OnboardingScreen: View {
    let store: OnboardingStore

    @State private var customFolderText = ""

    var body: some View {
        VStack(spacing: 0) {
            skipBar
            TabView(selection: stepSelection) {
                welcomePage.tag(OnboardingStep.welcome)
                foldersPage.tag(OnboardingStep.folders)
                appearancePage.tag(OnboardingStep.appearance)
            }
            .tabViewStyle(.page(indexDisplayMode: .never))
            stepIndicator
            primaryButton
        }
        .background(EditorialColors.background.ignoresSafeArea())
        .errorBanner(message: errorMessage, onDismiss: store.dismissError)
        .onChange(of: store.uiState.customFolderInput) { _, updatedInput in
            if updatedInput.isEmpty { customFolderText = "" }
        }
    }

    private var errorMessage: String? {
        store.uiState.error.map(DomainErrorMapper.message(for:))
    }

    private var stepSelection: Binding<OnboardingStep> {
        Binding(
            get: { store.uiState.currentStep },
            set: { store.selectStep($0) }
        )
    }

    private var themeSelection: Binding<ThemePreference> {
        Binding(
            get: { store.uiState.themePreference },
            set: { store.selectThemePreference($0) }
        )
    }

    private var isLastStep: Bool {
        store.uiState.currentStep == .appearance
    }

    private var primaryButtonTitle: LocalizedStringKey {
        isLastStep ? "onboarding_start_studying" : "action_continue"
    }

    private var skipBar: some View {
        HStack {
            Spacer()
            Button("onboarding_skip", action: store.skip)
                .font(EditorialTypography.button)
                .foregroundStyle(EditorialColors.onSurfaceVariant)
                .disabled(store.uiState.isSubmitting)
        }
        .padding(.horizontal, EditorialDimensions.screenHorizontalPadding)
        .padding(.top, EditorialDimensions.spacingSmall)
    }

    private var welcomePage: some View {
        VStack(spacing: EditorialDimensions.spacingLarge) {
            Spacer()
            heroBadge
            Text("onboarding_welcome_title")
                .font(EditorialTypography.displayTitle)
                .foregroundStyle(EditorialColors.onBackground)
                .multilineTextAlignment(.center)
            Text("onboarding_welcome_message")
                .font(EditorialTypography.body)
                .foregroundStyle(EditorialColors.onSurfaceVariant)
                .multilineTextAlignment(.center)
            OfflineBadge()
            Spacer()
        }
        .padding(.horizontal, EditorialDimensions.screenHorizontalPadding)
        .padding(.bottom, EditorialDimensions.onboardingPageIndicatorBottomInset)
    }

    private var heroBadge: some View {
        ZStack {
            RoundedRectangle(cornerRadius: EditorialDimensions.onboardingHeroContainerCornerRadius)
                .fill(Color("SplashEmblemContainer"))
                .overlay {
                    RoundedRectangle(cornerRadius: EditorialDimensions.onboardingHeroContainerCornerRadius)
                        .strokeBorder(EditorialColors.outlineVariant, lineWidth: EditorialDimensions.cardBorderWidth)
                }
            FlippingFolioMark()
                .frame(
                    width: EditorialDimensions.onboardingHeroIconSize,
                    height: EditorialDimensions.onboardingHeroIconSize
                )
        }
        .frame(
            width: EditorialDimensions.onboardingHeroContainerSize,
            height: EditorialDimensions.onboardingHeroContainerSize
        )
        .accessibilityHidden(true)
    }

    private var stepIndicator: some View {
        HStack(spacing: EditorialDimensions.onboardingStepIndicatorSpacing) {
            ForEach(OnboardingStep.allCases, id: \.self) { step in
                Circle()
                    .fill(step == store.uiState.currentStep ? EditorialColors.primary : EditorialColors.outlineVariant)
                    .frame(
                        width: EditorialDimensions.onboardingStepIndicatorDotSize,
                        height: EditorialDimensions.onboardingStepIndicatorDotSize
                    )
            }
        }
        .padding(.bottom, EditorialDimensions.spacingRegular)
        .accessibilityHidden(true)
    }

    private var foldersPage: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: EditorialDimensions.spacingRegular) {
                Text("onboarding_folders_title")
                    .font(EditorialTypography.screenTitle)
                    .foregroundStyle(EditorialColors.onBackground)
                Text("onboarding_folders_message")
                    .font(EditorialTypography.body)
                    .foregroundStyle(EditorialColors.onSurfaceVariant)
                starterFolderGrid
                customFolderField
            }
            .padding(.horizontal, EditorialDimensions.screenHorizontalPadding)
            .padding(.bottom, EditorialDimensions.onboardingPageIndicatorBottomInset)
        }
    }

    private var starterFolderGrid: some View {
        LazyVGrid(
            columns: [GridItem(.adaptive(minimum: EditorialDimensions.chipMinimumWidth))],
            spacing: EditorialDimensions.spacingMedium
        ) {
            ForEach(store.uiState.starterFolders, id: \.name) { option in
                SelectableChip(
                    title: option.name,
                    isSelected: option.isSelected,
                    onToggle: { store.toggleStarterFolder(named: option.name) }
                )
            }
        }
    }

    private var customFolderField: some View {
        HStack(spacing: EditorialDimensions.spacingMedium) {
            TextField("onboarding_custom_folder_placeholder", text: $customFolderText)
                .textFieldStyle(.roundedBorder)
                .accessibilityLabel("onboarding_custom_folder_accessibility")
                .onChange(of: customFolderText) { _, updatedText in
                    store.updateCustomFolderInput(updatedText)
                }
                .onSubmit(store.addCustomFolder)
            Button(action: store.addCustomFolder) {
                Image(systemName: "plus.circle.fill")
                    .font(EditorialTypography.cardIcon)
                    .foregroundStyle(EditorialColors.primary)
            }
            .disabled(store.uiState.canAddCustomFolder == false)
            .accessibilityLabel("onboarding_add_custom_folder_accessibility")
        }
    }

    private var appearancePage: some View {
        VStack(alignment: .leading, spacing: EditorialDimensions.spacingRegular) {
            Text("onboarding_appearance_title")
                .font(EditorialTypography.screenTitle)
                .foregroundStyle(EditorialColors.onBackground)
            Text("onboarding_appearance_message")
                .font(EditorialTypography.body)
                .foregroundStyle(EditorialColors.onSurfaceVariant)
            Picker("settings_theme_picker", selection: themeSelection) {
                ForEach(ThemePreference.allCases, id: \.self) { preference in
                    Text(preference.localizedName).tag(preference)
                }
            }
            .pickerStyle(.segmented)
            .accessibilityLabel("settings_theme_picker_accessibility")
            AppearancePreviewCard(themePreference: store.uiState.themePreference)
            Spacer()
        }
        .padding(.horizontal, EditorialDimensions.screenHorizontalPadding)
        .padding(.top, EditorialDimensions.spacingRegular)
        .padding(.bottom, EditorialDimensions.onboardingPageIndicatorBottomInset)
    }

    private var primaryButton: some View {
        Button(action: advance) {
            Text(primaryButtonTitle)
                .font(EditorialTypography.button)
                .foregroundStyle(EditorialColors.onPrimary)
                .frame(maxWidth: .infinity)
                .padding(.vertical, EditorialDimensions.spacingSmall)
        }
        .buttonStyle(.borderedProminent)
        .tint(EditorialColors.primary)
        .disabled(store.uiState.isSubmitting)
        .padding(.horizontal, EditorialDimensions.screenHorizontalPadding)
        .padding(.bottom, EditorialDimensions.spacingRegular)
    }

    private func advance() {
        switch store.uiState.currentStep {
        case .welcome: store.selectStep(.folders)
        case .folders: store.selectStep(.appearance)
        case .appearance: store.completeOnboarding()
        }
    }
}
