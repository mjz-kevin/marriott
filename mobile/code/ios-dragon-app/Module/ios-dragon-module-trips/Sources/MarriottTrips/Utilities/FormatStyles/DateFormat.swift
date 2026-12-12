//
//  DateFormat.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/26/25.
//

import Foundation

/// A namespace provider for date formatting configurations
enum DateFormat {
    
}

// MARK: - FormatStyle Extension

extension FormatStyle {
    /// Access date formatting configurations through FormatStyle
    static var dateFormat: DateFormat.Type { DateFormat.self }
}

// MARK: - Date Formats

extension DateFormat {
    /// Date-only formats
    enum Date {
        /// Abbreviated month and day
        /// en-US: __Jun 5__
        /// zh-CN: __6月5日__
        static var monthDay: Foundation.Date.FormatStyle {
            .dateTime.month(.abbreviated).day()
        }
        
        /// Abbreviated month, day, and year
        /// en-US: __Jun 5, 2024__
        /// zh-CN: __2024年6月5日__
        static var monthDayYear: Foundation.Date.FormatStyle {
            .dateTime.month(.abbreviated).day().year()
        }
        
        /// Abbreviated month, zero-padded day, and year
        /// en-US: __Jun 05, 2024__
        /// zh-CN: __2024年6月05日__
        static var monthDayYearPadded: Foundation.Date.FormatStyle {
            .dateTime.month(.abbreviated).day(.twoDigits).year()
        }
        
        /// Abbreviated weekday, month, and day
        /// en-US: __Thu, Dec 12__
        /// zh-CN: __12月12日 周四__
        static var weekdayMonthDay: Foundation.Date.FormatStyle {
            .dateTime.weekday(.abbreviated).month(.abbreviated).day()
        }
    }
    
    static var date: Date.Type { Date.self }
}

// MARK: - Time Formats

extension DateFormat {
    /// Time-only formats
    enum Time {
        /// Locale-adaptive hour and minute format
        /// en-US: __3:00 PM__ or __15:00__
        /// Chinese: __下午3:00__ or __15:00__
        static var hourMinute: Foundation.Date.FormatStyle {
            .dateTime.hour(.defaultDigits(amPM: .abbreviated)).minute()
        }
    }
    
    static var time: Time.Type { Time.self }
}

// MARK: - DateTime Formats

extension DateFormat {
    /// Combined date and time formats
    enum DateTime {
        /// "MMM d, h:mm a" (e.g., "Jun 5, 3:00 PM")
        static var monthDayTime: Foundation.Date.FormatStyle {
            .dateTime.month(.abbreviated).day().hour(.defaultDigits(amPM: .abbreviated)).minute()
        }
    }
    
    static var dateTime: DateTime.Type { DateTime.self }
}
    
// MARK: - Relative Formats

extension DateFormat {
    /// Relative date formats (e.g., "yesterday", "2 days ago")
    enum Relative {
        /// Relative date format with named style
        /// en-US: __yesterday__, __tomorrow__, __now__
        /// zh-CN: __昨天__, __明天__, __现在__
        static var named: Foundation.Date.RelativeFormatStyle {
            .relative(presentation: .named)
        }

        /// Relative date format with numeric style
        /// en-US: __2 days ago__, __in 3 hours__
        /// zh-CN: __2天前__, __3小时后__
        static var numeric: Foundation.Date.RelativeFormatStyle {
            .relative(presentation: .numeric)
        }
    }

    static var relative: Relative.Type { Relative.self }

}

// MARK: - Interval Formats

extension DateFormat {
    /// Date interval formats
    enum Interval {
        /// Month (abbreviated) and day interval
        /// en-US: __Jun 5 - 8__ or __Jun 5 - Jul 2__
        /// zh-CN: __6月5日-8日__ or __6月5日-7月2日__
        static var monthDay: Foundation.Date.IntervalFormatStyle {
            .interval.month(.abbreviated).day()
        }

        /// Month (abbreviated), day and year interval
        /// en-US: __Jun 5 - 8, 2024__ or __Dec 30, 2024 - Jan 2, 2025__
        /// zh-CN: __6月5日-8日, 2024年__ or __2024年12月30日-2025年1月2日__
        static var monthDayYear: Foundation.Date.IntervalFormatStyle {
            .interval.month(.abbreviated).day().year()
        }
    }

    static var interval: Interval.Type { Interval.self }
}


import SwiftUI

#Preview {

    let testDate = Calendar.current.date(from: DateComponents(year: 2024, month: 12, day: 12, hour: 15, minute: 30))!
    let endDate = Calendar.current.date(from: DateComponents(year: 2024, month: 12, day: 15, hour: 11, minute: 0))!
    let endDateNextMonth = Calendar.current.date(from: DateComponents(year: 2025, month: 1, day: 2, hour: 11, minute: 0))!
    let endDateNextYear = Calendar.current.date(from: DateComponents(year: 2025, month: 1, day: 5, hour: 11, minute: 0))!

    List {
        Section("Date Formats") {
            VStack(alignment: .leading) {
                Text("monthDay:")
                Text(testDate, format: DateFormat.date.monthDay)
            }
            .onAppear {
                let asdf = testDate.formatted(UXLFormatStyle.dateTime)
            }

            VStack(alignment: .leading) {
                Text("monthDayYear:")
                Text(testDate, format: DateFormat.date.monthDayYear)
            }

            VStack(alignment: .leading) {
                Text("weekdayMonthDay:")
                Text(testDate, format: DateFormat.date.weekdayMonthDay)
            }
        }

        Section("Time Formats") {
            VStack(alignment: .leading) {
                Text("hourMinute:")
                Text(testDate, format: DateFormat.time.hourMinute)
            }
        }

        Section("DateTime Formats") {
            VStack(alignment: .leading) {
                Text("monthDayTime:")
                Text(testDate, format: DateFormat.dateTime.monthDayTime)
            }
        }

        Section("Date Interval Formats") {
            VStack(alignment: .leading) {
                Text("monthDay (same month):")
                Text(testDate..<endDate, format: DateFormat.interval.monthDay)
            }
            
            VStack(alignment: .leading) {
                Text("monthDay (different month):")
                Text(testDate..<endDateNextMonth, format: DateFormat.interval.monthDay)
            }
            
            VStack(alignment: .leading) {
                Text("monthDayYear (same year):")
                Text(testDate..<endDate, format: DateFormat.interval.monthDayYear)
            }
            
            VStack(alignment: .leading) {
                Text("monthDayYear (different year):")
                Text(testDate..<endDateNextYear, format: DateFormat.interval.monthDayYear)
            }
        }
    }
    .previewLocale(Locale.current.identifier, showControl: true)

}

//struct DateFormatPreview: View {
//    let testDate = Calendar.current.date(from: DateComponents(year: 2024, month: 12, day: 12, hour: 15, minute: 30))!
//    
//    var body: some View {
//        List {
//            Section("Date Formats") {
//                VStack(alignment: .leading) {
//                    Text("monthDay:")
//                    Text(testDate, format: DateFormat.date.monthDay)
//                }
//                
//                VStack(alignment: .leading) {
//                    Text("monthDayYear:")
//                    Text(testDate, format: DateFormat.date.monthDayYear)
//                }
//                
//                VStack(alignment: .leading) {
//                    Text("weekdayMonthDay:")
//                    Text(testDate, format: DateFormat.date.weekdayMonthDay)
//                }
//            }
//            
//            Section("Time Formats") {
//                VStack(alignment: .leading) {
//                    Text("hourMinute:")
//                    Text(testDate, format: DateFormat.time.hourMinute)
//                }
//            }
//            
//            Section("DateTime Formats") {
//                VStack(alignment: .leading) {
//                    Text("monthDayTime:")
//                    Text(testDate, format: DateFormat.dateTime.monthDayTime)
//                }
//            }
//        }
////        .environment(\.locale, Locale(identifier: "en_US"))
//    }
//}

//struct DateFormatPreviewChinese: View {
//    let testDate = Calendar.current.date(from: DateComponents(year: 2024, month: 12, day: 12, hour: 15, minute: 30))!
//    
//    var body: some View {
//        List {
//            Section("Date Formats (Chinese)") {
//                VStack(alignment: .leading) {
//                    Text("monthDay:")
//                    Text(testDate, format: DateFormat.date.monthDay)
//                }
//                
//                VStack(alignment: .leading) {
//                    Text("monthDayYear:")
//                    Text(testDate, format: DateFormat.date.monthDayYear)
//                }
//                
//                VStack(alignment: .leading) {
//                    Text("weekdayMonthDay:")
//                    Text(testDate, format: DateFormat.date.weekdayMonthDay)
//                }
//            }
//            
//            Section("Time Formats (Chinese)") {
//                VStack(alignment: .leading) {
//                    Text("hourMinute:")
//                    Text(testDate, format: DateFormat.time.hourMinute)
//                }
//            }
//            
//            Section("DateTime Formats (Chinese)") {
//                VStack(alignment: .leading) {
//                    Text("monthDayTime:")
//                    Text(testDate, format: DateFormat.dateTime.monthDayTime)
//                }
//            }
//        }
//        .environment(\.locale, Locale(identifier: "zh_CN"))
//    }
//}

//#Preview("Date Formats - English") {
//    DateFormatPreview()
//        .previewLocale("en_US", showControl: true)
//}

//#Preview("Date Formats - Chinese") {
//    DateFormatPreviewChinese()
//}
