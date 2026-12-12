//
//  HousekeepingScreen.swift
//  MarriottShop
//
//  Created by John Suarez on 9/10/25.
//

import CommonData
import CommonUI
import Foundation
import SwiftUI

extension HotelAmenity {
    struct HousekeepingScreen: View {
        @Environment(\.dismiss) var dismiss
        @Environment(\.colorTheme) var colorTheme

        let content: String

        init(content: String) {
            self.content = content
        }

        var body: some View {
            TrackableScrollView(title: .HotelAmenity.housekeepingTitle) {
                VStack(alignment: .leading, spacing: 0) {
                    HStack {
                        Text(content)
                            .textStyle(.bodyMedium)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                .safeAreaPadding(.vertical, SpaceToken.appMargin.size)
                .safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
            }
            .ignoresSafeArea(edges: .bottom)
            .frame(maxWidth: .infinity)
        }
    }
}
