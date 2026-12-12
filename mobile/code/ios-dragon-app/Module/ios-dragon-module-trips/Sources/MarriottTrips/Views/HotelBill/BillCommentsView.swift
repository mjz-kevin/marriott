//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by mai092 on 2025/4/21.
//

import SwiftUI
import CommonUI

struct BillCommentsView: View {
    @Environment(\.colorTheme) var theme
    
    var body: some View {
        VStack(spacing: .space.large) {
            authenticitySection
            HorizontalDivider()
            privacySection
            HorizontalDivider()
            creditSection
            HorizontalDivider()
            questionsSection
        }
        .foregroundStyle(.theme.text.default)
        .padding(.horizontal, .spaceRole.appMargin)
        .padding(.vertical, .space.xLarge)
        .background(.theme.background.base)
    }
    
    private var authenticitySection: some View {
        TripsListItem {
            Text(HotelBillScreen.Localizable.authenticityTitle)
                .textStyle(.subtitleLarge)
        } subtitleContent: {
            Text(HotelBillScreen.Localizable.authenticityBody)
                .textStyle(.bodySmall)
        }
    }
    
    var privacySection: some View {
        TripsListItem {
            Text(HotelBillScreen.Localizable.privacyTitle)
                .textStyle(.subtitleLarge)
        } subtitleContent: {
            Text(HotelBillScreen.Localizable.privacyBody(statement: String(localized: HotelBillScreen.Localizable.privacyStatement)))
                .textStyle(.bodySmall)
        }
    }
    
    var creditSection: some View {
        TripsListItem {
            Text(HotelBillScreen.Localizable.creditsTitle)
                .textStyle(.subtitleLarge)
        } subtitleContent: {
            Text(HotelBillScreen.Localizable.creditsBody)
                .textStyle(.bodySmall)
        }
    }
    
    var questionsSection: some View {
        LinkListItem(headline: HotelBillScreen.Localizable.questionsHeadline,
                     secondary: HotelBillScreen.Localizable.questionsSecondaryText(phoneNumber: "+1 (212) 447-1500"),
                     showNavLink: false,
                     trailingIcon: .system(type: .phone)
        )
        .onTapGesture {
            if let url =  URL(string: "tel://+1 2124471500"), UIApplication.shared.canOpenURL(url) {
                UIApplication.shared.open(url)
            }
        }
    }
}

#Preview {
    BillCommentsView()
        .previewFontLoading()
}
