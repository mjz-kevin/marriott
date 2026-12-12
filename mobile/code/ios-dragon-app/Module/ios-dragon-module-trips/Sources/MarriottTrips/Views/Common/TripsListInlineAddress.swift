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
    @Environment(\.hotelBrand) private var brandColor
    
    @Binding private var showCallUsDialog: Bool
    @Binding private var showGetDirectionsDialog: Bool
    
    private var address1: String
    private var address2: String
    private var country: String? = nil
    private var phoneNumber: String
    private var mapVisible: Bool
    
    public init(
                address1: String,
                address2: String,
                country: String? = nil,
                phoneNumber: String,
                mapVisible: Bool = false,
                showCallUsDialog: Binding<Bool>,
                showGetDirectionsDialog: Binding<Bool>
    ) {
        self.address1 = address1
        self.address2 = address2
        self.country = country
        self.phoneNumber = phoneNumber
        self.mapVisible = mapVisible
        self._showCallUsDialog = showCallUsDialog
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

            Button {
                showCallUsDialog.toggle()
            } label: {
                Text(phoneNumber)
                    .foregroundColor(brandColor?.category(.brandTextLink))
                    .textStyle(.subtitleMedium)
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
        showCallUsDialog: .constant(false),
        showGetDirectionsDialog: .constant(false)
    )
    .previewFontLoading()
    .padding(.horizontal, with: .spaceXLarge)
    .environment(\.hotelBrand, .moxyHotels)
}
