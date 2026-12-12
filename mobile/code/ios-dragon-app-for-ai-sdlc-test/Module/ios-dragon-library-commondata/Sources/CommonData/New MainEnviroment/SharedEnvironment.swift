//
//  SharedEnvironment.swift
//  CommonData
//
//  Created by Nobel on 2026/1/14.
//

import Foundation
import Observation
import Common
import SwiftUI
import UXL

@Observable
public final class SharedEnvironment {
    public let fetcher: FetcherAsync
    public var currencyExchanger: Currency.Exchanger
    public let newCurrencyExchanger: CurrencyExchanger
    public var propertyStore: NewPropertyStore
    public var loyaltyInfo: SharedLoyaltyInfo?
    public var delegate: SharedEnvironmentDelegate?
    
    public init(fetcher: FetcherAsync, currencyExchanger: Currency.Exchanger) {
        self.fetcher = fetcher
        self.currencyExchanger = currencyExchanger
        self.propertyStore = NewPropertyStore(fetcher: fetcher)
        self.newCurrencyExchanger = CurrencyExchanger(fetcher: fetcher)
    }
    
    public func refresh(currencies: [Common.ExchangeableCurrency]) {
        currencyExchanger = .init(currencies: currencies)
    }
}

public protocol SharedEnvironmentDelegate: Sendable {
    @MainActor func navigateToAccount()
    
    @MainActor func quickAccessView() -> any View
    
    @MainActor func newPromotionsView(
        onPromotionSelected: @escaping (_ promotionId: String, _ shouldAutoRegister: Bool) -> Void
    ) -> any View
    
    @MainActor func propertyWishlistSelectionView(for propertyId: String, completion: ((String?) -> Void)?) -> any View
    
    func isPropertyInWishlist(propertyId: String) async -> Bool
    
    func arePropertiesInWishlist(propertyIds: [String]) async -> [Bool]
    
    @MainActor func navigateToTripDetail(confirmationNumber: String)
    
    func isDidiDestinationURL(_ url: URL) -> Bool
}

public extension SharedEnvironment {

    struct MbopOfferInfo {
        public let id: String
        public let title: String

        public init(id: String, title: String) {
            self.id = id
            self.title = title
        }
    }
}
