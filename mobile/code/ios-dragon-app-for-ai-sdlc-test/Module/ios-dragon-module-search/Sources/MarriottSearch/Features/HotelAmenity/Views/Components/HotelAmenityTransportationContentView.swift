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
    struct TransportationContentView: View {
        @Environment(\.openURL) var openURL
        
        let group: HotelAmenity.AmenityItemGroup
        
        var body: some View {
            VStack(alignment: .leading) {
                ForEach(Array(group.items.enumerated()), id: \.offset) { (index, item) in
                    VStack(alignment: .leading) {
                        if let name = item.name {
                            if index != 0 {
                                Spacer().frame(height: .space.medium)
                            }
                            Text(name)
                                .textStyle(.subtitleSmall)
                                .padding(.top, .space.demiXLarge)
                        }
                        ForEach(item.bulletSubItems, id: \.self) { bulletItem in
                            HStack(alignment: .top) {
                                Text("•").textStyle(.bodySmall)
                                Text(bulletItem)
                                    .textStyle(
                                        .bodySmall
                                    )
                            }
                            .padding(.horizontal, .space.medium)
                            .padding(.top, .space.medium)
                        }
                        if let webUrl = item.url {
                            HStack(alignment: .top) {
                                Text("•").foregroundStyle(.clear)
                                Text(.HotelAmenity.parkingTransitWebsite)
                                    .textStyle(.bodySmall)
                                    .onTapGesture {
                                        if let url = URL(string: webUrl) {
                                            openURL(url)
                                        }
                                    }
                            }
                            .padding(.horizontal, .space.medium)
                            .padding(.top, .space.medium)
                        }
                    }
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

