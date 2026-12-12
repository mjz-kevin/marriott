//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 7/24/25.
//

import SwiftUI
import CommonUI

struct DatePickerView: View {
    @Environment(\.dismiss) var dismiss
    @Binding var selectedDay: Int
    @Binding var selectedMonth: Int
    @Binding var selectedYear: Int
    var showYear: Bool = false

    let months: [String] = Calendar.current.shortMonthSymbols

    private var daysInMonth: [Int] {
        let calendar = Calendar.current
        var components = DateComponents(year: selectedYear, month: selectedMonth) // use leap year
        components.day = 1

        if let date = calendar.date(from: components),
           let range = calendar.range(of: .day, in: .month, for: date) {
            return Array(range)
        }

        return Array(1...31)
    }
    
    init(selectedDay: Binding<Int>, selectedMonth: Binding<Int>, selectedYear: Binding<Int>? = nil) {
        self._selectedDay = selectedDay
        self._selectedMonth = selectedMonth
        if let selectedYear {
            self._selectedYear = selectedYear
            showYear = true
        } else {
            self._selectedYear = .constant(2024)
        }
    }

    var body: some View {
        VStack(spacing: 0) {
            HStack(spacing: 0) {
                Spacer()
                Button(action: {
                    dismiss()
                }, label: {
                    Text(Localizable.done)
                        .textStyle(.buttonLarge)
                })
                .buttonStyle(.plain)
                .frame(alignment: .trailing)
                .padding(.top, with: .spaceMedium)
                .accessibilityIdentifier("pickerDoneButton")
            }
            HStack {
                // Month Picker
                Picker(String(localized: Localizable.month), selection: $selectedMonth) {
                    ForEach(1...12, id: \.self) { month in
                        Text(months[month - 1]).tag(month)
                            .accessibilityIdentifier("monthPickerText")
                    }
                }
                .pickerStyle(WheelPickerStyle())
                .frame(width: 150)
                .accessibilityIdentifier("monthPicker")
                
                // Day Picker
                Picker(String(localized: Localizable.day), selection: $selectedDay) {
                    ForEach(daysInMonth, id: \.self) { day in
                        Text("\(day)\(Localizable.day)").tag(day)
                            .accessibilityIdentifier("dayPickerText")
                    }
                }
                .pickerStyle(WheelPickerStyle())
                .frame(width: 80)
                .accessibilityIdentifier("dayPicker")
                
                // Year Picker
                if showYear {
                    Picker(String(localized: Localizable.year), selection: $selectedYear) {
                        ForEach(Array(1900...2100), id: \.self) { year in
                            Text(String(year)).tag(year)
                                .accessibilityIdentifier("yearPickerText")
                        }
                    }
                    .pickerStyle(WheelPickerStyle())
                    .frame(width: 80)
                    .accessibilityIdentifier("yearPicker")
                }
            }
        }
        .onChange(of: selectedMonth) { _, _ in
            if !daysInMonth.contains(selectedDay) {
                selectedDay = daysInMonth.last ?? 1
            }
        }
        .appMargin()
    }
    
    struct Localizable {
        static var month: LocalizedStringResource {
            .init(
                "date_and_month_picker_month",
                defaultValue: "Month",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Date and Month Picker - Month"
            )
        }
        
        static var day: LocalizedStringResource {
            .init(
                "date_and_month_picker_day",
                defaultValue: "Day",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Date and Month Picker - Day"
            )
        }
        
        static var year: LocalizedStringResource {
            .init(
                "date_and_month_picker_year",
                defaultValue: "Year",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Date and Month Picker - Year"
            )
        }
        
        static var done: LocalizedStringResource {
            .init(
                "date_and_month_picker_done",
                defaultValue: "Done",
                table: "Personal Info",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Date and Month Picker - Done"
            )
        }
    }
}

#Preview {
    @Previewable @State var selectedMonth = Calendar.current.component(.month, from: Date())
    @Previewable @State var selectedDay = Calendar.current.component(.day, from: Date())
    
    DatePickerView(selectedDay: $selectedDay, selectedMonth: $selectedMonth)
}
