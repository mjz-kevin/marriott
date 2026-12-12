//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by mai092 on 2025/4/21.
//

import SwiftUI
import CommonUI

struct ChargeItemData: Identifiable, Hashable {
    var id = UUID()
    let dateString: String
    let chargeItems: [ChargeDetailItem]
    
    struct ChargeDetailItem: Hashable {
        let name: String
        let price: String
    }
}

struct ChargeItemView: View {
    @Environment(\.colorTheme) var theme
    let chargeItemData: ChargeItemData
    
    var body: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            Text(chargeItemData.dateString)
                .textCase(.uppercase)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
            VStack(spacing: .space.medium) {
                ForEach(chargeItemData.chargeItems, id: \.self) { item in
                                TripsSideBySideText(
                                    leadingText: LocalizedStringResource(stringLiteral: item.name),
                                    trailingText: LocalizedStringResource(stringLiteral: item.price),
                                    textStyle: .bodySmall
                                )
                  }
            }
        }
    }
}

#Preview {
    ChargeItemView(
        chargeItemData: .init(dateString: "Sat, Nov 23, 2019",
                              chargeItems: [.init(
                                name: "OCC. TAX/JAVITS CTR FEE",
                                price: "$3.50"),
                                            .init(
                                    name: "OCC. TAX/JAVITS CTR FEE",
                                    price: "$3.50")
                              ]
    ))
        .padding()
        .previewFontLoading()
}