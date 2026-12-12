//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 5/12/25.
//

import SwiftUI
import Common

public struct ListInlineAddress: View {
    var addressLine1: String?
    var addressLine2: String?
    var phoneNumber: String?
    var phoneNumberCountryCode: String?
    
    public init(
        addressLine1: String,
        addressLine2: String,
        phoneNumber: String? = nil,
        phoneNumberCountryCode: String? = nil
    ) {
        self.addressLine1 = addressLine1
        self.addressLine2 = addressLine2
        self.phoneNumber = phoneNumber
        self.phoneNumberCountryCode = phoneNumberCountryCode
    }
    
    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(LocalizedStringResource("Address", bundle: .atURL(Bundle.module.bundleURL)))
                .textStyle(.overline)
                .foregroundStyle(.theme.text.alternate)
            Button(action: {
                // TODO: open action sheet for handling address
            }) {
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
            
            if let phoneNumber = phoneNumber {
                PhoneNumberText(
                    phoneNumber,
                    countryCode: phoneNumberCountryCode
                )
                .textStyle(.subtitleMedium)
                .tint(BrandStyle.textLink)
                .padding(.top, with: .spaceMedium)
            }
        }
    }
}

#Preview {
    ListInlineAddress(
        addressLine1: "1234 Broadway Avenue",
        addressLine2: "New York, NY 10036",
        phoneNumber: "+10000000000",
        phoneNumberCountryCode: "US"
    )
    .environment(\.hotelBrand, .moxyHotels)
    .previewLocale()
}
