import SwiftUI

struct SplashScreen: View {
    @State private var isPulsing = false

    var body: some View {
        ZStack(alignment: .topLeading) {
            Color("SplashBackground")
                .ignoresSafeArea()

            Rectangle()
                .fill(Color("SplashMarginRule"))
                .frame(width: SplashDimensions.hairline)
                .ignoresSafeArea()
                .padding(.leading, SplashDimensions.marginRuleOffset)

            HStack {
                Spacer()
                UnevenRoundedRectangle(
                    bottomLeadingRadius: SplashDimensions.bookmarkCornerRadius,
                    bottomTrailingRadius: SplashDimensions.bookmarkCornerRadius
                )
                .fill(Color("SplashBookmarkAccent"))
                .frame(
                    width: SplashDimensions.bookmarkWidth,
                    height: SplashDimensions.bookmarkHeight
                )
                .padding(.trailing, SplashDimensions.bookmarkTrailingPadding)
            }

            VStack(alignment: .leading, spacing: 0) {
                Spacer()

                VStack(alignment: .leading, spacing: SplashDimensions.contentVerticalSpacing) {
                    ZStack {
                        RoundedRectangle(cornerRadius: SplashDimensions.emblemCornerRadius)
                            .fill(Color("SplashEmblemContainer"))
                        FlippingFolioMark()
                            .frame(
                                width: SplashDimensions.emblemMarkSize,
                                height: SplashDimensions.emblemMarkSize
                            )
                    }
                    .frame(
                        width: SplashDimensions.emblemContainerSize,
                        height: SplashDimensions.emblemContainerSize
                    )

                    VStack(alignment: .leading, spacing: SplashDimensions.titleSubtitleSpacing) {
                        Text("app_title")
                            .font(.system(size: SplashDimensions.wordmarkFontSize, weight: .semibold, design: .serif))
                            .foregroundStyle(Color("SplashWordmark"))
                        Text("splash_subtitle")
                            .font(.system(size: SplashDimensions.subtitleFontSize, weight: .regular, design: .default))
                            .foregroundStyle(Color("SplashSubtitle"))
                    }
                }

                Spacer()

                ZStack(alignment: .leading) {
                    Capsule()
                        .fill(Color("SplashLoadingTrack"))
                    Capsule()
                        .fill(Color("SplashLoadingIndicator"))
                        .frame(width: SplashDimensions.loadingWidth * 0.55)
                        .opacity(isPulsing ? 1.0 : 0.35)
                }
                .frame(width: SplashDimensions.loadingWidth, height: SplashDimensions.loadingHeight)
                .accessibilityLabel(String(localized: "splash_loading_accessibility"))
                .padding(.bottom, SplashDimensions.loadingBottomPadding)
            }
            .padding(.leading, SplashDimensions.marginRuleOffset + SplashDimensions.contentHorizontalPadding)
            .padding(.trailing, SplashDimensions.contentHorizontalPadding)
        }
        .onAppear {
            withAnimation(.easeInOut(duration: 0.9).repeatForever(autoreverses: true)) {
                isPulsing = true
            }
        }
    }
}

#Preview("Light") {
    SplashScreen()
        .preferredColorScheme(.light)
}

#Preview("Dark") {
    SplashScreen()
        .preferredColorScheme(.dark)
}
