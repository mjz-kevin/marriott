//
//  MonthView.swift
//  CommonUI
//
//  Created by Paul Kim on 3/6/25.
//

import SwiftUI

public struct DaysOfWeekHeaderView: View {
    
    @Environment(\.calendar) var calendar
    @Environment(\.locale) var locale
    
    public init() {}
    
    public var body: some View {
        HStack(spacing: 0) {
            Group {
                ForEach(calendar.daysOfWeekSymbols(locale: locale, usage: .standalone, style: .veryShort), id: \.self) { symbol in
                    Text(symbol)
                }
            }
            .textStyle(.overline)
            .frame(maxWidth: .infinity)
        }
        .padding(.top, .space.medium)
        .padding(.bottom, 12)
    }
    
}

struct MonthView<DayContent: View>: View {
    
    let month: Calendar.Month
    let dayContent: (Calendar.Day) -> DayContent
    
    @Environment(\.locale) private var locale
    
    init(month: Calendar.Month, @ViewBuilder dayContent: @escaping (Calendar.Day) -> DayContent) {
        self.month = month
        self.dayContent = dayContent
    }
    
    var isMonthTitleInline: Bool {
        guard let firstDayOfWeek = try? month.day(dayOfMonth: 1).dayOfWeekComponent,
        let index = month.dayOfWeekIndices.firstIndex(of: firstDayOfWeek) else {
            return false
        }
        let emptyCellsWidthProportion = CGFloat(index) / CGFloat(month.dayOfWeekIndices.count)
        
        return emptyCellsWidthProportion > 0.5
    }
    
    var monthTitle: String? {
        return try? month.monthSymbol(locale: locale, usage: .standalone, style: .full)
    }
    
    var monthTitleVerticalAlignment: VerticalAlignment {
        isMonthTitleInline ? .top : .bottom
    }
    
    var body: some View {
        ZStack(alignment: Alignment(horizontal: .center, vertical: .monthTitleAlignment)) {
            monthTitleView()
            
            Grid(horizontalSpacing: 0, verticalSpacing: 0) {
                ForEach(month.weekOfMonthIndices, id: \.self) { weekOfMonthIndex in
                    GridRow {
                        // Day cells
                        ForEach(month.dayOfWeekIndices, id: \.self) { dayOfWeekIndex in
                            if let day = try? month.day(weekOfMonth: weekOfMonthIndex, dayOfWeek: dayOfWeekIndex) {
                                dayContent(day)
                                    .aspectRatio(1, contentMode: .fit)
                                    .background {
                                        backgroundView(for: day)
                                    }
                            } else {
                                Color.clear
                                    .aspectRatio(1, contentMode: .fit)
                            }
                        }
                    }
                }
            }
            .foregroundStyle(.theme.text.default)
        }
        .id(month)
    }
    
    func monthTitleView() -> some View {
        HStack {
            ForEach(month.dayOfWeekIndices, id: \.self) { dayOfWeekIndex in
                Color.clear
                    .aspectRatio(1, contentMode: .fit)
            }
        }
        .overlay {
            if let monthTitle {
                Text(monthTitle)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .textStyle(.subtitleSmall)
            }
        }
        .alignmentGuide(.monthTitleAlignment) { [alignment = monthTitleVerticalAlignment] in $0[alignment]}
    }
    
    func backgroundView(for day: Calendar.Day) -> some View {
        Group {
            if month.leadingWeekendDayOfWeekIndex == day.dayOfWeekComponent {
                LeadingEdgeBorder()
                    .stroke(lineWidth: 1)
                    .fill(.theme.border.card)
            }
            
            if month.trailingWeekendDayOfWeekIndex == day.dayOfWeekComponent {
                TrailingEdgeBorder()
                    .stroke(lineWidth: 1)
                    .fill(.theme.border.card)
            }
        }
    }
    
    struct LeadingEdgeBorder: Shape {
        func path(in rect: CGRect) -> Path {
            var path = Path()
            path.move(to: CGPoint(x: rect.minX, y: rect.maxY))
            path.addLine(to: CGPoint(x: rect.minX, y: rect.minY))
            return path
        }
    }
    
    struct TrailingEdgeBorder: Shape {
        func path(in rect: CGRect) -> Path {
            var path = Path()
            path.move(to: CGPoint(x: rect.maxX, y: rect.maxY))
            path.addLine(to: CGPoint(x: rect.maxX, y: rect.minY))
            return path
        }
    }
    
    struct DaysOfWeekHeaderView: View {
        
        @Environment(\.calendar) var calendar
        @Environment(\.locale) var locale
        
        var body: some View {
            HStack(spacing: 0) {
                ForEach(calendar.daysOfWeekSymbols(locale: locale, usage: .standalone, style: .veryShort), id: \.self) { symbol in
                    VStack {
                        Text(symbol)
                    }
                    .frame(maxWidth: .infinity)
                    .aspectRatio(1, contentMode: .fit)
                    .border(Color.gray)
                }
            }
            .foregroundStyle(.theme.text.default)
        }
        
    }

}

struct DayView: View {
    
    let day: Calendar.Day
    
    @Environment(\.colorTheme) var theme
    var displayState: DisplayState
    
    var textColor: ThemeStyle {
        switch displayState {
        case .disabled:
            return .text.alternate
        case .selected(let selection):
            switch selection {
            case .leading, .trailing:
                return .text.defaultReverse
            case .contained:
                return .text.default
            }
        case .enabled:
            return .text.default
        }
    }
    
    init(day: Calendar.Day, displayState: DisplayState) {
        self.day = day
        self.displayState = displayState
    }
    
    
    enum DisplayState {
        case disabled
        case selected(Selection)
        case enabled
        
        enum Selection {
            case leading
            case trailing
            case contained
        }
    }
    
    @ViewBuilder var backgroundView: some View {
        switch displayState {
        case .disabled:
            EmptyView()
        case .selected(let selection):
            switch selection {
            case .leading, .trailing:
                ZStack {
                    Rectangle()
                        .fill(theme.backgroundColor.actionTertiary.colorValue)
                        .padding(.vertical, 2)
                    
                    Circle()
                        .fill(theme.backgroundColor.actionBackground.colorValue)
                }
            case .contained:
                Rectangle()
                    .fill(theme.backgroundColor.actionTertiary.colorValue)
                    .padding(.vertical, 2)
            }
        case .enabled:
            EmptyView()
        }
    }
    
    
    var body: some View {
        Text("\(day.dayComponent)")
            .foregroundStyle(textColor)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background {
                backgroundView
            }
    }
}
    

#Preview {
    
//    let chineseCalendar = {
//        var calendar = Calendar(identifier: .chinese)
//        calendar.locale = Locale(identifier: "zh_Hans_CN")
//        calendar.timeZone = TimeZone(identifier: "Asia/Shanghai")!
//        return calendar
//    }()
    
    let calendar = Calendar.current
    let month = try! calendar.currentMonth()
    
    VStack(spacing: 0) {
        DaysOfWeekHeaderView()
        HorizontalDivider()
        MonthView(month: month) { day in
            Text("\(day.dayComponent)")
                .foregroundStyle(.black)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        MonthView(month: try! month.next()) { day in
            DayView(day: day, displayState: .enabled)
        }
    }
    .padding(.horizontal, .space.xLarge)
    .previewLocale()
//    .task {
//        do {
//            print(month.startDate)
//            try print(month.days)
//            let dateComponent = DateComponents(calendar: calendar, year: 2025, month: 3, day: 1, hour: 0)
//            let date = calendar.date(from: dateComponent)
//            let components = calendar.dateComponents([.hour], from: date!)
//            print(date)
//            print(components)
//        } catch {
//            print(error)
//        }
//    }
}

extension VerticalAlignment {
    private enum MonthTitleAlignment: AlignmentID {
        static func defaultValue(in context: ViewDimensions) -> CGFloat {
            return context[.top] // Default to top alignment
        }
    }
    
    static let monthTitleAlignment = VerticalAlignment(MonthTitleAlignment.self)
}
