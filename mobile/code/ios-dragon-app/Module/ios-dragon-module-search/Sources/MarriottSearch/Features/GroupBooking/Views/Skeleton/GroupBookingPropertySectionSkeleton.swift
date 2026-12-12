//
//  GroupBookingPropertySectionSkeleton.swift
//  MarriottSearch
//

import CommonUI
import SwiftUI

extension GroupBooking {
    struct PropertySectionSkeleton: View {
        var body: some View {
            VStack(alignment: .leading, spacing: .space.large) {
                SkeletonText(size: .medium, length: .full, alignment: .center)
                    .padding(.horizontal, .space.xLarge)

                VStack(spacing: .space.large) {
                    SearchResults.ListView.SkeletonCard()
                        .shadow(type: .shadow02)
                    SearchResults.ListView.SkeletonCard()
                        .shadow(type: .shadow02)
                }
                .background(.theme.background.base)
            }
        }
    }
}
