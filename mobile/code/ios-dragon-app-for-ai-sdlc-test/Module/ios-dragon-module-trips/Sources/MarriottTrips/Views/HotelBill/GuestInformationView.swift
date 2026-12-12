//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by mai092 on 2025/4/14.
//

import SwiftUI
import CommonUI

struct GuestInformationView: View {
    @Environment(\.colorTheme) var theme
    @Environment(\.hotelBrand) var hotelBrand
    
    var body: some View {
        VStack(spacing: .space.large) {
            guestInformation
            HorizontalDivider()
            checkinCheckout
            HorizontalDivider()
            roomNoGuestNo
            HorizontalDivider()
            memberNoGroupNo
        }
    }
    
    var guestInformation: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            Text(HotelBillScreen.Localizable.guestInformationLabel)
                .textCase(.uppercase)
                .textStyle(.overline)
                .foregroundStyle(.theme.text.alternate)
            TripsListItem {
                Text("""
                     Brittany Smith\n\
                     91 Chester Ave\n\
                     Guelph, ON N2H 3H5, Canada
                    """)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
            } trailingContent: {
                Image(icon: .system(type: .arrow_right))
            }
        }
    }
    
    var checkinCheckout: some View {
        VStack(spacing: .space.large) {
            TripsSideBySideText(leadingText: HotelBillScreen.Localizable.checkInLabel,
                                trailingText: HotelBillScreen.Localizable.checkOutLabel,
                                textStyle: .overline,
                                themeStyle: .theme.text.alternate
            )
            .textCase(.uppercase)
            
            TripsSideBySideText(leadingText: "Sat, Nov 23, 2019",
                                trailingText: "Sun, Nov 24, 2019",
                                textStyle: .bodySmall
            )
        }
    }
    
    var roomNoGuestNo: some View {
        VStack(spacing: .space.large) {
            TripsSideBySideText(leadingText: HotelBillScreen.Localizable.roomNumberLabel,
                                trailingText: HotelBillScreen.Localizable.guestNumberLabel,
                                textStyle: .overline,
                                themeStyle: .theme.text.alternate
            )
            .textCase(.uppercase)
            TripsSideBySideText(leadingText: "717",
                                trailingText: "12345678W1",
                                textStyle: .bodySmall
            )
        }
    }
    
    var memberNoGroupNo: some View {
        VStack(spacing: .space.large) {
            TripsSideBySideText(leadingText: HotelBillScreen.Localizable.memberNumberLabel,
                                trailingText: HotelBillScreen.Localizable.groupNumberLabel,
                                textStyle: .overline,
                                themeStyle: .theme.text.alternate
            )
            .textCase(.uppercase)
            TripsSideBySideText(leadingText: "123456789",
                                trailingText: "NA",
                                textStyle: .bodySmall
            )
        }
    }
}

#Preview {
    GuestInformationView()
        .padding(.horizontal, with: .spaceXLarge)
        .previewFontLoading()
}
