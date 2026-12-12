//
//  CalendarRateViewModel.swift
//  MarriottShop
//
//  Created by Bain Kennedy on 7/31/25.
//

import Foundation
import SwiftUI
import Common
import CommonUI
import CommonData
import Apollo

@MainActor
@Observable
final class CalendarRateViewModel {
    struct RateRequest {
        enum Error: Swift.Error {
            case invalidResponse
        }
        
        let id: UUID
        let task: Task<Void, Never>
        var result: Result<(price: Price, status: Rate.Status), Swift.Error>?
    }
    
    // MARK: - Properties
    private let propertyId: String
    private let customerId: String?
    private let searchCriteria: NewSearchCriteria
    private let rateService: RateService
    private let calendarService: any CalendarService
    private let currencyExchanger: Currency.Exchanger

    // Rate data storage
    private var rateDictionary: [Calendar.Day: RateData] = [:]

    // Trigger for SwiftUI updates when dictionary changes
    private(set) var lastUpdated: Date = Date()

    // Loading state
    var isLoading: Bool { lowestRateRequest?.result == nil }
    var error: Error?

    // Date range management
    private let calendar = Calendar.current
    private let chunkSize: Int = 31 // API limit: 31 days per request
    private var loadingMonthKeys: Set<String> = []
    private var unavailableDays: Set<Calendar.Day> = []

    private(set) var lowestRateRequest: RateRequest? = nil
    
    // Footer display
    var lowestRate: (price: Price, status: Rate.Status)? { try? lowestRateRequest?.result?.get() }
    var lowestPrice: Price? { lowestRate?.price }

    // MARK: - Initialization
    init(propertyId: String,
         customerId: String? = nil,
         searchCriteria: NewSearchCriteria,
         calendarService: any CalendarService,
         rateService: RateService,
         currencyExchanger: Currency.Exchanger) {
        self.propertyId = propertyId
        self.customerId = customerId
        self.searchCriteria = searchCriteria
        self.calendarService = calendarService
        self.rateService = rateService
        self.currencyExchanger = currencyExchanger
    }
    
    // MARK: - Rate Status Provider
    func rateStatus(for day: Calendar.Day) -> CalendarDayRangePicker.RateStatus {
        // First check if we have cached rate data (takes priority over unavailable marking)
        if let rateData = rateDictionary[day] {
            var ratePrice: Price {
                return if let currency = searchCriteria.currency {
                    currencyExchanger.exchange(to: currency, with: rateData.price)
                } else {
                    rateData.price
                }
            }
            return rateData.isLowest ? .lowest(rate: ratePrice) : .default(rate: ratePrice)
        }

        // Check if day is in the past (before today)
        let today = calendar.startOfDay(for: Date())
        if day.startDate < today {
            return .unavailable
        }

        // If marked unavailable and no cached data, it's truly unavailable
        if unavailableDays.contains(day) {
            return .unavailable
        }

        // On-demand load: if this day is missing, trigger its month load in background
        if let month = try? calendar.month(containing: day.startDate) {
            let comps = month.dateComponents
            let key = "\(comps.year ?? 0)-\(comps.month ?? 0)"
            if !loadingMonthKeys.contains(key) {
                loadingMonthKeys.insert(key)
                Task { @MainActor [weak self] in
                    await self?.loadMonthIfNeeded(month)
                    self?.loadingMonthKeys.remove(key)
                }
            }
        }

        // Return loading state while month is being fetched
        return .loading
    }


    // MARK: - Lowest Rate Calculation

    /// Returns the lowest rate for a given date range, or nil if any day in the range is loading or unavailable
    func requestLowestRate(for range: ClosedRange<Calendar.Day>) {
        lowestRateRequest?.task.cancel()
        lowestRateRequest = nil

        let checkIn = range.lowerBound.dateRange.lowerBound
        let checkOut = range.upperBound.dateRange.lowerBound
        let taskId: UUID = UUID()
        
        let task = Task { @MainActor [weak self, searchCriteria, propertyId, customerId, rateService] in
            do {
                try Task.checkCancellation()
                
                var criteria = searchCriteria
                criteria.dates.checkIn = checkIn
                criteria.dates.checkOut = checkOut
                criteria.searchFactor = .properties(codes: [propertyId])
                
                let response = try await rateService.getLowestRates(for: customerId, searchCriteria: criteria)

                try Task.checkCancellation()

                guard let filteredRates = response.first?.rates.filter({
                    searchCriteria.isUsePoints ? $0.category == .points : $0.category != .points
                }) else {
                    throw RateRequest.Error.invalidResponse
                }

                let selectedRate: Rate? = searchCriteria.isUsePoints ? filteredRates.lowestPointsRate : filteredRates.lowestCashRate
                
                guard let selectedRate else { throw RateRequest.Error.invalidResponse }

                let price: Price
                switch selectedRate.mode {
                case .cash(let cash):
                    price = Price(amount: searchCriteria.includeTaxAndFees ? cash.total.amount : cash.net.amount, currencyCode: cash.net.currency)
                case .points(let points):
                    price = Price(points: points.amount)
                case .none:
                    throw RateRequest.Error.invalidResponse
                }
                
                if self?.lowestRateRequest?.id == taskId {
                    self?.lowestRateRequest?.result = Result.success((price, selectedRate.status))
                }
            } catch {
                if self?.lowestRateRequest?.id == taskId {
                    self?.lowestRateRequest?.result = .failure(error)
                }
            }
        }
        self.lowestRateRequest = RateRequest(id: taskId, task: task, result: nil)
    }

    // MARK: - Data Loading

    /// Preloads the current month and optionally the next month for better initial UX.
    /// Called when the calendar first appears to reduce initial loading states.
    func preloadCurrentMonth(includeNextMonth: Bool = true) async {
        let today = calendar.startOfDay(for: Date())

        // Load current month
        if let currentMonth = try? calendar.month(containing: today) {
            let comps = currentMonth.dateComponents
            let key = "\(comps.year ?? 0)-\(comps.month ?? 0)"
            if !loadingMonthKeys.contains(key) {
                print("🚀 [CalendarRateViewModel] Preloading current month: \(key)")
                loadingMonthKeys.insert(key)
                await loadMonthIfNeeded(currentMonth)
                loadingMonthKeys.remove(key)
            }
        }

        // Optionally preload next month for smoother scrolling
        if includeNextMonth {
            if let nextMonthDate = calendar.date(byAdding: .month, value: 1, to: today),
               let nextMonth = try? calendar.month(containing: nextMonthDate) {
                let comps = nextMonth.dateComponents
                let key = "\(comps.year ?? 0)-\(comps.month ?? 0)"
                if !loadingMonthKeys.contains(key) {
                    print("🚀 [CalendarRateViewModel] Preloading next month: \(key)")
                    loadingMonthKeys.insert(key)
                    await loadMonthIfNeeded(nextMonth)
                    loadingMonthKeys.remove(key)
                }
            }
        }
    }

    /// Loads rates for a specific calendar month on-demand, splitting into 31-day chunks as needed.
    @MainActor
    private func loadMonthIfNeeded(_ month: Calendar.Month) async {
        let today = calendar.startOfDay(for: Date())
        guard let monthStart = calendar.date(from: DateComponents(year: month.dateComponents.year, month: month.dateComponents.month, day: 1)),
              let nextMonthStart = calendar.date(byAdding: .month, value: 1, to: monthStart) else { return }
        // Clamp start to today to avoid past requests
        let clampedStart = max(monthStart, today)
        if clampedStart >= nextMonthStart { return }

        var chunkStart = clampedStart
        while chunkStart < nextMonthStart {
            let proposedEnd = calendar.date(byAdding: .day, value: chunkSize, to: chunkStart) ?? nextMonthStart
            let chunkEnd = min(proposedEnd, nextMonthStart)

            var chunkDays: [Calendar.Day] = []
            if let seq = try? calendar.days(intersecting: chunkStart..<chunkEnd) {
                for d in seq { chunkDays.append(d) }
            }
            if !chunkDays.isEmpty && chunkDays.allSatisfy({ rateDictionary[$0] != nil || unavailableDays.contains($0) }) {
                chunkStart = chunkEnd
                continue
            }

            print("🔄 [CalendarRateViewModel] On-demand loading: \(chunkStart) to \(chunkEnd)")
            let rateStream = calendarService.calendarRatesByPropertyStream(
                propertyId: propertyId,
                startDate: chunkStart,
                endDate: chunkEnd,
                searchCriteria: searchCriteria
            )
            do {
                var madeAnyProgress = false
                let beforeCount = rateDictionary.count
                for try await response in rateStream {
                    processCalendarRateResponse(response)
                    madeAnyProgress = true
                }
                // Determine progress: new rates or explicit zero-rate response
                let afterCount = rateDictionary.count
                if afterCount > beforeCount {
                    madeAnyProgress = true
                } else {
                    // No new data came back for this chunk. Only mark days as unavailable
                    // if they don't already have rates (to handle concurrent loads gracefully).
                    if !chunkDays.isEmpty {
                        let daysToMarkUnavailable = chunkDays.filter { rateDictionary[$0] == nil }
                        if !daysToMarkUnavailable.isEmpty {
                            for d in daysToMarkUnavailable { unavailableDays.insert(d) }
                            // Trigger UI update
                            lastUpdated = Date()
                        }
                    }
                    break
                }
//                if !madeAnyProgress { break }
                print("Made any progress: \(madeAnyProgress)")
            } catch {
                print("❌ [CalendarRateViewModel] Error loading month chunk: \(error)")
                self.error = error
                break
            }

            chunkStart = chunkEnd
        }
    }
    
    // MARK: - Response Processing
    private func processCalendarRateResponse(_ response: CalendarRateResponse) {
        var newRates: [Calendar.Day: RateData] = [:]
        var allRates: [RateData] = []
        
        // First pass: convert unified rate types to internal format
        for calendarRateData in response.rates {
            let price: Price
            
            switch calendarRateData.rateType.mode {
            case .cash(let cash):
                price = Price(
                    amount: cash.net.amount,
                    currencyCode: cash.net.currency
                )
            case .points(let points):
                price = Price(points: points.amount)
            case .none:
                continue
            }
            
            let rateData = RateData(
                startDate: calendarRateData.day.startDate,
                endDate: calendarRateData.day.endDate,
                price: price,
                isLowest: calendarRateData.isLowest // Use the flag from data mapping
            )
            
            allRates.append(rateData)
            newRates[calendarRateData.day] = rateData
        }
        
        // Second pass: identify lowest rates if not already determined
        if !allRates.isEmpty && !allRates.contains(where: { $0.isLowest }) {
            let sortedRates = allRates.sorted { $0.price.amount < $1.price.amount }
            let lowestAmount = sortedRates.first?.price.amount ?? 0
            let threshold = lowestAmount * 1.1 // Within 10% of lowest rate
            
            for (day, rateData) in newRates {
                let updatedRateData = RateData(
                    startDate: rateData.startDate,
                    endDate: rateData.endDate,
                    price: rateData.price,
                    isLowest: false//rateData.price.amount <= threshold
                )
                newRates[day] = updatedRateData
            }
        }

        print("💾 [CalendarRateViewModel] Storing \(newRates.count) rates in dictionary (total now: \(rateDictionary.count + newRates.count))")

        // Update the dictionary
        rateDictionary.merge(newRates) { _, new in new }

        // Clear unavailable markers for days we just populated
        for day in newRates.keys {
            if unavailableDays.contains(day) {
                print("Removing: \(day)")
                unavailableDays.remove(day)
            }
        }

        // Trigger SwiftUI view update
        lastUpdated = Date()
    }
}

// MARK: - Supporting Types
extension CalendarRateViewModel {
    struct RateData {
        let startDate: Date
        let endDate: Date
        let price: Price
        let isLowest: Bool
    }
}

extension Currency.Exchanger {
    func exchange(to currency: String, with price: Price) -> Price {
        return switch price.valueType {
        case .currency(let originalCurrency):
            exchange(amount: NSDecimalNumber(decimal: price.amount).doubleValue,
                     fromCode: originalCurrency, toCode: currency)
            .map { Price(amount: Decimal($0), currencyCode: currency) }
            ?? Price(amount: price.amount, currencyCode: originalCurrency)
        default:
            price
        }
    }
}

extension Array where Element == Price {
    
    var average: Element? {
        guard count > 0,
              let valueType = first?.valueType else { return nil }
        let totalAmount = map { $0.amount }.reduce(0, +)
        let averageAmount = totalAmount / Decimal(count)
        return switch valueType {
        case let .currency(value):
            Price(amount: averageAmount, currencyCode: value)
        case .points:
            averageAmount.safeDecimalToInt.map { Price(points: $0) }
        }
    }
}

private extension Decimal {
    
    var safeDecimalToInt: Int? {
        let nsDecimal = self as NSDecimalNumber
        let intValue = nsDecimal.intValue
        
        if nsDecimal != NSDecimalNumber(value: intValue) {
            return nil
        }
        return intValue
    }
}
