//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 5/13/25.
//

import SwiftUI
import CommonUI

struct HotelBillView: View {
    var hotelBill: HotelBill?
    var onClick: () -> Void
    
    var body: some View {
        Button(action: onClick) {
            VStack(space: .demiXLarge) {
                HStack(alignment: .top, spacing: 0) {
                    VStack(alignment: .leading, space: .spaceMedium) {
                        Text(LocalizedStringResource("Hotel Bill", bundle: .atURL(Bundle.module.bundleURL)))
                            .textStyle(.subtitleLarge)
                        if let confirmationNumber = hotelBill?.confirmationNumber {
                            Text(confirmationNumber)
                                .textStyle(.labelSmall)
                                .foregroundStyle(.theme.text.alternate)
                        }
                    }
                    Spacer()
                    Text(amountText)
                        .textStyle(.bodyLarge)
                    Image.icon(.system(type: .arrow_right))
                }
                .padding(.top, with: .spaceMedium)
                .foregroundStyle(.theme.text.default)
                
                HorizontalDivider()
            }
        }
    }
    
    var amountText: String {
        if let amount = hotelBill?.amount, let currencyCode = hotelBill?.currencyCode {
            return amount.formatted(.currency(code: currencyCode))
        } else {
            return "0.0"
        }
    }
}

#Preview("English", traits: .english) {
    VStack {
        HotelBillView(hotelBill: LoyaltyAccountActivity.sample.hotelBills![0]) {}
    }
}

#Preview("Chinese", traits: .chinese) {
    VStack {
        HotelBillView(hotelBill: LoyaltyAccountActivity.sample.hotelBills![0]) {}
    }
}
