//
//  MonetaryAmountFormatStyle.swift
//  MarriottTrips
//
//  Created by Paul Kim on 1/14/25.
//

import Foundation
import SwiftUI

struct MonetaryAmountFormatStyle: FormatStyle {

    typealias FormatInput = MonetaryAmount
    typealias FormatOutput = String
    typealias Currency = Decimal.FormatStyle.Currency
    typealias Presentation = Decimal.FormatStyle.Currency.Configuration.Presentation
    typealias Notation = NumberFormatStyleConfiguration.Notation
    typealias Precision = NumberFormatStyleConfiguration.Precision
    typealias Grouping = NumberFormatStyleConfiguration.Grouping

    var locale: Locale = .current
    var presentation: Presentation = .standard
    var notation: Notation = .automatic
    var grouping: Grouping = .automatic
    var roundingRule: FloatingPointRoundingRule = .toNearestOrAwayFromZero
    var roundingIncrement: Int? = nil
//    var fractionLength: Int? = nil
    var precision: Precision? = nil

    func format(_ value: MonetaryAmount) -> String {
        Currency(code: value.currencyCode)
            .locale(locale)
            .presentation(presentation)
            .rounded(rule: roundingRule, increment: roundingIncrement)
            .notation(notation)
            .grouping(grouping)
//            .precision(.fractionLength(
//                max(0, min(fractionLength ?? value.decimalPlaces, value.decimalPlaces))
//            ))
            .precision(precision ?? .fractionLength(value.decimalPlaces))
//            .precision(.integerLength(2))
            .format(value.majorUnits)
    }

    func locale(_ locale: Locale) -> MonetaryAmountFormatStyle {
        var style = self
        style.locale = locale
        return style
    }

    func presentation(_ presentation: Presentation) -> MonetaryAmountFormatStyle {
        var style = self
        style.presentation = presentation
        return style
    }

    func notation(_ notation: Notation) -> MonetaryAmountFormatStyle {
        var style = self
        style.notation = notation
        return style
    }

    func grouping(_ grouping: Grouping) -> MonetaryAmountFormatStyle {
        var style = self
        style.grouping = grouping
        return style
    }
    
    func precision(_ precision: Precision?) -> MonetaryAmountFormatStyle {
        var style = self
        style.precision = precision
        return style
    }
    
//    func fractionLength(_ length: Int?) -> MonetaryAmountFormatStyle {
//        var style = self
//        style.fractionLength = length
//        return style
//    }

    func rounded(rule: FloatingPointRoundingRule = .toNearestOrEven, increment: Int? = nil) -> MonetaryAmountFormatStyle {
        var style = self
        style.roundingRule = rule
        style.roundingIncrement = increment
        return style
    }

}

extension MonetaryAmountFormatStyle {
    
    /// Standard format with minor units (e.g., "$1,234.56")
    var standard: MonetaryAmountFormatStyle {
        self.presentation(.narrow)
    }

    /// Major units only, no fractional part (e.g., "$1,234")
    var majorUnits: MonetaryAmountFormatStyle {
        self.standard.precision(.fractionLength(0))
    }

    /// Abbreviated for large amounts (e.g., "$1.2K", "$1.2M")
    var abbreviated: MonetaryAmountFormatStyle {
        self.standard.notation(.compactName)
    }

    /// With ISO currency code (e.g., "USD 1,234.56")
    var isoCode: MonetaryAmountFormatStyle {
        self.presentation(.isoCode)
    }

    /// No thousands separator (e.g., "$1234.56")
    var ungrouped: MonetaryAmountFormatStyle {
        self.grouping(.never)
    }

    /// Major units with no separator (e.g., "$1234")
    var ungroupedMajor: MonetaryAmountFormatStyle {
        self.grouping(.never).rounded(increment: 100)
    }

    /// Rounded to specific minor unit increment
    /// - Parameter minorUnits: The increment in minor units (e.g., 100 for dollars, 500 for $5)
    func rounded(to minorUnits: Int) -> MonetaryAmountFormatStyle {
        self.rounded(increment: minorUnits)
    }
}

extension MonetaryAmount {
    func formatted<F: FormatStyle>(_ style: F) -> F.FormatOutput where F.FormatInput == MonetaryAmount {
        style.format(self)
    }
}

extension FormatStyle where Self == MonetaryAmountFormatStyle {
    static var monetaryAmount: MonetaryAmountFormatStyle { MonetaryAmountFormatStyle() }
}

#Preview("MonetaryAmount Formatting") {
    @Previewable @State var selectedLocale = "en_US"

    let locales = ["en_US", "zh_CN", "fr_FR"]

    VStack {
        Picker("Locale", selection: $selectedLocale) {
            ForEach(locales, id: \.self) { locale in
                Text(locale).tag(locale)
            }
        }
        .pickerStyle(.segmented)
        .padding()

        List {
            let usdAmount = MonetaryAmount(minorUnits: 115560, decimalPlaces: 2, currencyCode: "USD")
            let cnyAmount = MonetaryAmount(minorUnits: 12345, decimalPlaces: 0, currencyCode: "CNY")
            let eurAmount = MonetaryAmount(minorUnits: 89999, decimalPlaces: 2, currencyCode: "EUR")
            let largeUsdAmount = MonetaryAmount(minorUnits: 123456789, decimalPlaces: 2, currencyCode: "USD")

            let locale = Locale(identifier: selectedLocale)

            Section(".standard") {
                Text(usdAmount, format: .monetaryAmount.standard)
                Text(cnyAmount, format: .monetaryAmount.standard)
                Text(eurAmount, format: .monetaryAmount.standard)
            }
            
            Section(".standard") {
                Text(usdAmount, format: .monetaryAmount.presentation(.fullName))
                Text(cnyAmount, format: .monetaryAmount.presentation(.fullName))
                Text(eurAmount, format: .monetaryAmount.presentation(.fullName))
            }

            Section(".majorUnits") {
                Text(usdAmount, format: .monetaryAmount.majorUnits)
                Text(cnyAmount, format: .monetaryAmount.majorUnits)
                Text(eurAmount, format: .monetaryAmount.majorUnits)
            }

            Section(".abbreviated") {
                Text(largeUsdAmount, format: .monetaryAmount.abbreviated)
                Text(MonetaryAmount(minorUnits: 9999999, decimalPlaces: 2, currencyCode: "USD"),
                     format: .monetaryAmount.abbreviated)
                Text(MonetaryAmount(minorUnits: 123456789000, decimalPlaces: 2, currencyCode: "USD"),
                     format: .monetaryAmount.abbreviated)
            }

            Section(".isoCode") {
                Text(usdAmount, format: .monetaryAmount.isoCode)
                Text(cnyAmount, format: .monetaryAmount.isoCode)
                Text(eurAmount, format: .monetaryAmount.isoCode)
            }

            Section(".ungrouped") {
                Text(usdAmount, format: .monetaryAmount.ungrouped)
                Text(largeUsdAmount, format: .monetaryAmount.ungrouped)
                Text(eurAmount, format: .monetaryAmount.ungrouped)
            }

            Section(".ungroupedMajor") {
                Text(usdAmount, format: .monetaryAmount.ungroupedMajor)
                Text(largeUsdAmount, format: .monetaryAmount.ungroupedMajor)
                Text(eurAmount, format: .monetaryAmount.ungroupedMajor)
            }

            Section(".rounded(to:)") {
                Text(usdAmount, format: .monetaryAmount.rounded(to: 500))  // Nearest $5
                Text(usdAmount, format: .monetaryAmount.rounded(to: 1000)) // Nearest $10
                Text(usdAmount, format: .monetaryAmount.rounded(to: 10000)) // Nearest $100
            }
        }
    }
    .environment(\.locale, Locale(identifier: selectedLocale))
}

/*
/// ISO code presentation (e.g., "USD 1,155.60")
static var isoCode: MonetaryAmountFormatStyle {
    MonetaryAmountFormatStyle().presentation(.isoCode)
}

/// Symbol presentation (e.g., "$1,155.60")
static var symbol: MonetaryAmountFormatStyle {
    MonetaryAmountFormatStyle().presentation(.standard)
}

/// Narrow presentation (e.g., "$1,155.60")
static var narrow: MonetaryAmountFormatStyle {
    MonetaryAmountFormatStyle().presentation(.narrow)
}

/// Compact notation (e.g., "$1.2K")
static var compact: MonetaryAmountFormatStyle {
    MonetaryAmountFormatStyle().notation(.compactName)
}
 */
