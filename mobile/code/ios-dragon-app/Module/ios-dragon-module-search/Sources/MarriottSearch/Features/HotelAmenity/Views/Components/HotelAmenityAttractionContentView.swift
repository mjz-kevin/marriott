//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/17.
//

import Foundation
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
                            attractionItemContact(
                                title: LocalizedStringResource(stringLiteral: phone),
                                leadingIcon: .system(type: .phone)
                            ) {
                                var cleanPhone = phone.replacingOccurrences(of: " ", with: "")
                                cleanPhone = cleanPhone.replacingOccurrences(of: ";", with: "")
                                cleanPhone = cleanPhone.replacingOccurrences(of: "ext=", with: ";")
                                let phoneUrlString = "tel://\(cleanPhone)"
                                                
                                if let phoneUrl = URL(string: phoneUrlString), UIApplication.shared.canOpenURL(phoneUrl){
                                    UIApplication.shared.open(phoneUrl)
                                }
                                else {
                                    print("Unable to open: \(phoneUrlString)")
                                    return
                                }
                            }
                        }
                        if let webUrl = item.url {
                            attractionItemContact(
                                title: LocalizedStringResource(stringLiteral: "Visit Website"),
                                leadingIcon: .hospitality(type: .globe)
                            ) {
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
        func attractionItemContact(title: LocalizedStringResource, leadingIcon: Icon, onTap: @escaping () -> Void) -> some View {
            ListItemLayout {
                Text(title)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)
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

