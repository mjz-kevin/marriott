//
//  BrandsSkeletonView.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/10/13.
//

import SwiftUI
import CommonUI

struct BrandsSkeletonView: View {
    var body: some View {
        VStack(alignment: .leading, space: .spaceLarge) {
            VStack {
                SkeletonText(size: .medium, length: .eigth)
                HStack {
                    ForEach(0..<2) { _ in
                        SkeletonImage()
                            .aspectRatio(1.8, contentMode: .fit)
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
                .frame(height: 156, alignment: .leading)
            }
            .fixedSize(horizontal: true, vertical: false)
            .safeAreaPadding(.leading, .space.large)
            .containerRelativeFrame(.horizontal, alignment: .leading)
            
            VStack {
                SkeletonText(size: .small, length: .half)
                SkeletonText(size: .small, length: .full)
                SkeletonText(size: .small, length: .full)
                SkeletonText(size: .small, length: .full)
            }
            .padding(.horizontal, with: .spaceLarge)
            .padding(.vertical, with: .spaceLarge)
            .background(.theme.background.card)
            
            
            ForEach(0..<2) { _ in
                VStack {
                    HStack {
                        SkeletonText(size: .small, length: .eigth)
                        SkeletonText(size: .small, length: .full)
                    }
                    .safeAreaPadding(.horizontal, .space.large)
                    
                    HStack(spacing: 20) {
                        ForEach(0..<5) { _ in
                            SkeletonImage()
                                .frame(width: 90, height: 60)
                        }
                    }
                    .frame(width: 114, height: 80)
                    .background {
                        RoundedRectangle(cornerRadius: .borderRadius.cardDefault)
                            .fill(.theme.background.card)
                    }
                    
                    SkeletonImage()
                        .aspectRatio(1.5, contentMode: .fit)
                        .overlay(alignment: .bottom) {
                            VStack {
                                SkeletonText(size: .medium, length: .quarter)
                                SkeletonText(size: .medium, length: .full)
                                SkeletonText(size: .large, length: .full)
                            }
                            .padding(.all, with: .spaceLarge)
                        }
                }
            }
            .padding(.bottom, with: .spaceLarge)
        }
        .safeAreaPadding(.top, .space.large)
        .background(.theme.background.base)
        .containerRelativeFrame(.horizontal, alignment: .leading)
        .fixedSize(horizontal: false, vertical: true)
        .containerRelativeFrame(.vertical, alignment: .top)
    }
}

#Preview {
    BrandsSkeletonView()
        
//        .safeAreaPadding(.horizontal, .space.large)
//        .fixedSize(horizontal: false, vertical: true)
//        .frame(height: 100, alignment: .top)
//        .frame(maxHeight: .infinity, alignment: .top)
}

