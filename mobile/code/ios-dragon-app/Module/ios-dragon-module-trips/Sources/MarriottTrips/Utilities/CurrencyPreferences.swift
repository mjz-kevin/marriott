//
//  CurrencyPreferences.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/31/25.
//

import CommonUI

/// User preferences for currency display
public struct CurrencyPreferences: UserPreferenceKey {
    /// The user's preferred currency code (e.g., "USD", "EUR")
    public var preferredCurrencyCode: String?

    public static var defaultValue: CurrencyPreferences {
        CurrencyPreferences()
    }
}
