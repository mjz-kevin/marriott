//
//  CurrencySelection.swift
//  CommonData
//
//  Created by Nobel on 2026/2/4.
//

import Foundation

public enum CurrencySelection: Identifiable, Hashable, Sendable {
    case hotelCurrency
    case specified(ExchangeableCurrency)
    
    public static let hotelCurrencyId = "hotelCurrency"
    
    public init(id: String) {
        self =
        if id == CurrencySelection.hotelCurrencyId {
            .hotelCurrency
        } else {
            .specified(ExchangeableCurrency(code: id))
        }
    }
    
    public var id: String {
        switch self {
        case .hotelCurrency:
            CurrencySelection.hotelCurrencyId
        case .specified(let exchangeableCurrency):
            exchangeableCurrency.code
        }
    }
}
