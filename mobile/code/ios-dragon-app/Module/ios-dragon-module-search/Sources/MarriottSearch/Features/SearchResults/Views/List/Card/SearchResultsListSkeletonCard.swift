//
//  SwiftUIView.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/23.
//

import SwiftUI
import CommonUI

extension SearchResults.ListView {
    struct SkeletonCard: View {
        var body: some View {
            VStack(alignment: .leading, spacing: 0) {
                SkeletonImage()
                    .frame(height: 196)
                
                HStack(alignment: .top, spacing: .space.large) {
                    VStack(alignment: .leading, spacing: .space.demiLarge) {
                        SkeletonText(length: .full)
                        SkeletonText(length: .full)
                    }
                    
                    Rectangle()
                        .fill(.clear)
                        .frame(width: 88, height: 48)
                        .shimmer(type: .text)
                }
                .padding(.space.large)
                .background {
                    Rectangle()
                        .foregroundStyle(.theme.background.card)
                }
            }
        }
    }
}
