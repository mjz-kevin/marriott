//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 5/12/25.
//

import SwiftUI
import Common

public struct ListInlineAddress: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.hotelBrand) var hotelBrand
    
    var addressLine1: String?
    var addressLine2: String?
    var phoneNumber: String?
    var phoneNumberCountryCode: String?
    @State var showPhoneActionSheet: Bool = false
    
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
                Button(action: {
                    showPhoneActionSheet.toggle()
                }) {
                    Text(formattedPhoneNumber(phoneNumber))
                        .textStyle(.subtitleMedium)
                        .foregroundStyle(hotelBrand?.category(.brandTextLink) ?? ColorPaletteToken.Standard.accent10.colorValue)
                        .padding(.top, with: .spaceMedium)
                }
            }
        }
        .confirmationDialog("", isPresented: $showPhoneActionSheet, titleVisibility: .hidden) {
            if let phoneNumber = phoneNumber {
                let formattedPhoneNumber = formattedPhoneNumber(phoneNumber)
                Button(String(localized: LocalizedStringResource("Call", bundle: .atURL(Bundle.module.bundleURL))) + " \(formattedPhoneNumber)") {
                    UIApplication.openPhone(formattedPhoneNumber)
                }
            }
            Button(String(localized: LocalizedStringResource("Cancel", bundle: .atURL(Bundle.module.bundleURL))), role: .cancel) {}
        }
    }
    
    private func formattedPhoneNumber(_ phoneNumber: String) -> String {
        if let countryCode = phoneNumberCountryCode {
            do {
                return try PhoneNumberFormatter().format(number: phoneNumber, country: countryCode).formatted
            } catch {
                return phoneNumber
            }
        } else {
            return phoneNumber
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
