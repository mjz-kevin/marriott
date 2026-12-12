//
//  TripsListInlineAddress.swift
//  MarriottTrips
//
//  Created by mai092 on 2025/4/25.
//

import SwiftUI
import CommonUI

// TODO: MapView
public struct TripsListInlineAddress: View {
    @Binding private var showGetDirectionsDialog: Bool
    
    private var address1: String
    private var address2: String
    private var country: String? = nil
    private var phoneNumber: String
    private var phoneCountryCode: String?
    private var mapVisible: Bool
    
    public init(
                address1: String,
                address2: String,
                country: String? = nil,
                phoneNumber: String,
                phoneCountryCode: String? = nil,
                mapVisible: Bool = false,
                showGetDirectionsDialog: Binding<Bool>
    ) {
        self.address1 = address1
        self.address2 = address2
        self.country = country
        self.phoneNumber = phoneNumber
        self.phoneCountryCode = phoneCountryCode
        self.mapVisible = mapVisible
        self._showGetDirectionsDialog = showGetDirectionsDialog
    }
    
    public var body: some View {
        VStack(alignment: .leading, space: .spaceMedium) {
            Button {
                showGetDirectionsDialog.toggle()
            } label: {
                HStack {
                    VStack(alignment: .leading) {
                        Text(address1)
                        Text(address2)
                        country.map { Text($0) }
                    }
                    .textStyle(.subtitleMedium)
                    .multilineTextAlignment(.leading)

                    Spacer()
                    
                    Image(icon: .hospitality(type: .directions))
                }
            }
            .foregroundStyle(.theme.text.default)

            if !phoneNumber.isEmpty {
                PhoneNumberText(phoneNumber, countryCode: phoneCountryCode)
                    .textStyle(.subtitleMedium)
                    .tint(BrandStyle.textLink)
            }
        }
    }
}

#Preview {
    TripsListInlineAddress(
        address1: "1234 Broadway Avenue",
        address2: "New York, NY 10036",
        country: "United States",
        phoneNumber: "+1 (000) 000-000",
        phoneCountryCode: "US",
        showGetDirectionsDialog: .constant(false)
    )
    .previewFontLoading()
    .padding(.horizontal, with: .spaceXLarge)
    .environment(\.hotelBrand, .moxyHotels)
}
