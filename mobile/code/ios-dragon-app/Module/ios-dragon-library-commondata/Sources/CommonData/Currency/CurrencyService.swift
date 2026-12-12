//
//  CurrencyService.swift
//  CommonData
//
//  Created by Nobel on 2025/11/25.
//

import Foundation
import UXL
import Common

typealias Query = UXLCommonGraph.IOSChinaGetExchangeRatesByDateQuery
typealias ExchangeRates = UXLCommonGraph.IOSChinaGetExchangeRatesByDateQuery.Data.ExchangeRatesByDate


public actor CurrencyService {
    let fetcher: FetcherAsync
    public var exchangeRates: [Common.ExchangeableCurrency] = []
    
    enum CurrencyServiceError: Error {
        case fetchFailed
    }
    
    public init(fetcher: FetcherAsync) {
        self.fetcher = fetcher
    }
    
    // Will sunset when Shop been removed
    public func getExchangeRates() async {
        let query = UXLCommonGraph.IOSChinaGetExchangeRatesByDateQuery(date: .none)
        if let exchangeRates = try? await fetcher.fetch(query: query).data?.exchangeRatesByDate.compactMap({ $0.toExchangeableCurrency() }) {
            self.exchangeRates = exchangeRates
        }
    }
    
    public func fetchExchangeRates() async throws -> [ExchangeableCurrency: Decimal] {
        let query = UXLCommonGraph.IOSChinaGetExchangeRatesByDateQuery(date: .none)
        if let exchangeRates = try await fetcher.fetch(query: query).data?.exchangeRatesByDate.compactMap { $0.toCurrencyKeyValue() } {
            return Dictionary(uniqueKeysWithValues: exchangeRates)
        } else {
            throw CurrencyServiceError.fetchFailed
        }
    }
}

extension ExchangeRates {
    func toCurrencyKeyValue() -> (ExchangeableCurrency, Decimal)? {
        if let outputCurrencyISOCode,
           let outputCurrencyExchangeRate,
           let outputCurrencyDecimalPoint {
            let actualValue = Decimal(outputCurrencyExchangeRate) / pow(10, outputCurrencyDecimalPoint)
            return (.init(code: outputCurrencyISOCode), actualValue)
        }
        return nil
    }
    
    // Will sunset when Shop been removed
    func toExchangeableCurrency() -> Common.ExchangeableCurrency? {
        guard let outputCurrencyISOCode,
              let outputCurrencyExchangeRate,
              let outputCurrencyDecimalPoint else {
            return nil
        }
        let exchangeRate = Double(outputCurrencyExchangeRate) * pow(0.1, Double(outputCurrencyDecimalPoint))
        return Common.ExchangeableCurrency(currencyCode: outputCurrencyISOCode, exchangeRate: exchangeRate)
    }
}
