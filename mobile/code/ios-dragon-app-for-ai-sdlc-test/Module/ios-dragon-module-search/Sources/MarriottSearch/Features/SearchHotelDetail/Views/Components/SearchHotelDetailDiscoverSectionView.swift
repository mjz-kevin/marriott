//
//  HotelDiscoverSection.swift
//  MarriottShop
//
//  Created by Bain Kennedy on 2025-08-21.
//

import SwiftUI
import CommonUI
import CommonData
import Common

extension SearchHotelDetail {
    struct DiscoverSectionView: View {
        
        @Environment(\.navControl) private var navControl
//        @Environment(ShopEnvironment.self) var shopEnvironment
        
        let discoverSections: [SearchHotelDetail.Screen.DiscoverSection]

        var body: some View {
            VStack(spacing: 0) {
                ForEach(discoverSections) { section in
                    Button(action: { section.action(navControl) }) {
                        LinkListItem(
                            type: .large,
                            headline: section.title,
                            leadingIcon: section.icon,
                            noDivider: false,
                            isBranded: true
                        )
                        .contentShape(Rectangle())
                    }
                    .trackInteractionAnalytics(for: .onTap) {
//                         TODO:
//                            ShopAnalytics.HotelDetails.amenityCTA
                    }
                }
            }
//            .padding(.horizontal, .spaceRole.appMargin)
        }
    }

}
