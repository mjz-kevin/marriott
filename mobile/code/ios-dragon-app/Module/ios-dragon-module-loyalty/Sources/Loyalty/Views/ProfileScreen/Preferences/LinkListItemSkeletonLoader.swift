//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 9/11/25.
//

import SwiftUI
import CommonUI

struct LinkListItemSkeletonLoader: View {
    var headline: LocalizedStringResource? = nil
    var noDivider: Bool = true
    
    var body: some View {
        VStack(space: .spaceSmall) {
            HStack(alignment: .center, spacing: SpaceToken.spaceLarge.size) {
                VStack(alignment: .leading) {
                    if let headline {
                        Text(headline)
                            .textStyle(.subtitleLarge)
                    } else {
                        SkeletonText(size: .large, length: .half)
                    }
                }
                Spacer()
                Image.icon(.system(type: .arrow_right))
            }
            .padding(.top, with: .spaceLarge)
            SkeletonText(size: .small, length: .threeQuarters)
                .padding(.bottom, with: .spaceLarge)
            if !noDivider {
                HorizontalDivider()
            }
        }
    }
}

#Preview {
    LinkListItemSkeletonLoader(headline: "test 1", noDivider: false)
    LinkListItemSkeletonLoader(headline: "test 2")
}
