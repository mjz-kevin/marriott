//
//  CalendarDayRatePicker.swift
//  MarriottShop
//
//  Created by Bain Kennedy on 7/31/25.
//

import SwiftUI
import CommonUI
import CommonData
import Common

struct CalendarDayRatePicker: View {
    let propertyId: String?
    let offer: Offer?
    let onDatesSelected: ((Date, Date, Bool) -> String?)?

    @Environment(SharedEnvironment.self) var sharedEnvironment
    @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
    @Environment(\.dismiss) var dismiss
    @Environment(\.analytics) var tracker
    @Environment(\.snackbar) var snackbar

    @State var checkPriceCalendar = false
    @State private var selection: Calendar.DayRangeSelection = .none
    @State private var rateViewModel: CalendarRateViewModel?
    @State var holidayManager = HolidayManager()
    @State private var footerHeight: CGFloat = 0
    @State private var offerIndicatorHeight: CGFloat = 0
    @State private var scrollPosition = ScrollPosition()

    // Calendar properties
    private let calendar = Calendar.current
    private let daysToShow: Int = 320
    
    private let calendarService: CalendarService
    private let rateService: RateService
    
    private var isFlexible: Bool {
        propertyId != nil
    }

    private var snackBarBottomPadding: CGFloat {
        footerHeight + (offer != nil ? offerIndicatorHeight + .space.large : 0)
    }

    init(propertyId: String? = nil,
         offer: Offer? = nil,
         calendarService: CalendarService,
         rateService: RateService,
         onDatesSelected: ((Date, Date, Bool) -> String?)? = nil) {
        self.propertyId = propertyId
        self.offer = offer
        self.calendarService = calendarService
        self.rateService = rateService
        self.onDatesSelected = onDatesSelected
    }
    
    var body: some View {
        VStack(spacing: .zero) {
            ScrollView {
                CalendarDayRangePicker(
                    selection: $selection,
                    in: startAvailableDay...endAvailableDay,
                    dayClassification: { day in
                        getDayClassification(day)
                    },
                    rate: { day in
                        guard let rateViewModel else { return .unavailable }
                        // Lazy loading: rateStatus automatically loads the month if not cached.
                        // Observe lastUpdated to trigger view updates when new rates are fetched.
                        _ = rateViewModel.lastUpdated
                        return rateViewModel.rateStatus(for: day) ?? .loading
                    }
                )
                .padding(.horizontal, .space.xLarge)
            }
            .scrollPosition($scrollPosition, anchor: .top)
            .scrollTargetBehavior(.viewAligned)
            .safeAreaInset(edge: .top) {
                if isFlexible {
                    flexibleHeader
                } else {
                    normalHeader
                }
            }
        }
        .safeAreaInset(edge: .bottom, spacing: 0) {
            VStack(spacing: 0) {
                if let offer {
                    CalendarOfferIndicator(offer: offer)
                        .onGeometryChange(for: CGFloat.self, of: \.size.height) { offerIndicatorHeight = $0 }
                }

                Group {
                    if isFlexible {
                        flexibleFooter
                    } else {
                        normalFooter
                    }
                }
                .onGeometryChange(for: CGFloat.self, of: \.size.height) { footerHeight = $0 }
            }
        }
        .background(.theme.background.content)
        .presentationCornerRadius(.borderRadius.xLarge)
        .frame(maxHeight: UIScreen.main.bounds.height * 0.8)
        .safeAreaInset(edge: .top) {
            sheetHeaderView
        }
        .task {
            initializeViewModel()
            setupInitialSelection()
            scrollToSelection()
            // Preload current and next month for better initial UX
            // Additional months will be loaded on-demand as user scrolls
            await rateViewModel?.preloadCurrentMonth(includeNextMonth: true)
        }
        .trackViewAnalytics(for: .onAppear) {
            SearchAnalytics.Calendar.screenViewed
        }
    }
    
    // MARK: - Header Views
    private var sheetHeaderView: some View {
        SheetHeaderView(
            noDivider: true,
            rightItem: {
                DismissButton()
            },
            titleItem: {
                Text(.CalendarDayRatePicker.selectDates)
                    .textStyle(.subtitleMedium)
            }
        )
    }

    
    // MARK: - Helper Properties
    private var startAvailableDay: Calendar.Day {
        try! calendar.currentDay()
    }

    private var endAvailableDay: Calendar.Day {
        try! startAvailableDay.advance(by: daysToShow - 1)
    }
    
    private var fromDate: Date? {
        switch selection {
        case .none:
            return nil
        case let .partial(_, day):
            return day.dateRange.lowerBound
        case let .complete(closedRange):
            return closedRange.lowerBound.dateRange.lowerBound
        }
    }
    
    private var toDate: Date? {
        switch selection {
        case let .complete(closedRange):
            return closedRange.upperBound.dateRange.lowerBound
        default:
            return nil
        }
    }

    private var selectedDateRange: ClosedRange<Calendar.Day>? {
        switch selection {
        case .none:
            return nil
        case .partial(_, let day):
            // For partial selection, create a 1-night range (check-in to check-out)
            guard let nextDay = try? day.advance(by: 1) else { return nil }
            return day...nextDay
        case .complete(let range):
            return range
        }
    }
    
    // MARK: - Helper Methods
    private func initializeViewModel() {
        holidayManager.load()
        checkPriceCalendar = searchCriteriaEnvironment.searchCriteria.dates.isFlexible
        guard rateViewModel == nil, let propertyId else { return }

        rateViewModel = CalendarRateViewModel(
            propertyId: propertyId,
            customerId: sharedEnvironment.loyaltyInfo?.altCustomerId,
            searchCriteria: searchCriteriaEnvironment.searchCriteria,
            calendarService: calendarService,
            rateService: rateService,
            currencyExchanger: sharedEnvironment.currencyExchanger
        )
    }
    
    private func scrollToSelection() {
        guard case .complete(let range) = selection else { return }
        let checkInDay = range.lowerBound
        guard let month = try? calendar.month(containing: checkInDay) else { return }
        
        Task { @MainActor in
            withAnimation(.easeInOut(duration: 0.75)) {
                scrollPosition.scrollTo(id: month, anchor: .top)
            }
        }
    }
    
    private func getDayClassification(_ day: Calendar.Day) -> CalendarDayRangePicker.DayClassification {
        
        guard let rule = holidayManager.findMatchingRule(by: day) else {
            return .default
        }
        
        if rule.isHoliday {
            let extraTitle = LocalizedStringResource(stringLiteral: rule.extra.title)
            if rule.extra.shouldHighlight {
                return .holiday(
                    text: extraTitle
                )
            } else {
                return .adjustmentDay(text: extraTitle)
            }
        }
        
        return .default
    }
    
    private func setupInitialSelection() {
        defer {
            Task {
                guard let selectedDateRange = selectedDateRange else { return }
                rateViewModel?.requestLowestRate(for: selectedDateRange)
            }
        }
        do {
            let checkInDate = searchCriteriaEnvironment.searchCriteria.dates.checkIn
            let checkOutDate = searchCriteriaEnvironment.searchCriteria.dates.checkOut
            
            let startDay = max(startAvailableDay, try Calendar.Day(containing: checkInDate, calendar: calendar))
            let endDay = min(endAvailableDay, try Calendar.Day(containing: checkOutDate, calendar: calendar))

            if startDay >= endDay{
                selection = .partial(.start, startDay)
            } else {
                selection = .complete(startDay...endDay)
            }
        } catch {
            // Fallback to default selection
            let nextDay = try! calendar.currentDay().advance(by: 1)
            selection = .complete(startAvailableDay...nextDay)
        }
    }
    
    private func updateSearchDates(range: ClosedRange<Calendar.Day>) {
        let checkIn = range.lowerBound.dateRange.lowerBound
        let checkOut = range.upperBound.dateRange.lowerBound

        searchCriteriaEnvironment.searchCriteria.dates.checkIn = checkIn
        searchCriteriaEnvironment.searchCriteria.dates.checkOut = checkOut
        searchCriteriaEnvironment.searchCriteria.dates.isFlexible = checkPriceCalendar
    }
    
    private func currentDates(with range: ClosedRange<Calendar.Day>) -> (Date, Date) {
        let checkIn = range.lowerBound.dateRange.lowerBound
        let checkOut = range.upperBound.dateRange.lowerBound
        return (checkIn, checkOut)
    }
}

extension CalendarDayRatePicker {
    
    var flexibleHeader: some View {
        VStack(spacing: .zero) {
            DaysOfWeekHeaderView()
                .padding(.horizontal, .space.xLarge)
            HorizontalDivider()
        }
        .background(.theme.background.content)
    }
    
    @ViewBuilder
    var flexibleFooter: some View {
        if let range = selectedDateRange {
            CalendarSelectionFooter(
                dateRange: range,
                rate: rateViewModel?.lowestPrice,
                isLoading: rateViewModel?.isLoading ?? false,
                onSelect: {
                    handleDateSelection(range: range)
                }
            )
            .onChange(of: selection) { _, newValue in
                Task {
                    guard let selectedDateRange = selectedDateRange else { return }
                    let lowestRateRequest = rateViewModel?.requestLowestRate(for: selectedDateRange)
                    
                    guard let lowestRateRequest = rateViewModel?.lowestRateRequest else { return }
                    await lowestRateRequest.task.value
                    
                    /// Garentee the `lowestRateRequest` is the latest active request.
                    guard lowestRateRequest.id == rateViewModel?.lowestRateRequest?.id else { return }
                    
                    let isRateAvaliable = rateViewModel?.lowestRate?.status.isAvaliable ?? false
                    if lowestRateRequest.task.isCancelled == false, !isRateAvaliable {
                        showUnavaliableRateMessage()
                    }
                }
            }
        }
    }
    
    var normalHeader: some View {
        VStack(spacing: 0) {
            HStack(spacing: .space.demiLarge) {
                if let fromDate {
                    Text(
                        fromDate,
                        format: .dateTime.day().month().weekday()
                    )
                    .frame(maxWidth: .infinity)
                } else {
                    Spacer()
                }
                Image(icon: .system(type: .arrow_forward))
                    .resizable()
                    .frame(width: 16, height: 16)
                if let toDate {
                    Text(
                        toDate,
                        format: .dateTime.day().month().weekday()
                    )
                    .frame(maxWidth: .infinity)
                } else if case .partial = selection {
                    Text(.CalendarDayRatePicker.checkOut)
                        .foregroundStyle(.theme.text.alternate)
                        .frame(maxWidth: .infinity)
                } else {
                    Spacer()
                }
            }
            .textStyle(.bodySmall)
            .foregroundStyle(.theme.text.default)
            .padding(.vertical, 12)
            .padding(.horizontal, .space.large)
            .background {
                RoundedRectangle(
                    cornerRadius: .borderRadius.large,
                    style: .continuous
                )
                .fill(.theme.background.content)
                .strokeBorder(.theme.border.default, lineWidth: 1)
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.vertical, 8)
            
            DaysOfWeekHeaderView()
                .padding(.horizontal, .space.xLarge)
            
            HorizontalDivider()
        }
        .background(.theme.background.content)
    }
    
    var normalFooter: some View {
        VStack(spacing: 0) {
            HorizontalDivider()
            VStack(spacing: .space.large) {
                HStack(spacing: .space.demiXLarge) {
                    Text(.CalendarDayRatePicker.calendarFlexibleDateToggle)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    
                    Checkbox(isChecked: $checkPriceCalendar)
                        .contentShape(Rectangle())
                }
                
                PrimaryButton(
                    checkPriceCalendar ?
                        .CalendarDayRatePicker.calendarCtaContinueFlexible :
                        .CalendarDayRatePicker.calendarCtaSelectDates(numNights: numberOfNights),
                    type: .large,
                    isLoading: numberOfNights == 0
                ) {
                    tracker.track(event: SearchAnalytics.Calendar.applyDatesCTA(flexibleDates: checkPriceCalendar))
                    guard let range = selectedDateRange else { return }
                    handleDateSelection(range: range)
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.vertical, .spaceRole.cardMarginDefault)
        }
        .background(.theme.background.content)
    }
    
    var numberOfNights: Int {
        return switch selection {
        case .none:
            0
        case .partial:
            1
        case .complete(let closedRange):
            if let days = try? calendar.days(
                intersecting: closedRange.dateRange
            ) {
                days.count - 1
            } else {
                0
            }
        }
    }
    
    private func handleDateSelection(range: ClosedRange<Calendar.Day>) {
        let dates = currentDates(with: range)
        if let offer,
           let stays = Date.daysBetweenDates(start: dates.0, end: dates.1),
           stays < offer.minimumStay {
            showMinimumStayNotMetMessage()
        } else if let message = onDatesSelected?(dates.0, dates.1, checkPriceCalendar) {
            snackbar.defaultBottomPadding = snackBarBottomPadding
            snackbar.show(
                message: message,
                actions: [.button(icon: .system(type: .clear), style: .theme.text.defaultReverse)]
            )
        } else {
            updateSearchDates(range: range)
            dismiss()
        }
    }

    private func showMinimumStayNotMetMessage() {
        snackbar.defaultBottomPadding = snackBarBottomPadding
        snackbar.show(
            message: String(localized: .CalendarDayRatePicker.minimumStayNotMet),
            actions: [.button(icon: .system(type: .clear), style: .theme.text.defaultReverse)]
        )
    }
}

extension CalendarDayRatePicker {
    func showUnavaliableRateMessage() {
        snackbar.defaultBottomPadding = snackBarBottomPadding
        snackbar.show(
            message: LocalizedStringResource.CalendarDayRatePicker.soldOutMessage.toString(),
            actions: [.button(icon: .system(type: .clear), style: .theme.text.defaultReverse)]
        )
    }
}

#Preview("Calendar with Mock Data", traits: .chinese) {
    let mockRateViewModel = MockCalendarRateViewModel()
    
    CalendarDayRatePickerWithMockData(
        property: MockProperty.jwMarriottShanghai,
        rateViewModel: mockRateViewModel
    )
}

// MARK: - Mock Components for Testing
private struct CalendarDayRatePickerWithMockData: View {
    let property: PropertyData
    let rateViewModel: MockCalendarRateViewModel
    
    @State private var selection: Calendar.DayRangeSelection = .none
    private let calendar = Calendar.current
    private let daysToShow: Int = 90
    
    var body: some View {
        VStack(spacing: .zero) {
            Text("Mock Calendar with Rates")
                .textStyle(.subtitleMedium)
                .padding()
            
            ScrollView {
                VStack(spacing: .space.large) {
                    DaysOfWeekHeaderView()
                        .padding(.horizontal, .space.xLarge)
                    
                    CalendarDayRangePicker(
                        selection: $selection,
                        in: startAvailableDay...endAvailableDay,
                        dayClassification: { _ in .default },
                        rate: { day in
                            rateViewModel.mockRateStatus(for: day)
                        }
                    )
                }
                .padding(.horizontal, .space.xLarge)
            }
        }
        .background(.theme.background.content)
        .onAppear {
            let nextDay = try! calendar.currentDay().advance(by: 1)
            selection = .complete(startAvailableDay...nextDay)
        }
    }
    
    private var startAvailableDay: Calendar.Day {
        try! calendar.currentDay()
    }
    
    private var endAvailableDay: Calendar.Day {
        try! startAvailableDay.advance(by: daysToShow - 1)
    }
}

private class MockCalendarRateViewModel {
    func mockRateStatus(for day: Calendar.Day) -> CalendarDayRangePicker.RateStatus {
        let calendar = Calendar.current
        let startOfToday = calendar.startOfDay(for: Date())
        let dayDate = day.startDate
        
        // Past dates are unavailable
        guard dayDate >= startOfToday else {
            return .unavailable
        }
        
        // Loading state for far future dates
        let daysFromNow = calendar.dateComponents([.day], from: startOfToday, to: dayDate).day ?? 0
        if daysFromNow > 60 {
            return .loading
        }
        
        // Generate mock rates
        let baseAmount = 1650.0 + Double(daysFromNow % 10) * 45.0 + Double.random(in: -80...120)
        let price = Price(amount: Decimal(baseAmount), currencyCode: "CNY")
        
        // Mark some days as "lowest" rates
        let isLowest = (daysFromNow % 7 == 2) || (daysFromNow % 7 == 5) // Tuesday and Friday
        
        return isLowest ? .lowest(rate: price) : .default(rate: price)
    }
}
