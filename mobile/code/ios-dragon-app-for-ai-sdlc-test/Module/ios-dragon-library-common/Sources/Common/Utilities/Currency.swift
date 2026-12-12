//
//  Currency.swift
//  Common
//
//  Created by Nobel on 2025/11/24.
//

import SwiftUI

public enum Currency: String, Identifiable, Sendable {
    
    case afn = "AFN"
    case all = "ALL"
    case ang = "ANG"
    case ars = "ARS"
    case aud = "AUD"
    case awg = "AWG"
    case azn = "AZN"
    case bam = "BAM"
    case bbd = "BBD"
    case bgn = "BGN"
    case bmd = "BMD"
    case bnd = "BND"
    case bob = "BOB"
    case brl = "BRL"
    case bsd = "BSD"
    case bwp = "BWP"
    case bzd = "BZD"
    case cad = "CAD"
    case chf = "CHF"
    case clp = "CLP"
    case cny = "CNY"
    case cop = "COP"
    case crc = "CRC"
    case cup = "CUP"
    case czk = "CZK"
    case dkk = "DKK"
    case dop = "DOP"
    case dzd = "DZD"
    case egp = "EGP"
    case eur = "EUR"
    case fjd = "FJD"
    case fkp = "FKP"
    case gbp = "GBP"
    case ggp = "GGP"
    case ghs = "GHS"
    case gip = "GIP"
    case gtq = "GTQ"
    case gyd = "GYD"
    case hkd = "HKD"
    case hnl = "HNL"
    case hrk = "HRK"
    case huf = "HUF"
    case idr = "IDR"
    case ils = "ILS"
    case inr = "INR"
    case isk = "ISK"
    case jep = "JEP"
    case jmd = "JMD"
    case jpy = "JPY"
    case kgs = "KGS"
    case khr = "KHR"
    case krw = "KRW"
    case kyd = "KYD"
    case kzt = "KZT"
    case lak = "LAK"
    case lbp = "LBP"
    case lkr = "LKR"
    case lrd = "LRD"
    case mkd = "MKD"
    case mnt = "MNT"
    case mur = "MUR"
    case mxn = "MXN"
    case myr = "MYR"
    case mzn = "MZN"
    case nad = "NAD"
    case ngn = "NGN"
    case nio = "NIO"
    case nok = "NOK"
    case npr = "NPR"
    case nzd = "NZD"
    case omr = "OMR"
    case pab = "PAB"
    case pen = "PEN"
    case php = "PHP"
    case pkr = "PKR"
    case pln = "PLN"
    case pyg = "PYG"
    case qar = "QAR"
    case ron = "RON"
    case rsd = "RSD"
    case rub = "RUB"
    case sar = "SAR"
    case sbd = "SBD"
    case scr = "SCR"
    case sek = "SEK"
    case sgd = "SGD"
    case shp = "SHP"
    case sos = "SOS"
    case srd = "SRD"
    case syp = "SYP"
    case thb = "THB"
    case turkishLira = "TRY"
    case ttd = "TTD"
    case twd = "TWD"
    case uah = "UAH"
    case usd = "USD"
    case uyu = "UYU"
    case uzs = "UZS"
    case vnd = "VND"
    case yer = "YER"
    case zar = "ZAR"
    case zwd = "ZWD"
    
    public static var displayedCurrency: [Self] {
        [.usd, .aud, .cad, .cny, .eur, .gbp, .hkd, .idr, .ils, .jpy, .krw, .mxn, .rub, .zar]
    }
    
    public var id: String { rawValue }

    public var symbol: String {
        return switch self {
        case .usd, .aud, .cad, .hkd, .mxn:
            "$"
        case .cny, .jpy:
            "¥"
        case .eur:
            "€"
        case .gbp:
            "£"
        case .idr:
            "Rp"
        case .ils:
            "₪"
        case .krw:
            "₩"
        case .rub:
            "₽"
        case .zar:
            "R"
        case .vnd:
            "₫"
        default:
            ""
        }
    }
}

public struct ExchangeableCurrency: Sendable, Equatable {
    public let currency: Currency?
    public let currencyCode: String
    public let exchangeRate: Double
    
    public init(currency: Currency, exchangeRate: Double) {
        self.currencyCode = currency.rawValue
        self.currency = currency
        self.exchangeRate = exchangeRate
    }
    
    public init(currencyCode: String, exchangeRate: Double) {
        self.currencyCode = currencyCode
        self.currency = Currency(rawValue: currencyCode)
        self.exchangeRate = exchangeRate
    }
}

extension Currency {
    public struct Exchanger: Sendable {
        public var currencies: [ExchangeableCurrency] = []
        
        public init(currencies: [ExchangeableCurrency] = []) {
            self.currencies = currencies
        }
        
        public func exchange(amount: Double, from fromCurrency: Currency, to toCurrency: Currency) -> Double? {
            exchange(amount: amount, fromCode: fromCurrency.rawValue, toCode: toCurrency.rawValue)
        }
        
        public func exchange(amount: Double, fromCode fromCurrency: String, toCode toCurrency: String) -> Double? {
            safeLet(currencies.first(where: { $0.currencyCode == fromCurrency }),
                    currencies.first(where: { $0.currencyCode == toCurrency })) {
                $1.exchangeRate / $0.exchangeRate * amount
            }
        }
        
        public func canExchange(currency: Currency) -> Bool {
            currencies.contains(where: { $0.currency == currency })
        }
        
        public func canExchange(displayedCurrency: DisplayedCurrency) -> Bool {
            if let currency = displayedCurrency.currency {
                currencies.contains(where: { $0.currency == currency })
            } else {
                true
            }
        }
        
        public func canExchange(exchangeableCurrency: ExchangeableCurrency) -> Bool {
            currencies.contains(exchangeableCurrency)
        }
    }
}

public enum DisplayedCurrency: Identifiable, Hashable, CaseIterable {
    case hotel
    case specfic(Currency)
    
    public init?(rawValue: String) {
        if let currency = Currency(rawValue: rawValue) {
            self = .specfic(currency)
        } else if rawValue == "propertyLocal" {
            self = .hotel
        } else {
            return nil
        }
    }
    
    public var id: String {
        switch self {
        case .hotel:
            "hotel"
        case .specfic(let currency):
            currency.rawValue
        }
    }
    
    public var searchCriteriaValue: String? {
        switch self {
        case .hotel:
            nil
        case .specfic(let currency):
            currency.rawValue
        }
    }
    
    public static var allCases: [DisplayedCurrency] {
        [.hotel] + Currency.displayedCurrency.map(DisplayedCurrency.specfic)
    }
    
    public var localized: LocalizedStringResource {
        switch self {
        case .hotel:
                .hotel
        case .specfic:
                .init(stringLiteral: id)
        }
    }
    
    public var currency: Currency? {
        return switch self {
        case .hotel:
            nil
        case .specfic(let currency):
            currency
        }
    }
}
