import Foundation

public struct DateParser {
    // 1) ISO8601 with fractional seconds
    private static var isoWithFrac: ISO8601DateFormatter {
        let f = ISO8601DateFormatter()
        f.formatOptions = [
            .withFullDate,
            .withFullTime,
            .withDashSeparatorInDate,
            .withColonSeparatorInTime,
            .withTimeZone,
            .withFractionalSeconds
        ]
        return f
    }

    // 2) ISO8601 without fractional seconds
    private static var isoNoFrac: ISO8601DateFormatter {
        let f = ISO8601DateFormatter()
        f.formatOptions = [
            .withFullDate,
            .withFullTime,
            .withDashSeparatorInDate,
            .withColonSeparatorInTime,
            .withTimeZone
        ]
        return f
    }

    // 3) “Loose” detector for any date-like substring
    private static let detector: NSDataDetector = {
        try! NSDataDetector(types: NSTextCheckingResult.CheckingType.date.rawValue)
    }()

    /// Attempts parsing in order: strict ISO → relaxed ISO → natural-language detector
    public static func parse(_ string: String) -> Date? {
        // fast path: exact ISO w/ frac
        if let d = isoWithFrac.date(from: string) {
            return d
        }
        // next: ISO w/o frac
        if let d = isoNoFrac.date(from: string) {
            return d
        }
        // last: any date-like substring (e.g. "Mar 12 2025", "2025-03-12T00:05Z", etc)
        let ns = string as NSString
        let range = NSRange(location: 0, length: ns.length)
        if let match = detector.firstMatch(in: string, options: [], range: range),
           let d = match.date {
            return d
        }
        return nil
    }
}

public extension String {
    /// Convenience on String
    var parsedDate: Date? { DateParser.parse(self) }
}

