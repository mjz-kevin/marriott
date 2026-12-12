//
//  Price.swift
//  CommonUI
//
//  Created by Paul Kim on 3/24/25.
//

import SwiftUI
import Foundation

/// A structure for managing and formatting cash values.
///
/// `Price` provides a standardized way to handle monetary values with their associated
/// currency codes, supporting localized formatting and presentation styles.
///
/// Uses `Decimal` under the hood for base-10 precision, removing floating-point rounding errors.
///
/// Supports arithmetic operations. Arithmetic is only valid between instances with matching currency codes.
public struct Price: Sendable {

    public enum ValueType: Sendable, Equatable, Hashable {
        case currency(String)
        case points
    }

    public let amount: Decimal

    /// The value type (currency with code or points)
    public let valueType: ValueType

    /// The currency code (e.g., "USD", "CNY", "EUR") - nil for points
    public var currencyCode: String? {
        if case .currency(let code) = valueType {
            return code
        }
        return nil
    }
    
    /// Creates a currency instance with the specified amount and currency code.
    ///
    /// - Parameters:
    ///   - amount: The decimal value of the currency amount.
    ///   - currencyCode: The currency code to use.
    public init(amount: Decimal, currencyCode: String) {
        self.amount = amount
        self.valueType = .currency(currencyCode)
    }

    /// Creates a points instance with the specified amount.
    ///
    /// - Parameter points: The number of loyalty points.
    public init(points: Int) {
        self.amount = Decimal(points)
        self.valueType = .points
    }
    
    /// Creates a currency instance by parsing a string representation of a monetary value.
    ///
    /// - Parameters:
    ///   - string: A string representing the monetary value.
    ///   - currencyCode: The currency code to use for parsing.
    /// - Throws: An error if the string cannot be parsed as a currency value.
    public init(string: String, currencyCode: String) throws {
        self.amount = try Decimal(string, format: .currency(code: currencyCode))
        self.valueType = .currency(currencyCode)
    }
    
    /// Returns a formatted string representation of the value (currency or points).
    ///
    /// - Parameters:
    ///   - locale: The locale to use for formatting. Defaults to the user's current locale.
    ///   - presentation: The style to use for presenting the currency. Defaults to `.standard`. Ignored for points.
    ///   - roundingRule: The rounding rule to apply. Defaults to `.toNearestOrAwayFromZero`. Ignored for points.
    ///   - roundingIncrement: Optional increment to round to. Defaults to `nil`. Ignored for points.
    /// - Returns: A formatted string according to the specified parameters.
    public func formatted(
        locale: Locale = .current,
        presentation: CurrencyFormatStyleConfiguration.Presentation = .standard,
        roundingRule: FloatingPointRoundingRule = .toNearestOrAwayFromZero,
        roundingIncrement: Int? = nil
    ) -> String {
        switch valueType {
        case .currency(let code):
            return amount.formatted(
                .currency(
                    code: code,
                    locale: locale,
                    presentation: presentation,
                    roundingRule: roundingRule,
                    roundingIncrement: roundingIncrement
                )
            )
        case .points:
            let formattedNumber = Int(truncating: NSDecimalNumber(decimal: amount)).formatted(
                .number
                    .locale(locale)
                    .grouping(.automatic)
            )
            return "\(formattedNumber)"
        }
    }
    
    public func pointsFormatted(style: NumberFormatStyleConfiguration.Notation = .compactName, locale: Locale) -> String? {
        guard case .points = valueType else { return nil }
        
        return amount.formatted(.number.notation(style).locale(locale))
    }
    
}

extension Price: CustomStringConvertible {
    
    public var description: String {
        formatted()
    }
    
}

// MARK: - FormatStyle

/// A format style for Decimal values that formats them as currency.
public struct DecimalCurrencyFormatStyle: FormatStyle {
    public let currencyCode: String
    public let locale: Locale
    public let presentation: CurrencyFormatStyleConfiguration.Presentation
    public let roundingRule: FloatingPointRoundingRule
    public let roundingIncrement: Int?
    
    public func format(_ value: Decimal) -> String {
        Decimal.FormatStyle.Currency(code: currencyCode, locale: locale)
            .presentation(presentation)
            .rounded(rule: roundingRule, increment: roundingIncrement)
            .format(value)
    }
    
    public func locale(_ locale: Locale) -> DecimalCurrencyFormatStyle {
        DecimalCurrencyFormatStyle(currencyCode: currencyCode, locale: locale, presentation: presentation, roundingRule: roundingRule, roundingIncrement: roundingIncrement)
    }
    
}

/// A format style for floating-point values that formats them as currency.
public struct FloatingPointCurrencyFormatStyle<Value: BinaryFloatingPoint>: FormatStyle {
    public let currencyCode: String
    public let locale: Locale
    public let presentation: CurrencyFormatStyleConfiguration.Presentation
    public let roundingRule: FloatingPointRoundingRule
    public let roundingIncrement: Double?
    
    public init(currencyCode: String, locale: Locale, presentation: CurrencyFormatStyleConfiguration.Presentation, roundingRule: FloatingPointRoundingRule, roundingIncrement: Double?) {
        self.currencyCode = currencyCode
        self.locale = locale
        self.presentation = presentation
        self.roundingRule = roundingRule
        self.roundingIncrement = roundingIncrement
    }
    
    public func format(_ value: Value) -> String {
        FloatingPointFormatStyle<Value>.Currency(code: currencyCode, locale: locale)
            .presentation(presentation)
            .rounded(rule: roundingRule, increment: roundingIncrement)
            .format(value)
    }
    
    public func locale(_ locale: Locale) -> FloatingPointCurrencyFormatStyle {
        FloatingPointCurrencyFormatStyle(currencyCode: currencyCode, locale: locale, presentation: presentation, roundingRule: roundingRule, roundingIncrement: roundingIncrement)
    }
    
}

/// A format style for integer values that formats them as currency.
public struct IntegerCurrencyFormatStyle<Value: BinaryInteger>: FormatStyle {
    public let currencyCode: String
    public let locale: Locale
    public let presentation: CurrencyFormatStyleConfiguration.Presentation
    public let roundingRule: FloatingPointRoundingRule
    public let roundingIncrement: Int?
    
    public init(currencyCode: String, locale: Locale, presentation: CurrencyFormatStyleConfiguration.Presentation, roundingRule: FloatingPointRoundingRule, roundingIncrement: Int?) {
        self.currencyCode = currencyCode
        self.locale = locale
        self.presentation = presentation
        self.roundingRule = roundingRule
        self.roundingIncrement = roundingIncrement
    }
    
    public func format(_ value: Value) -> String {
        IntegerFormatStyle<Value>.Currency(code: currencyCode, locale: locale)
            .presentation(presentation)
            .rounded(rule: roundingRule, increment: roundingIncrement)
            .format(value)
    }
    
    public func locale(_ locale: Locale) -> IntegerCurrencyFormatStyle {
        IntegerCurrencyFormatStyle(currencyCode: currencyCode, locale: locale, presentation: presentation, roundingRule: roundingRule, roundingIncrement: roundingIncrement)
    }
    
}


extension FormatStyle where Self == DecimalCurrencyFormatStyle {
    public static func currency(
        code: String,
        locale: Locale = .current,
        presentation: CurrencyFormatStyleConfiguration.Presentation = .standard,
        roundingRule: FloatingPointRoundingRule = .toNearestOrAwayFromZero,
        roundingIncrement: Int? = nil
    ) -> DecimalCurrencyFormatStyle {
        DecimalCurrencyFormatStyle(
            currencyCode: code,
            locale: locale,
            presentation: presentation,
            roundingRule: roundingRule,
            roundingIncrement: roundingIncrement
        )
    }
}

extension FormatStyle where Self == FloatingPointCurrencyFormatStyle<Double> {
    public static func currency(
        code: String,
        locale: Locale = .current,
        presentation: CurrencyFormatStyleConfiguration.Presentation = .standard,
        roundingRule: FloatingPointRoundingRule = .toNearestOrAwayFromZero,
        roundingIncrement: Double? = nil
    ) -> FloatingPointCurrencyFormatStyle<Double> {
        FloatingPointCurrencyFormatStyle(
            currencyCode: code,
            locale: locale,
            presentation: presentation,
            roundingRule: roundingRule,
            roundingIncrement: roundingIncrement
        )
    }
}

extension FormatStyle where Self == FloatingPointCurrencyFormatStyle<Float> {
    public static func currency(
        code: String,
        locale: Locale = .current,
        presentation: CurrencyFormatStyleConfiguration.Presentation = .standard,
        roundingRule: FloatingPointRoundingRule = .toNearestOrAwayFromZero,
        roundingIncrement: Double? = nil
    ) -> FloatingPointCurrencyFormatStyle<Float> {
        FloatingPointCurrencyFormatStyle(
            currencyCode: code,
            locale: locale,
            presentation: presentation,
            roundingRule: roundingRule,
            roundingIncrement: roundingIncrement
        )
    }
}

extension FormatStyle where Self == IntegerCurrencyFormatStyle<Int> {
    public static func currency(
        code: String,
        locale: Locale = .current,
        presentation: CurrencyFormatStyleConfiguration.Presentation = .standard,
        roundingRule: FloatingPointRoundingRule = .toNearestOrAwayFromZero,
        roundingIncrement: Int? = nil
    ) -> IntegerCurrencyFormatStyle<Int> {
        IntegerCurrencyFormatStyle(
            currencyCode: code,
            locale: locale,
            presentation: presentation,
            roundingRule: roundingRule,
            roundingIncrement: roundingIncrement
        )
    }
}


// MARK: - Arithmetic

extension Price {

    public enum ArithmeticError: Error {
        case valueTypeMismatch
        case divisionByZero
    }

    /// Addition
    public static func + (lhs: Price, rhs: Price) throws -> Price {
        guard lhs.valueType == rhs.valueType else {
            throw ArithmeticError.valueTypeMismatch
        }
        let result = lhs.amount + rhs.amount
        switch lhs.valueType {
        case .currency(let code):
            return Price(amount: result, currencyCode: code)
        case .points:
            return Price(points: NSDecimalNumber(decimal: result).intValue)
        }
    }

    /// Subtraction
    public static func - (lhs: Price, rhs: Price) throws -> Price {
        guard lhs.valueType == rhs.valueType else {
            throw ArithmeticError.valueTypeMismatch
        }
        let result = lhs.amount - rhs.amount
        switch lhs.valueType {
        case .currency(let code):
            return Price(amount: result, currencyCode: code)
        case .points:
            return Price(points: NSDecimalNumber(decimal: result).intValue)
        }
    }
    
    /// Multiplication by scalar
    public static func * (lhs: Price, rhs: some BinaryFloatingPoint) -> Price {
        let result = lhs.amount * Decimal(Double(rhs))
        switch lhs.valueType {
        case .currency(let code):
            return Price(amount: result, currencyCode: code)
        case .points:
            return Price(points: NSDecimalNumber(decimal: result).intValue)
        }
    }

    public static func * (lhs: Price, rhs: some BinaryInteger) -> Price {
        let result = lhs.amount * Decimal(Double(rhs))
        switch lhs.valueType {
        case .currency(let code):
            return Price(amount: result, currencyCode: code)
        case .points:
            return Price(points: NSDecimalNumber(decimal: result).intValue)
        }
    }

    public static func * (lhs: Price, rhs: Decimal) -> Price {
        let result = lhs.amount * rhs
        switch lhs.valueType {
        case .currency(let code):
            return Price(amount: result, currencyCode: code)
        case .points:
            return Price(points: NSDecimalNumber(decimal: result).intValue)
        }
    }

    /// Division by scalar
    public static func / (lhs: Price, rhs: Decimal) throws -> Price {
        guard rhs != 0 else {
            throw ArithmeticError.divisionByZero
        }
        let result = lhs.amount / rhs
        switch lhs.valueType {
        case .currency(let code):
            return Price(amount: result, currencyCode: code)
        case .points:
            return Price(points: NSDecimalNumber(decimal: result).intValue)
        }
    }
}

extension Price: Equatable, Hashable {}


#Preview {
    
    @Previewable @State var amount: Decimal = 1234.567
    @Previewable @State var currencyLocale: Locale = Locale(identifier: "en_US")
    @Previewable @State var displayLocale: Locale = Locale(identifier: "en_US")
    @Previewable @State var presentation = CurrencyFormatStyleConfiguration.Presentation.standard
    @Previewable @State var roundingRule = FloatingPointRoundingRule.toNearestOrAwayFromZero
    @Previewable @State var roundingIncrement: Int? = nil
    
    let locales: [Locale] = [
        Locale(identifier: "en_US"),
        Locale(identifier: "zh_CN"),
        Locale(identifier: "fr_FR"),
        Locale(identifier: "ja_JP"),
        Locale(identifier: "en_GB"),
        Locale(identifier: "ar_SA")
    ]
    
    var price: Price? {
        guard let currencyCode = currencyLocale.currency?.identifier else { return nil }
        return Price(amount: amount, currencyCode: currencyCode)
    }
    
    VStack(spacing: 16) {
        Form {
            Section("Currency Input") {
                LabeledContent("Amount") {
                    TextField("", value: $amount, format: .number)
                        .multilineTextAlignment(.trailing)
                }
                
                Picker("Currency Code", selection: $currencyLocale) {
                    ForEach(locales, id: \.self) { locale in
                        Text(locale.currency!.identifier)
                            .tag(locale)
                    }
                }
                .pickerStyle(.menu)
            }
            
            Section("Formatting Options") {
                Picker("Locale", selection: $displayLocale) {
                    ForEach(locales, id: \.self) { locale in
                        Text(locale.identifier)
                            .tag(locale)
                    }
                }
                .pickerStyle(.menu)
                
                Picker("Presentation Style", selection: $presentation) {
                    Text("standard")
                        .tag(CurrencyFormatStyleConfiguration.Presentation.standard)
                    Text("narrow")
                        .tag(CurrencyFormatStyleConfiguration.Presentation.narrow)
                    Text("isoCode")
                        .tag(CurrencyFormatStyleConfiguration.Presentation.isoCode)
                    Text("fullName")
                        .tag(CurrencyFormatStyleConfiguration.Presentation.fullName)
                }
                .pickerStyle(.menu)
                
                Picker("Rounding Rule", selection: $roundingRule) {
                    Text("toNearestOrAwayFromZero").tag(FloatingPointRoundingRule.toNearestOrAwayFromZero)
                    Text("toNearestOrEven").tag(FloatingPointRoundingRule.toNearestOrEven)
                    Text("awayFromZero").tag(FloatingPointRoundingRule.awayFromZero)
                    Text("up").tag(FloatingPointRoundingRule.up)
                    Text("down").tag(FloatingPointRoundingRule.down)
                }
                .pickerStyle(.menu)
                
                LabeledContent("Rounding Increment") {
                    TextField("", value: $roundingIncrement, format: .number)
                        .multilineTextAlignment(.trailing)
                }
            }
            
            Section("Formatted Price") {
                // Using formatted
                if let price {
                    Text(price.formatted(
                        locale: displayLocale,
                        presentation: presentation,
                        roundingRule: roundingRule,
                        roundingIncrement: roundingIncrement
                    ))
                }
                
                // Using natively supported Text formatStyle
                if let currencyCode = currencyLocale.currency?.identifier {
                    Text(amount, format: .currency(
                        code: currencyCode,
                        locale: displayLocale,
                        presentation: presentation,
                        roundingRule: roundingRule,
                        roundingIncrement: roundingIncrement)
                    )
                }
            }
        }
    }
    .environment(\.locale, displayLocale)

}


import Playgrounds

#Playground {
    let price = Price(points: 35_200)
    let lowPrice = Price(points: 1_900)
    let highPrice = Price(points: 1_232_000)
    
    _ = price.pointsFormatted(locale: .current)
    _ = lowPrice.pointsFormatted(locale: .current)
    _ = highPrice.pointsFormatted(style: .automatic, locale: .current)
}
