//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/17.
//

import Foundation
import Common
import CommonUI
import SwiftUI

extension HotelAmenity {
    struct AttractionContentView: View {
        @Environment(\.openURL) var openURL
        
        let group: HotelAmenity.AmenityItemGroup
        
        var body: some View {
            VStack(alignment: .leading) {
                ForEach(Array(group.items.enumerated()), id: \.offset) { (index, item) in
                    VStack(alignment: .leading, spacing: .space.large) {
                        if let name = item.name {
                            Text(name)
                                .textStyle(.subtitleMedium)
                        }
                        if let phone = item.phone {
                            attractionItemContact(leadingIcon: .system(type: .phone)) {
                                PhoneNumberText(phone, countryCode: item.phoneCountryCode)
                                    .textStyle(.subtitleSmall)
                                    .foregroundStyle(.theme.text.default)
                                    .tint(Color.theme.text.default)
                            } onTap: {
                                openURL.call(phone)
                            }
                        }
                        if let webUrl = item.url {
                            attractionItemContact(leadingIcon: .hospitality(type: .globe)) {
                                Text(LocalizedStringResource(stringLiteral: "Visit Website"))
                                    .textStyle(.subtitleSmall)
                                    .foregroundStyle(.theme.text.default)
                            } onTap: {
                                if let url = URL(string: webUrl) {
                                    openURL(url)
                                }
                            }
                        }
                    }
                    .padding(.top, .space.medium)
                    .padding(.bottom, .space.demiXLarge)
                }
            }
        }
        
        @ViewBuilder
        func attractionItemContact<Title: View>(
            leadingIcon: Icon,
            @ViewBuilder title: () -> Title,
            onTap: @escaping () -> Void
        ) -> some View {
            ListItemLayout {
                title()
                    .accessibilityIdentifier("listItemTitle")
            } bodyContent: {
                EmptyView()
            } headerContent: {
                EmptyView()
            } leadingContent: {
                Image(icon: leadingIcon)
                    .renderingMode(.template)
                    .constrain(width: 24, height: 24)
                    .foregroundStyle(.brand.icon)
                    .accessibilityIdentifier("listItemLeadingIcon")
            } trailingContent: {
                EmptyView()
            } footerContent: {
                EmptyView()
            }
            .onTapGesture {
                onTap()
            }
        }
        
    }
}

