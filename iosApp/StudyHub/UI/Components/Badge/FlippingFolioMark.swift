import SwiftUI

struct FlippingFolioMark: View {
    var body: some View {
        Canvas { context, size in
            let scaleX = size.width / 108.0
            let scaleY = size.height / 108.0
            func pt(_ x: CGFloat, _ y: CGFloat) -> CGPoint {
                CGPoint(x: x * scaleX, y: y * scaleY)
            }

            var leftPage = Path()
            leftPage.move(to: pt(24, 47))
            leftPage.addCurve(to: pt(48, 53), control1: pt(32, 47), control2: pt(41, 49))
            leftPage.addLine(to: pt(54, 82))
            leftPage.addCurve(to: pt(24, 75), control1: pt(44, 77), control2: pt(34, 75))
            leftPage.closeSubpath()
            context.fill(leftPage, with: .color(Color("SplashEmblemPaper")))

            var rightPage = Path()
            rightPage.move(to: pt(84, 47))
            rightPage.addCurve(to: pt(60, 53), control1: pt(76, 47), control2: pt(67, 49))
            rightPage.addLine(to: pt(54, 82))
            rightPage.addCurve(to: pt(84, 75), control1: pt(64, 77), control2: pt(74, 75))
            rightPage.closeSubpath()
            context.fill(rightPage, with: .color(Color("SplashEmblemPaper")))

            var foldShadow = Path()
            foldShadow.move(to: pt(39, 49))
            foldShadow.addCurve(to: pt(54, 67), control1: pt(39, 58), control2: pt(49, 61))
            foldShadow.addCurve(to: pt(54, 82), control1: pt(58, 72), control2: pt(56, 78))
            foldShadow.addCurve(to: pt(46, 66), control1: pt(54, 75), control2: pt(50, 70))
            foldShadow.addCurve(to: pt(39, 49), control1: pt(41, 61), control2: pt(38, 56))
            foldShadow.closeSubpath()
            context.fill(foldShadow, with: .color(Color("SplashEmblemFold")))

            var rightShadow = Path()
            rightShadow.move(to: pt(60, 53))
            rightShadow.addLine(to: pt(64, 46))
            rightShadow.addLine(to: pt(68, 48))
            rightShadow.addLine(to: pt(59, 64))
            rightShadow.closeSubpath()
            context.fill(rightShadow, with: .color(Color("SplashEmblemFold")))

            var risingCard = Path()
            risingCard.move(to: pt(45.5, 26.5))
            risingCard.addLine(to: pt(67.5, 31.2))
            risingCard.addLine(to: pt(61.2, 60.6))
            risingCard.addCurve(to: pt(48.0, 61.2), control1: pt(59.8, 66.8), control2: pt(53.5, 64.2))
            risingCard.addCurve(to: pt(40.5, 48.8), control1: pt(42.8, 58.4), control2: pt(39.2, 54.8))
            risingCard.closeSubpath()
            context.fill(risingCard, with: .color(Color("SplashEmblemPaper")))

            var ribbon = Path()
            ribbon.move(to: pt(61.6, 29.9))
            ribbon.addLine(to: pt(65.8, 30.8))
            ribbon.addLine(to: pt(64.1, 38.8))
            ribbon.addLine(to: pt(62.0, 37.0))
            ribbon.addLine(to: pt(59.9, 37.9))
            ribbon.closeSubpath()
            context.fill(ribbon, with: .color(Color("SplashEmblemRibbon")))
        }
        .accessibilityLabel(String(localized: "splash_logo_accessibility"))
    }
}
