
import Testing
import Common
import Foundation

@Suite struct DateParserTests {
    // MARK: – Simple parameterized test (just String → non-nil)
    @Test(arguments: [
        "2025-03-12",
        "2025-03-12T00:05:00.000Z",
        "2025-03-12T00:05:00Z",
        "Mar 12, 2025 at 12:00 AM"
    ])
    func parsesValidDateFormats(_ input: String) {
        let date = DateParser.parse(input)
        #expect(date != nil) // simply assert it wasn’t nil
    }

    // MARK: – More complex: String → (year, month, day)
    @Test(arguments: [
        ("2025-05-16", 2025, 5, 16),
        ("2021-12-01T15:30:45.000Z", 2021, 12, 1),
    ])
    func parsesToCorrectComponents(
        _ input: String,
        _ year: Int, _ month: Int, _ day: Int
    ) {
        let date = DateParser.parse(input)
        #expect(date != nil)

        let comps = Calendar(identifier: .iso8601)
            .dateComponents(in: TimeZone(secondsFromGMT: 0)!, from: date!)
        #expect(comps.year == year)
        #expect(comps.month == month)
        #expect(comps.day == day)
    }
}

