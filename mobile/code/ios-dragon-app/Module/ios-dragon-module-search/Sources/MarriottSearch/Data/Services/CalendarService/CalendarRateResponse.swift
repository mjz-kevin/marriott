//
//  CalendarRateResponse.swift
//  MarriottSearch
//
//  Created by Ethan on 2026/1/22.
//

import Foundation
import CommonData

struct CalendarRateResponse: Sendable {
    let propertyCode: String
    let startDate: String    // Query start date "2025-10-20"
    let endDate: String      // Query end date "2025-11-10"
    let rates: [CalendarRateData]
    let total: Int
    let status: String
}

struct CalendarRateData: Sendable {
    let day: Calendar.Day           // Direct Calendar.Day object for picker
    let rateType: Rate   // Unified rate type system
    let propertyCode: String        // Property identifier
    let sourceOfRate: String?       // Rate source (e.g., "DSP")
    let isLowest: Bool              // Whether this is the lowest rate for the day
}

extension ShopUXLGraph.IOSChinaProductsByPropertyQuery.Data {
    func mapToCalendarRateResponse(
        propertyId: String,
        startDate: Date,
        endDate: Date
    ) -> CalendarRateResponse {
        let calendar = Calendar.current
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd"

        var sendableRates: [CalendarRateData] = []

        guard let calendarSearch = self.search?.calendarSearchByProperty else {
            print("⚠️ [CalendarRateMapping] No calendarSearchByProperty data in response")
            return CalendarRateResponse(
                propertyCode: propertyId,
                startDate: dateFormatter.string(from: startDate),
                endDate: dateFormatter.string(from: endDate),
                rates: [],
                total: 0,
                status: "NO_DATA"
            )
        }

        print("🔍 [CalendarRateMapping] Processing \(calendarSearch.edges.count) edges from GraphQL response")
        print("🔍 [CalendarRateMapping] Total from API: \(calendarSearch.total), Status: \(calendarSearch.status?.first??.asResponseStatus?.code ?? "UNKNOWN")")
        
        // Map GraphQL response to sendable types
        var edgeIndex = 0
        for edge in calendarSearch.edges {
            edgeIndex += 1

            // Debug: Check what we actually have in the edge
            if edge?.node == nil {
                print("⚠️ [CalendarRateMapping] Edge #\(edgeIndex) - node is nil")
                continue
            }

            guard let node = edge?.node else { continue }

            print("🔍 [CalendarRateMapping] Edge #\(edgeIndex) node: startDate=\(node.startDate?.value ?? "nil"), endDate=\(node.endDate?.value ?? "nil")")

            guard let startDateString = node.startDate?.value,
                  let endDateString = node.endDate?.value else {
                print("⚠️ [CalendarRateMapping] Edge #\(edgeIndex) - date values are nil")
                continue
            }

            guard let nodeStartDate = dateFormatter.date(from: startDateString),
                  let nodeEndDate = dateFormatter.date(from: endDateString) else {
                print("⚠️ [CalendarRateMapping] Edge #\(edgeIndex) - failed to parse dates: '\(startDateString)' and '\(endDateString)'")
                continue
            }

            print("📦 [CalendarRateMapping] Edge #\(edgeIndex): \(startDateString) to \(endDateString)")

            // Create rate data for each day in the range
            // Note: API returns single-day rates with startDate == endDate, so we use <= to include end date
            var currentDate = nodeStartDate
            var dayCount = 0
            while currentDate <= nodeEndDate {
                dayCount += 1
                guard let calendarDay = try? Calendar.Day(containing: currentDate, calendar: calendar) else {
                    currentDate = calendar.date(byAdding: .day, value: 1, to: currentDate) ?? currentDate
                    continue
                }

                // Determine unified rate type from GraphQL data
                let rateType: Rate

                if let rateModes = node.rateModes,
                   let pointsPerQuantity = rateModes.pointsPerQuantity?.points {
                    // Points rate
                    rateType = .init(category: .points, mode: .points(.init(amount: pointsPerQuantity)), status: .success)
                } else if let rateModes = node.rateModes,
                          let lowestAverageRate = rateModes.lowestAverageRate,
                          let lowestAverageRateAmount = lowestAverageRate.amount,
                          let lowestAverageRateAmountValue = lowestAverageRateAmount.amount,
                          let lowestAverageRateDecimalPoint = lowestAverageRateAmount.decimalPoint,
                          let totalRate = rateModes.totalRate,
                          let totalRateAmount = totalRate.amount,
                          let totalRateAmountValue = totalRateAmount.amount,
                          let totalRateDecimalPoint = totalRateAmount.decimalPoint {
                    // Cash rate
                    let cashForNet = Rate.Cash.MonetaryAmount(amount: Decimal(lowestAverageRateAmountValue) / pow(10, lowestAverageRateDecimalPoint),
                                                              currency: lowestAverageRateAmount.currency)
                    let cashForTotal = Rate.Cash.MonetaryAmount(amount: Decimal(totalRateAmountValue) / pow(10, totalRateDecimalPoint),
                                                                currency: totalRateAmount.currency)
                    rateType = .init(category: .standard, // No Response for category from calendar api
                                     mode: .cash(.init(net: cashForNet, total: cashForTotal)),
                                     status: .success)
                } else {
                    // Skip if no valid rate data
                    print("  ⚠️ Day \(dayCount): No valid rate data found")
                    currentDate = calendar.date(byAdding: .day, value: 1, to: currentDate) ?? currentDate
                    continue
                }
                
                let sendableRate = CalendarRateData(
                    day: calendarDay,
                    rateType: rateType,
                    propertyCode: propertyId,
                    sourceOfRate: node.rateModes?.sourceOfRate?.rawValue,
                    isLowest: false // Will be determined by view model comparison logic
                )
                
                sendableRates.append(sendableRate)
                currentDate = calendar.date(byAdding: .day, value: 1, to: currentDate) ?? currentDate
            }
        }
        
        let response = CalendarRateResponse(
            propertyCode: propertyId,
            startDate: dateFormatter.string(from: startDate),
            endDate: dateFormatter.string(from: endDate),
            rates: sendableRates,
            total: calendarSearch.total,
            status: calendarSearch.status?.first??.asResponseStatus?.code ?? "UNKNOWN"
        )

        print("✅ [CalendarRateMapping] Mapped \(sendableRates.count) rate days for property \(propertyId)")

        return response
    }
}

