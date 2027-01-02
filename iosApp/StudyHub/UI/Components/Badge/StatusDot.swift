import SwiftUI

struct StatusDot: View {
    let color: Color

    var body: some View {
        Circle()
            .fill(color)
            .frame(width: EditorialDimensions.statusDotSize, height: EditorialDimensions.statusDotSize)
            .accessibilityHidden(true)
    }
}
