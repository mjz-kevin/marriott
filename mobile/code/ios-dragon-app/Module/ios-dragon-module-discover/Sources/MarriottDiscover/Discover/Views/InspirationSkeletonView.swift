//
//  InspirationView.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/19.
//  

import SwiftUI
import CommonUI

struct InspirationSkeletonView: View {
    var body: some View {
        VStack {
            SkeletonImage()
                .frame(height: 40)
                .clipShape(
                    UnevenRoundedRectangle(
                        bottomLeadingRadius: .borderRadius.cardDefault,
                        bottomTrailingRadius: .borderRadius.cardDefault
                    )
                )
            LazyVGrid(columns: [
                GridItem(.flexible(minimum: 10, maximum: .infinity), spacing: .space.large),
                GridItem(.flexible(minimum: 10, maximum: .infinity))
            ], spacing: .space.large) {
                ForEach(1...4, id: \.self) { _ in
                    VStack {
                        SkeletonImage().aspectRatio(1, contentMode: .fit)
                        Group {
                            SkeletonText(size: .small, length: .half)
                            SkeletonText(size: .small, length: .full)
                            SkeletonText(size: .small, length: .full)
                        }
                        .padding(.horizontal, with: .spaceLarge)
                    }
                    .padding(.bottom, with: .spaceLarge)
                    .background(.theme.background.card)
                    .clipShape(
                        RoundedRectangle(cornerRadius: .borderRadius.cardDefault)
                    )
                    .shadow(type: .shadow02)
                }
            }
            
            LazyVGrid(columns: [
                GridItem(.flexible(minimum: 10, maximum: .infinity), spacing: .space.large),
                GridItem(.flexible(minimum: 10, maximum: .infinity))
            ], spacing: .space.large) {
                ForEach(1...4, id: \.self) { _ in
                    SkeletonImage()
                        .aspectRatio(1, contentMode: .fit)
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
                }
            }
            .padding(.vertical, with: .spaceLarge)
            .background(.theme.background.header)
        }
        .background(.theme.background.content)
    }
}

#Preview {
    InspirationSkeletonView()
        .safeAreaPadding(.horizontal, .space.large)
        .fixedSize(horizontal: false, vertical: true)
        .frame(height: 100, alignment: .top)
        .frame(maxHeight: .infinity, alignment: .top)
}
