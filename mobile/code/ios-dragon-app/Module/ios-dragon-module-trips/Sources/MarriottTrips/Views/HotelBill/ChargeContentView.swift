//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by mai092 on 2025/4/21.
//

import SwiftUI
import CommonUI

struct ChargeContentDatasource {
    let totalCharges: String
    let totalBalance: String
    let chargeItems: [ChargeItemData]
}

let mockedChargeData = ChargeContentDatasource(totalCharges: "$276.78",
                                              totalBalance: "$0.00 USD",
                                              chargeItems: [
                  .init(dateString: "Sat, Nov 23, 2019",
                        chargeItems: [
                          .init(name: "OCC. TAX/JAVITS CTR FEE", price: "$3.50")
                        ]),
                  .init(dateString: "Sun, Nov 24, 2019",
                        chargeItems: [
                          .init(name: "Room Charge", price: "$251.00"),
                          .init(name: "Occupancy Sales Tax", price: "$10.04"),
                          .init(name: "City Sales Tax", price: "$12.24")
                  ]),
                  .init(dateString: "Mon, Nov 25, 2019",
                        chargeItems: [
                          .init(name: "Room Service", price: "$36.50"),
                        ]),
                  .init(dateString: "SUN, Nov 24, 2019",
                        chargeItems: [
                          .init(name: "MasterCard-0000", price: "Credit: $276.78")
                        ])
              ])

struct ChargeContentView: View {
    @Environment(\.colorTheme) var theme
    // mock data
    var datasource: ChargeContentDatasource = mockedChargeData
    
    var body: some View {
        VStack(spacing: .space.large) {
            header
            chargeItems
            theme.uiElementsColor.separator.colorValue
                .frame(height: 1)
            chargeSummary
        }
    }
    
    @ViewBuilder var header: some View {
        HStack {
            Text("\(HotelBillScreen.Localizable.chargesHeader) / \(HotelBillScreen.Localizable.creditsHeader)")
                .textStyle(.subtitleLarge)
                .foregroundStyle(.theme.text.default)
            Spacer()
            TertiaryButton(HotelBillScreen.Localizable.descriptionLabel,
                           type: .rightIcon(icon: .system(type: .arrow_forward))) {
                
            }
        }
    }
    
    @ViewBuilder var chargeItems: some View {
        VStack(spacing: .space.large) {
            ForEach(datasource.chargeItems, id: \.self) { chargeItemData in
                    ChargeItemView(chargeItemData: chargeItemData)
                    if !datasource.chargeItems.isLast(chargeItemData) {
                        HorizontalDivider()
                    }
                }
            }
        }
    
    @ViewBuilder var chargeSummary: some View {
        VStack(spacing: .space.large) {
            TripsSideBySideText(leadingText: HotelBillScreen.Localizable.totalChargesText,
                           trailingText: LocalizedStringResource(stringLiteral: datasource.totalCharges),
                           textStyle: .subtitleSmall)
            TripsSideBySideText(leadingText: HotelBillScreen.Localizable.totalBalanceText,
                           trailingText: LocalizedStringResource(stringLiteral: datasource.totalBalance),
                           textStyle: .subtitleLarge)
        }
    }
}

#Preview {
    ChargeContentView(datasource: .init(totalCharges: "$276.78",
                                        totalBalance: "$0.00 USD",
                                        chargeItems: [
            .init(dateString: "Sat, Nov 23, 2019",
                  chargeItems: [
                    .init(name: "OCC. TAX/JAVITS CTR FEE", price: "$3.50")
                  ]),
            .init(dateString: "Sun, Nov 24, 2019",
                  chargeItems: [
                    .init(name: "Room Charge", price: "$251.00"),
                    .init(name: "Occupancy Sales Tax", price: "$10.04"),
                    .init(name: "City Sales Tax", price: "$12.24")
            ]),
            .init(dateString: "Mon, Nov 25, 2019",
                  chargeItems: [
                    .init(name: "Room Service", price: "$36.50"),
                  ]),
            .init(dateString: "SUN, Nov 24, 2019",
                  chargeItems: [
                    .init(name: "MasterCard-0000", price: "Credit: $276.78")
                  ])
        ])
    )
    .padding()
    .previewFontLoading()
}

fileprivate extension RandomAccessCollection where Element: Identifiable {
    func isLast(_ element: Element) -> Bool {
        guard let last = self.last else { return false }
        return element.id == last.id
    }
}
