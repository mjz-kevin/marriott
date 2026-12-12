//
//  CampaignSkeletonView.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/8/26.
//

import SwiftUI
import CommonUI

struct CampaignSkeletonView: View {
    var body: some View {
        VStack(spacing: 0) {
            SkeletonImage()
                .ignoresSafeArea(edges: [.horizontal])
                .aspectRatio(1, contentMode: .fit)
                .padding(.bottom, with: .spaceLarge)
            
            SkeletonText(size: .medium, length: .full)
                .padding(.bottom, with: .spaceLarge)
            VStack(space: .spaceMedium) {
                SkeletonText(size: .small, length: .full)
                SkeletonText(size: .small, length: .full)
                SkeletonText(size: .small, length: .half)
            }
            .padding(.bottom, with: .spaceLarge)
            
            SkeletonText(size: .medium, length: .quarter)
                .padding(.bottom, with: .spaceLarge)
            
            ForEach(1...2, id: \.self) { _ in
                SkeletonImage()
                    .aspectRatio(343.0 / 156, contentMode: .fit)
                    .overlay(alignment: .bottomLeading) {
                        VStack {
                            SkeletonText(size: .medium, length: .full)
                            SkeletonText(size: .small, length: .full)
                        }
                        .padding([.horizontal, .bottom], with: .spaceLarge)
                    }
                    .clipShape(
                        RoundedRectangle(
                            cornerRadius: .borderRadius.cardDefault
                        )
                    )
                    .padding(.bottom, with: .spaceLarge)
            }
            
            SkeletonText(size: .medium, length: .quarter)
                .padding(.bottom, with: .spaceLarge)
               
        }
        .ignoresSafeArea(edges: [.top])
    }
}


#Preview {
    CampaignSkeletonView()
        .frame(height: 1000, alignment: .top)
        .safeAreaPadding(.horizontal, 16)
}
