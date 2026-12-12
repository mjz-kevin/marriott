//
//  CurrencyExchanger.swift
//  CommonData
//
//  Created by Nobel on 2026/1/29.
//

import Foundation
import Common
import UXL

public actor CurrencyExchanger {
    public enum CurrencyExchangerError: Error {
        case currencyUnavaliable
    }
    
    let service: CurrencyService
    private var currencies: [ExchangeableCurrency: Decimal] = [:]
    
    public init(fetcher: FetcherAsync) {
        self.service = CurrencyService(fetcher: fetcher)
        Task {
            try await fetchRates()
        }
    }
    
    public func fetchRates() async throws {
        if currencies.isEmpty {
            let currencies = try await service.fetchExchangeRates()
            self.currencies = currencies
        }
    }
    
    public func exchange(from amount: Decimal, currency: String, to targetCurrency: String) async throws -> Decimal {
        try await fetchRates()
        guard currency != targetCurrency else { return amount }
        let currency = ExchangeableCurrency(code: currency)
        let targetCurrency = ExchangeableCurrency(code: targetCurrency)
        if let fromRate = currencies[currency],
           let toRate = currencies[targetCurrency] {
            return toRate / fromRate * amount
        }
        throw CurrencyExchangerError.currencyUnavaliable
    }
    
    public func canExchange(currency: String) -> Bool {
        currencies.map(\.key.code).contains(currency)
    }
}
