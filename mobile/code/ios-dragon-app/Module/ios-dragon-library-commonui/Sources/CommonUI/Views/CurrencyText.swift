//
//  CurrencyText.swift
//  Common
//
//  Created by Bain Kennedy on 11/4/24.
//

import SwiftUI

public struct CurrencyText: View {
    let currency: Price
    @Environment(\.locale) var locale
    
    public var body: some View {
        Text(currency.formatted(locale: locale))
    }
}

#Preview {
    VStack {
        CurrencyText(currency: .init(amount: 100, currencyCode: "USD"))
        CurrencyText(currency: .init(amount: 100.25, currencyCode: "USD"))
        CurrencyText(currency: .init(amount: 30000, currencyCode: "CNY"))
    }
}
