//
//  MarriottDatePreview.swift
//  Common
//
//

#if DEBUG
import SwiftUI

struct MarriottDatePreviewGallery: View {
    private let sections = MarriottDatePreviewCatalog.sections

    var body: some View {
        List {
            ForEach(sections) { group in
                SwiftUI.Section {
                    ForEach(group.rows) { row in
                        VStack(alignment: .leading, spacing: 4) {
                            Text(row.call)
                                .font(.caption.monospaced())
                                .foregroundStyle(.secondary)
                                .textSelection(.enabled)
                            Text(row.result)
                                .font(.body.monospaced())
                                .textSelection(.enabled)
                        }
                        .padding(.vertical, 2)
                    }
                } header: {
                    Text(group.title)
                }
            }
        }
        .navigationTitle("MarriottDate")
        .navigationBarTitleDisplayMode(.inline)
    }
}

private enum MarriottDatePreviewCatalog {

    struct SectionModel: Identifiable {
        let id = UUID()
        let title: String
        let rows: [RowModel]
    }

    struct RowModel: Identifiable {
        let id = UUID()
        let call: String
        let result: String

        init(call: String, result: String) {
            self.call = call
            self.result = result
        }
    }

    private static func text(_ value: Int?) -> String {
        guard let value else { return "nil" }
        return String(value)
    }

    static var sections: [SectionModel] {
        let stay = try! MarriottDate(wire: "2025-03-15", as: .yyyyMMdd)
        let instant = try! MarriottDate(wire: "2025-03-15T10:00:00+08:00", as: .isoInstant)
        let wall = try! MarriottDate(wire: "2025-03-15 14:30:00", as: .naiveDateTime(timeZone: .gmt8))
        let other = try! MarriottDate(wire: "2025-03-20", as: .yyyyMMdd)

        return [
            parse(stay: stay, instant: instant, wall: wall),
            initializers(),
            properties(stay: stay, instant: instant, wall: wall),
            conversion(stay: stay, instant: instant, other: other),
            formatted(stay: stay),
        ]
    }

    private static func describe(_ value: MarriottDate) -> String {
        switch value {
        case .calendarDay(let year, let month, let day):
            return ".calendarDay \(year)-\(month)-\(day)"
        case .instant(let date):
            return ".instant \(date)"
        case .zonedLocalDateTime(let year, let month, let day, let hour, let minute, let second, _):
            return ".zonedLocalDateTime \(year)-\(month)-\(day) \(hour):\(minute):\(second)"
        }
    }

    private static func ymd(_ components: (year: Int, month: Int, day: Int)?) -> String {
        guard let components else { return "nil" }
        return "\(components.year)-\(components.month)-\(components.day)"
    }

    private static func format(_ value: MarriottDate, _ profile: MarriottDateFormatProfile) -> String {
        (try? value.formatted(profile)) ?? "error"
    }

    private static func parse(stay: MarriottDate, instant: MarriottDate, wall: MarriottDate) -> SectionModel {
        SectionModel(title: "init(wire:as:)", rows: [
            .init(call: #"MarriottDate(wire: "2025-03-15", as: .yyyyMMdd)"#, result: describe(stay)),
            .init(call: #"MarriottDate(wire: "2025-03-15T10:00:00+08:00", as: .isoInstant)"#, result: describe(instant)),
            .init(call: #"MarriottDate(wire: "03152025", as: .compactMMDDYYYY)"#, result: describe(try! MarriottDate(wire: "03152025", as: .compactMMDDYYYY))),
            .init(call: #"MarriottDate(wire: "2025-03-15 14:30:00", as: .naiveDateTime(timeZone: .gmt8))"#, result: describe(wall)),
            .init(call: #"MarriottDate(wire: "2025/03/15", as: .auto())"#, result: describe(try! MarriottDate(wire: "2025.03.15", as: .auto()))),
        ])
    }

    private static func initializers() -> SectionModel {
        let fromComponents = try! MarriottDate(year: 2025, month: 3, day: 15)
        let fromInstant = MarriottDate(instant: instantDate)
        let fromZoned = try! MarriottDate(
            zoned: 2025,
            month: 3,
            day: 15,
            hour: 14,
            minute: 30,
            second: 0,
            timeZone: .gmt8
        )
        return SectionModel(title: "init", rows: [
            .init(call: "MarriottDate(year: 2025, month: 3, day: 15)", result: describe(fromComponents)),
            .init(call: "MarriottDate(instant: date)", result: describe(fromInstant)),
            .init(call: "MarriottDate(zoned:year:month:day:hour:...)", result: describe(fromZoned)),
        ])
    }

    private static var instantDate: Date {
        DateFormatter.date(
            string: "2025-03-15 10:00:00",
            format: .mediumDateMediumTime,
            timeZone: .gmt8
        )!
    }

    private static func properties(stay: MarriottDate, instant: MarriottDate, wall: MarriottDate) -> SectionModel {
        var rows: [RowModel] = []
        rows.append(RowModel(call: "stay.kind", result: "\(stay.kind)"))
        rows.append(RowModel(call: "stay.calendarDayComponents()", result: ymd(stay.calendarDayComponents())))
        rows.append(RowModel(call: "stay.year", result: text(stay.year)))
        rows.append(RowModel(call: "stay.month", result: text(stay.month)))
        rows.append(RowModel(call: "stay.day", result: text(stay.day)))
        rows.append(RowModel(call: "instant.kind", result: "\(instant.kind)"))
        rows.append(RowModel(
            call: "instant.year / month / day",
            result: "nil — .instant 用 calendarDayComponents()"
        ))
        let instantDay = instant.calendarDayComponents()
        rows.append(RowModel(
            call: "instant.calendarDayComponents()",
            result: ymd(instantDay)
        ))
        rows.append(RowModel(
            call: "instant.calendarDayComponents()?.year",
            result: text(instantDay?.year)
        ))
        rows.append(RowModel(call: "wall.hour", result: text(wall.hour)))
        rows.append(RowModel(call: "wall.minute", result: text(wall.minute)))
        rows.append(RowModel(call: "wall.second", result: text(wall.second)))
        let timeZoneText = wall.timeZone.map { "\($0)" } ?? "nil"
        rows.append(RowModel(call: "wall.timeZone", result: timeZoneText))
        return SectionModel(title: "properties", rows: rows)
    }

    private static func conversion(stay: MarriottDate, instant: MarriottDate, other: MarriottDate) -> SectionModel {
        let components = stay.dateComponents()
        return SectionModel(title: "conversion & math", rows: [
            .init(call: "stay.dateComponents()", result: "\(components.year!)-\(components.month!)-\(components.day!)"),
            .init(call: "stay.calendarDayComponents()", result: ymd(stay.calendarDayComponents())),
            .init(call: "instant.calendarDayComponents()", result: ymd(instant.calendarDayComponents())),
            .init(call: "stay.asInstant()", result: stay.asInstant()?.description ?? "nil"),
            .init(call: "instant.asInstant()", result: instant.asInstant()?.description ?? "nil"),
            .init(call: "stay.adding(days: 1)", result: stay.adding(days: 1).map(describe) ?? "nil"),
            .init(call: "other.days(since: stay)", result: other.days(since: stay).map(String.init) ?? "nil"),
        ])
    }

    private static func formatted(stay: MarriottDate) -> SectionModel {
        let profiles: [(String, MarriottDateFormatProfile)] = [
            ("stay.formatted(.chineseMonthDay)", .chineseMonthDay),
            ("stay.formatted(.chineseMonthDayWeekday)", .chineseMonthDayWeekday),
            ("stay.formatted(.chineseYearMonthDay)", .chineseYearMonthDay),
            ("stay.formatted(.monthDayNumeric)", .monthDayNumeric),
            ("stay.formatted(.yearMonth)", .yearMonth),
            ("stay.formatted(.yearMonthDayAbbreviated)", .yearMonthDayAbbreviated),
            ("stay.formatted(.monthWideYear)", .monthWideYear),
            ("stay.formatted(.longDate)", .longDate),
            ("stay.formatted(.shortDate)", .shortDate),
            ("stay.formatted(.custom(.medium(.hyphen)))", .custom(.medium(.hyphen))),
            ("stay.formatted(.custom(.medium(.slash)))", .custom(.medium(.slash))),
            (#"stay.formatted(.custom(DateFormat.custom("yyyy.M.d")))"#, .custom(DateFormat.custom("yyyy.M.d"))),
        ]
        return SectionModel(
            title: "formatted(_:)",
            rows: profiles.map { .init(call: $0.0, result: format(stay, $0.1)) }
        )
    }
}

#Preview("MarriottDate") {
    NavigationStack {
        MarriottDatePreviewGallery()
    }
}

#endif
