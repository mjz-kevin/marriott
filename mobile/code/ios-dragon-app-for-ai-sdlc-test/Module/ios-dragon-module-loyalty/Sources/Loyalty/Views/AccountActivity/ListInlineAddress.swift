//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 5/12/25.
//

import SwiftUI
import CommonUI

struct ListInlineAddress: View {
    var addressLine1: String?
    var addressLine2: String?
    var onClicked: () -> Void
    var phoneNumber: String?
    var phoneCountryCode: String?
    
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(LocalizedStringResource("address_label", defaultValue: "Address", bundle: .atURL(Bundle.module.bundleURL)))
                .textStyle(.overline)
                .foregroundStyle(.theme.text.alternate)
                .accessibilityIdentifier("addressLabel")
            Button(action: onClicked) {
                HStack(space: .spaceMedium) {
                    VStack(alignment: .leading, spacing: 0) {
                        if let addressLine1 = addressLine1 {
                            Text(addressLine1)
                                .textStyle(.subtitleMedium)
                        }
                        if let addressLine2 = addressLine2 {
                            Text(addressLine2)
                                .textStyle(.subtitleMedium)
                        }
                    }
                    Spacer()
                    Image.icon(.hospitality(type: .directions))
                }
            }
            .padding(.top, with: .spaceLarge)
            .accessibilityIdentifier("addressButton")
            
            if let phoneNumber = phoneNumber {
                PhoneNumberText(phoneNumber, countryCode: phoneCountryCode)
                    .textStyle(.subtitleMedium)
                    .tint(BrandStyle.textLink)
                    .padding(.top, with: .spaceMedium)
                    .accessibilityIdentifier("phoneNumberButton")
            }
        }
    }
}

#Preview {
    ListInlineAddress(
        addressLine1: "1234 Broadway Avenue",
        addressLine2: "New York, NY 10036",
        onClicked: {},
        phoneNumber: "+1 (000) 000-0000"
    )
    .environment(\.hotelBrand, .moxyHotels)
    .previewLocale()
}
