import Foundation

enum TimestampFormatter {
    private static let millisecondsPerSecond: Int64 = 1000

    static func relativeDescription(epochMilliseconds: Int64, relativeTo referenceDate: Date = Date()) -> String {
        let timestamp = Date(timeIntervalSince1970: TimeInterval(epochMilliseconds / millisecondsPerSecond))
        let formatter = RelativeDateTimeFormatter()
        formatter.unitsStyle = .abbreviated
        formatter.dateTimeStyle = .named
        return formatter.localizedString(for: timestamp, relativeTo: referenceDate)
    }
}
