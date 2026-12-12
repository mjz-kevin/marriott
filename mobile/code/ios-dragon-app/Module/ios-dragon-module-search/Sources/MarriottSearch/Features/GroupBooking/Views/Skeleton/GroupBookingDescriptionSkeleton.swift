//
//  GroupBookingDescriptionSkeleton.swift
//  MarriottSearch
//

import CommonUI
import SwiftUI

extension GroupBooking {
    struct DescriptionSkeleton: View {
        var body: some View {
            VStack(alignment: .leading, spacing: .space.large) {
                VStack(alignment: .leading, spacing: .space.medium) {
                    SkeletonText(size: .large, length: .full)
                        .frame(width: 156)
                        .clipShape(Capsule())
                        .frame(maxWidth: .infinity, alignment: .leading)

                    SkeletonText(size: .medium, length: .customWidth(233))
                }

                VStack(alignment: .leading, spacing: .space.medium) {
                    SkeletonText(size: .small, length: .full)
                    SkeletonText(size: .small, length: .full)
                    SkeletonText(size: .small, length: .full)
                }

                HStack {
                    SkeletonText(size: .medium, length: .full)
                        .frame(width: 78)
                    Spacer()
                    SkeletonText(size: .medium, length: .full)
                        .frame(width: 78)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, .space.xLarge)
        }
    }
}
