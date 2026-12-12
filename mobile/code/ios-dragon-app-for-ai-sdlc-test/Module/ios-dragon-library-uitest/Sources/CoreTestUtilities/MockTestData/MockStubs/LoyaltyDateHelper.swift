//
//  LoyaltyDateHelper.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 9/2/25.
//

import Foundation

public struct LoyaltyDateHelper {
    private static let dateFormatter: DateFormatter = {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter
    }()
    
    private static let testDateFormatter: DateFormatter = {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy/M/d"
        return formatter
    }()

    public static func formatDate(_ date: Date) -> String {
        return dateFormatter.string(from: date)
    }
    
    public static func formatDateForTest(_ date: Date) -> String {
        return testDateFormatter.string(from: date)
    }

    public static func daysFromNow(_ days: Int) -> String {
        let date =
            Calendar.current.date(byAdding: .day, value: days, to: Date())
            ?? Date()

        return formatDate(date)
    }
    
    public static func daysFromNowForTest(_ days: Int) -> String {
        let date =
            Calendar.current.date(byAdding: .day, value: days, to: Date())
            ?? Date()

        return formatDateForTest(date)
    }
    
    public static func monthsFromNow(_ days: Int) -> String {
        let date =
            Calendar.current.date(byAdding: .month, value: days, to: Date())
            ?? Date()

        return formatDate(date)
    }
    
    public static func monthsFromNowForTest(_ days: Int) -> String {
        let date =
            Calendar.current.date(byAdding: .month, value: days, to: Date())
            ?? Date()

        return formatDateForTest(date)
    }
    
}
