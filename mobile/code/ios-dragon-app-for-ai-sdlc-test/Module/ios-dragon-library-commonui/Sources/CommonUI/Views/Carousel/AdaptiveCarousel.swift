//
//  AdaptiveCarousel.swift
//  CommonUI
//
//  Created by Tao on 2026/4/28.
//  

import SwiftUI

public struct AdaptiveCarousel<Content: View>: View {
    @Environment(\.isCarouselViewAligned) var isCarouselViewAligned
    
    let isInfinity: Bool
    let alignment: VerticalAlignment
    let spacing: CGFloat
    let content: Content
    
    public init(
        isInfinity: Bool,
        alignment: VerticalAlignment = .center,
        spacing: CGFloat = .space.medium,
        @ViewBuilder content: () -> Content
    ) {
        self.isInfinity = isInfinity
        self.alignment = alignment
        self.spacing = spacing
        self.content = content()
    }
    
    public var body: some View {
        if isInfinity {
            Carousel(alignment: alignment, spacing: spacing) {
                content
            }
        } else {
            let scrollView = ScrollView(.horizontal) {
                HStack(alignment: alignment, spacing: spacing) {
                    content
                }
                .scrollTargetLayout()
            }
            
            if isCarouselViewAligned {
                scrollView
                    .scrollTargetBehavior(.viewAligned)
            } else {
                scrollView
            }
        }
    }
}

#Preview {
    @Previewable @State var isInfinity: Bool = true
    @Previewable @State var isCarouselViewAligned: Bool = true
    
    VStack {
        AdaptiveCarousel(isInfinity: isInfinity) {
            ForEach(0..<10) { index in
                Text("\(index)")
                    .frame(height: 200 + 20 * CGFloat(index))
                    .containerRelativeFrame(.horizontal)
                    .background(.gray)
            }
        }
        .environment(\.isCarouselViewAligned, isCarouselViewAligned)
        .background(.orange)
        
        Toggle("isInfinity", isOn: $isInfinity)
        Toggle("isCarouselViewAligned", isOn: $isCarouselViewAligned)
    }

}



