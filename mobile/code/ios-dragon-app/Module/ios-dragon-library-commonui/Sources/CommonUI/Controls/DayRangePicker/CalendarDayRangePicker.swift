//
//  CalendarDayRangePicker.swift
//  CommonUI
//
//  Created by Paul Kim on 3/17/25.
//

import SwiftUI
import Common

public struct CalendarDayRangePicker: View {
    
    public enum DayClassification {
        case `default`
        case holiday(text: LocalizedStringResource)
        case adjustmentDay(text: LocalizedStringResource)
    }
    
    public enum RateStatus {
        case `default`(rate: Price)
        case lowest(rate: Price)
        case unavailable
        case loading
    }
    
    public typealias Day = Calendar.Day
    public typealias Selection = Calendar.DayRangeSelection
    public typealias Month = Calendar.Month
    
    @Binding private var selection: Selection
    private var range: ClosedRange<Day>
    
    private var lastUpdated: Date?
    
    let dayClassification: (Calendar.Day) -> DayClassification
    let rate: (Calendar.Day) -> RateStatus
    private let isDaySelectable: (Calendar.Day) -> Bool
    private let onUnavailableDayTap: ((Calendar.Day) -> Void)?
    
    @Environment(\.calendar) var calendar
    @Environment(\.locale) var locale
    
    public init(
        selection: Binding<Selection>,
        in range: ClosedRange<Day>,
        dayClassification: @escaping (Calendar.Day) -> DayClassification,
        rate: @escaping (Calendar.Day) -> RateStatus,
        lastUpdated: Date? = nil,
        isDaySelectable: @escaping (Calendar.Day) -> Bool = { _ in true },
        onUnavailableDayTap: ((Calendar.Day) -> Void)? = nil
    ) {
        self._selection = selection
        self.range = range
        self.dayClassification = dayClassification
        self.rate = rate
        self.lastUpdated = lastUpdated
        self.isDaySelectable = isDaySelectable
        self.onUnavailableDayTap = onUnavailableDayTap
    }
    
    var months: [Calendar.Month] {
        (try? calendar.months(intersecting: range.lowerBound.startDate..<range.upperBound.endDate)) ?? []
    }
    
    public var body: some View {
        LazyVStack(spacing: .space.large) {
            ForEach(months) { month in
                MonthView(month: month) { day in
                    dayView(for: day)
                }
            }
        }
        .scrollTargetLayout()
        .foregroundStyle(.theme.text.default)
    }
    
    private func dayView(for day: Day) -> some View {
        let isSelectable = range.contains(day) && isDaySelectable(day)
        return CalendarDayView(
            day: day,
            rangeSelection: $selection,
            dayClassification: dayClassification(day),
            rateProvider: rate,
            lastUpdated: lastUpdated,
            onTap: {
                handleDayTap(day)
            }
        )
        .disabled(!isSelectable)
        .overlay {
            if !isSelectable, let onUnavailableDayTap {
                Color.clear
                    .contentShape(Rectangle())
                    .onTapGesture { onUnavailableDayTap(day) }
                    .accessibilityHidden(true)
            }
        }
    }
    
    private func textColor(for day: Calendar.Day, isInRange: Bool, isStartDate: Bool, isEndDate: Bool) -> Color {
        if isStartDate || isEndDate {
            return .white
        }
        
        switch day.position {
        case .past:
            return .gray
        case .current, .future:
            return isInRange ? .blue : .primary
        }
    }
    
    private func handleDayTap(_ day: Day) {
        selection = selection.selecting(day, isSelectable: range.contains(day) && isDaySelectable(day))
    }
    
}


// MARK: - Day View

extension CalendarDayRangePicker {
    
    fileprivate struct CalendarDayView: View {
        
        let day: Calendar.Day
        let dayClassification: DayClassification
        let rateProvider: (Calendar.Day) -> RateStatus
        let lastUpdated: Date?
        
        @Binding var rangeSelection: Calendar.DayRangeSelection
        let onTap: (() -> Void)?
        
        @Environment(\.isEnabled) private var isEnabled
        
        var daySelection: Calendar.DayRangeSelection.DaySelection {
            isEnabled ? rangeSelection.selection(for: day) : .unselected
        }
        
        @Environment(\.locale) private var locale
      
        init(
            day: Calendar.Day,
            rangeSelection: Binding<Calendar.DayRangeSelection>,
            dayClassification: DayClassification,
            rateProvider: @escaping (Calendar.Day) -> RateStatus,
            lastUpdated: Date? = nil,
            onTap: (() -> Void)? = nil
        ) {
            self.day = day
            self._rangeSelection = rangeSelection
            self.dayClassification = dayClassification
            self.rateProvider = rateProvider
            self.lastUpdated = lastUpdated
            self.onTap = onTap
        }
        
        @ViewBuilder var boundaryIndicatorView: some View {
            switch daySelection {
            case .boundary:
                Circle()
                    .fill(.theme.background.action)
            default:
                EmptyView()
            }
        }
        
        @ViewBuilder var rangeHighlightView: some View {
            switch daySelection {
            case .boundary(let boundary, let state) where boundary == .start && state == .complete:
                HStack {
                    Color.clear
                    Rectangle()
                        .fill(.theme.background.actionTertiary)
                        .padding(.vertical, 2)
                }
            case .boundary(let boundary, let state) where boundary == .end && state == .complete:
                HStack {
                    Rectangle()
                        .fill(.theme.background.actionTertiary)
                        .padding(.vertical, 2)
                    Color.clear
                }
            case .inRange:
                Rectangle()
                    .fill(.theme.background.actionTertiary)
                    .padding(.vertical, 2)
            default:
                EmptyView()
            }
        }
        
        var headerText: LocalizedStringResource? {
            switch dayClassification {
            case .default:
                return nil
            case .holiday(let text),
                 .adjustmentDay(let text):
                return text
            }
        }
        
        var textColor: ThemeStyle {
            guard isEnabled else {
                return .text.navDisabled
            }
            
            switch (dayClassification, daySelection) {
            case (_, .boundary):
                return .text.defaultReverse
            case (.holiday, _):
                return .text.attention
            default:
                return .text.default
            }
        }
        
        var price: Price? {
            switch rateProvider(day) {
            case .default(let rate), .lowest(let rate):
                return rate
            default:
                return nil
            }
        }
        
        var rateText: String? {
            price.map {
                switch $0.valueType {
                case let .currency(code):
                    if shouldShowSymbol(currencyCode: code) {
                        $0.amount.formatted(
                            .currency(code: code)
                            .presentation(.narrow)
                            .notation(.compactName)
                            .locale(.en_US)
                            .precision(.fractionLength(0...1))
                            .rounded(rule: .down))
                    } else {
                        $0.amount.formatted(
                            .number
                            .notation(.compactName)
                            .locale(.en_US)
                            .precision(.fractionLength(0...1))
                            .rounded(rule: .down))
                    }
                case .points:
                    $0.amount.formatted(
                        .number
                        .notation(.compactName)
                        .locale(.en_US)
                        .precision(.fractionLength(0...1))
                        .rounded(rule: .down)
                    )
                }
            }
        }
        
        func shouldShowSymbol(currencyCode: String) -> Bool {
            let codes: [Currency] = [.aud, .cad, .hkd, .mxn, .nzd, .sgd,
                                     .usd, .cny, .jpy, .eur, .gbp, .ils,
                                     .inr, .krw, .php, .rub, .thb, .vnd, .twd]
            return codes.map(\.rawValue).contains(currencyCode)
        }
        
        var rateColor: ThemeStyle {
            guard isEnabled else {
                return .text.alternate
            }
            switch (rateProvider(day), daySelection) {
            case (_, .boundary):
                return .text.defaultReverse
            case (.lowest, _):
                return .text.success
            default:
                return .text.alternate
            }
        }
        
        var body: some View {
            Button {
                onTap?()
            } label: {
                VStack(spacing: -8) {
                    Color.clear
                        .overlay {
                            if let headerText {
                                Text(headerText)
                                    .textStyle(.bodyExtraSmall)
                                    .minimumScaleFactor(0.5)
                            }
                        }
                    
                    Text("\(day.dayComponent)")
                        .textStyle(.subtitleSmall)
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                    
                    Color.clear
                        .overlay {
                            if let rateText {
                                Text(rateText)
                                    .textStyle(.bodyExtraSmall)
                                    .foregroundStyle(rateColor)
                            } else if case .loading = rateProvider(day), day.position != .past {
                                SkeletonText(size: .small, length: .full)
                                    .clipShape(Capsule())
                                    .padding(.horizontal, .space.small)
                            }
                        }
                }
                .foregroundStyle(textColor)
            }
            .background {
                ZStack {
                    rangeHighlightView
                    boundaryIndicatorView
                }
            }
            .buttonStyle(CalendarDayButtonStyle())
            .accessibilityLabel(Text(day.formattedDate(locale: locale)), isEnabled: !isEnabled)
            .accessibilityValue(isEnabled ? "" : String(localized: "calendarDateUnavailable", bundle: .module))
        }
        
        struct CalendarDayButtonStyle: ButtonStyle {
            @Environment(\.isEnabled) private var isEnabled
            
            var foregroundColor: ThemeStyle {
                if isEnabled {
                    return .text.default
                } else {
                    return .text.alternate
                }
            }
            
            func makeBody(configuration: Configuration) -> some View {
                configuration.label
                    .contentShape(Rectangle())
                    .animation(nil, value: configuration.isPressed)
                    .foregroundStyle(foregroundColor)
                    .textStyle(.subtitleSmall)
            }
        }
    }
    
}


extension Calendar {
    
    public enum DayRangeSelection: Equatable {
        case none
        case partial(Boundary, Calendar.Day)
        case complete(ClosedRange<Calendar.Day>)

        func selecting(_ day: Calendar.Day, isSelectable: Bool) -> Self {
            guard isSelectable else { return self }
            switch self {
            case .partial(.start, let selectedDay) where day > selectedDay:
                return .complete(selectedDay...day)
            default:
                return .partial(.start, day)
            }
        }
        
        public enum Boundary: Equatable {
            case start
            case end
        }
        
        enum DaySelection: Equatable {
            case unselected
            case boundary(Boundary, SelectionState)
            case inRange
            
            enum SelectionState: Equatable {
                /// Waiting for both boundaries to be selected
                case pending
                /// Fully selected range
                case complete
            }
        }
        
        func selection(for day: Calendar.Day) -> DaySelection {
            switch self {
            case .none:
                return .unselected
            case .partial(let boundary, let selectedDay) where day == selectedDay:
                return .boundary(boundary, .pending)
            case .complete(let range):
                switch range.position(of: day) {
                case .lowerBound:
                    return .boundary(.start, .complete)
                case .upperBound:
                    return .boundary(.end, .complete)
                case .inRange:
                    return .inRange
                default:
                    return .unselected
                }
            default:
                return .unselected
            }
        }
    }
    
}


extension ClosedRange where Bound: Comparable {
    enum Position {
        case lowerBound
        case upperBound
        /// Within the range, but not at bounds
        case inRange
        /// Outside the range, before lowerBound
        case before
        /// Outside the range, after upperBound
        case after
    }
    
    func position(of value: Bound) -> Position {
        if value == lowerBound {
            return .lowerBound
        } else if value == upperBound {
            return .upperBound
        } else if contains(value) {
            return .inRange
        } else if value < lowerBound {
            return .before
        } else {
            return .after
        }
    }
}


#Preview {
    
    @Previewable @State var selection: Calendar.DayRangeSelection = .none    
    @Previewable @State var calendarIdentifier: Calendar.Identifier = .gregorian
    @Previewable @State var locale = Locale(identifier: "en_US")
    @Previewable @State var daysToShow: Int = 30
    
    let calendarIdentifiers: [Calendar.Identifier] = [
        .gregorian,
        .chinese
    ]
    
    let locales: [Locale] = [
        Locale(identifier: "en_US"),
        Locale(identifier: "zh_CN"),
        Locale(identifier: "fr_FR"),
        Locale(identifier: "ja_JP")
    ]
    
    var calendar: Calendar {
        var calendar = Calendar(identifier: calendarIdentifier)
        calendar.locale = locale
//        calendar.firstWeekday = firstWeekday
        return calendar
    }
    
    var currentDay: Calendar.Day {
        try! calendar.currentDay()
    }
    
    var startAvailableDay: Calendar.Day {
        currentDay
    }
    
    var endAvailableDay: Calendar.Day {
        try! startAvailableDay.advance(by: daysToShow - 1)
    }
    
    var lowestRateDaysRange: ClosedRange<Calendar.Day> {
        let start = try! startAvailableDay.advance(by: 5)
        let end = try! startAvailableDay.advance(by: 8)
        return start...end
    }
    
    var availableDaysRange: ClosedRange<Calendar.Day> {
        startAvailableDay...endAvailableDay
    }

    VStack {
        Form {
            Section("Calendar Options") {
                Picker("Calendar Type", selection: $calendarIdentifier) {
                    ForEach(calendarIdentifiers, id: \.self) { identifier in
                        Text(String(describing: identifier))
                            .tag(identifier)
                    }
                }
                .pickerStyle(.menu)
                
                Picker("Locale", selection: $locale) {
                    ForEach(locales, id: \.self) { locale in
                        Text(locale.identifier)
                            .tag(locale)
                    }
                }
                .pickerStyle(.menu)
                
                LabeledContent("Available Days") {
                    TextField("", value: $daysToShow, format: .number)
                        .multilineTextAlignment(.trailing)
                }
            }
            
            Section("Calendar") {
                VStack {
                    DaysOfWeekHeaderView()
                    
                    CalendarDayRangePicker(
                        selection: $selection,
                        in: startAvailableDay...endAvailableDay,
                        dayClassification: { day in
                            if day.dayComponent == 1 {
                                return .holiday(text: "元旦")
                            }
                            if day.dayComponent == 2 {
                                return .holiday(text: "休")
                            }
                            if day.dayComponent == 3 {
                                return .adjustmentDay(text: "班/情人节")
                            }
                            if day.dayComponent == 10 {
                                return .adjustmentDay(text: "调休日")
                            }
                            return .default
                        },
                        rate: { day in
                            guard day.isContained(in: availableDaysRange) else {
                                return .unavailable
                            }
                            // Alternate between points and currency for demonstration
                            let usePoints = day.dayComponent % 2 == 0
                            if day.isContained(in: lowestRateDaysRange) {
                                return usePoints
                                    ? .lowest(rate: Price(points: 30000))
                                    : .lowest(rate: Price(amount: 600, currencyCode: "CNY"))
                            }
                            return usePoints
                                ? .default(rate: Price(points: 50000))
                                : .default(rate: Price(amount: 700, currencyCode: "CNY"))
                        }
                    )
                }
            }
            .environment(\.calendar, calendar)
            .environment(\.locale, locale)
        }
    }
    .task {
        let nextDay = try! calendar.currentDay().advance(by: 1)
        selection = .complete(startAvailableDay...nextDay)
    }
    .onChange(of: calendar) { oldValue, newValue in
        let nextDay = try! calendar.currentDay().advance(by: 1)
        selection = .complete(startAvailableDay...nextDay)
    }
    .onChange(of: locale) { oldValue, newValue in
        let nextDay = try! calendar.currentDay().advance(by: 1)
        selection = .complete(startAvailableDay...nextDay)
    }
    .previewFontLoading()

}

 





