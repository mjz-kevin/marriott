//
//  ExchangeableCurrency.swift
//  CommonData
//
//  Created by Nobel on 2026/2/4.
//

import Foundation

public struct ExchangeableCurrency: Hashable, Sendable {
    public let code: String
    
    public init(code: String) {
        self.code = code
    }
}

extension ExchangeableCurrency {
    public var symbol: String {
        switch code {
        case "AUD", "CAD", "HKD", "MXN", "NZD", "SGD", "USD":
            return "$"
        case "CNY", "JPY":
            return "¥"
        case "DKK", "ISK", "NOK", "SEK":
            return "Kr"
        case "EUR":
            return "€"
        case "GBP":
            return "£"
        case "IDR":
            return "Rp"
        case "ILS":
            return "₪"
        case "INR":
            return "₹"
        case "KRW":
            return "₩"
        case "MYR":
            return "RM"
        case "PHP":
            return "₱"
        case "RUB":
            return "₽"
        case "THB":
            return "฿"
        case "TWD":
            return "NT$"
        case "VND":
            return "₫"
        case "ZAR":
            return "R"
        default:
            return ""
        }
    }
}

extension ExchangeableCurrency {
    public static let aud = Self.init(code: "AUD")
    public static let cad = Self.init(code: "CAD")
    public static let cny = Self.init(code: "CNY")
    public static let eur = Self.init(code: "EUR")
    public static let gbp = Self.init(code: "GBP")
    public static let hkd = Self.init(code: "HKD")
    public static let idr = Self.init(code: "IDR")
    public static let ils = Self.init(code: "ILS")
    public static let jpy = Self.init(code: "JPY")
    public static let krw = Self.init(code: "KRW")
    public static let mxn = Self.init(code: "MXN")
    public static let rub = Self.init(code: "RUB")
    public static let usd = Self.init(code: "USD")
    public static let zar = Self.init(code: "ZAR")
    
    public static let Display: [Self] =  [
        .usd,
        .aud,
        .cad,
        .cny,
        .eur,
        .gbp,
        .hkd,
        .idr,
        .ils,
        .jpy,
        .krw,
        .mxn,
        .rub,
        .zar
    ]
}
