//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/7/25.
//

import SwiftUI

public struct CarouselDotsIndicator: View {
    
    public let count: Int
    public var selection: Int
    public let style: AnyShapeStyle
    
    private let maxDots = 5
    
    public init(count: Int, selection: Int, style: any ShapeStyle = .theme.background.actionInverse) {
        self.count = count
        self.selection = selection
        self.style = AnyShapeStyle(style)
    }

    public var body: some View {
        HStack(space: .spaceSmall) {
            ForEach(0..<displayedDotsCount, id: \.self) { dotIndex in
                Circle()
                    .frame(
                        width: isDotActive(dotIndex) ? 5 : SpaceToken.spaceSmall.size,
                        height: isDotActive(dotIndex) ? 5 : SpaceToken.spaceSmall.size
                    )
                    .foregroundStyle(style)
                    .opacity(isDotActive(dotIndex) ? 1 : 0.7)
                    .accessibilityIdentifier("carouselDot")
                    .animation(.easeInOut(duration: 0.3), value: selection)
            }
        }
    }
    
    private var displayedDotsCount: Int {
        min(count, maxDots)
    }
    
    private func isDotActive(_ dotIndex: Int) -> Bool {
        if count <= maxDots {
            return dotIndex == selection
        } else {
            return dotIndex == mappedDotIndex(for: selection)
        }
    }
    
    /// For example: 10 images → 5 dots
    /// - Image 0 → Dot 0 (1st image)
    /// - Image 1 → Dot 1 (2nd image)
    /// - Images 2-7 → Dot 2 (middle)
    /// - Image 8 → Dot 3 (second-to-last image)
    /// - Image 9 → Dot 4 (last image)
    private func mappedDotIndex(for imageIndex: Int) -> Int {
        if imageIndex == 0 {
            return 0
        } else if imageIndex == 1 {
            return 1
        } else if imageIndex == count - 2 {
            return 3
        } else if imageIndex == count - 1 {
            return 4
        } else {
            return 2
        }
    }
}

#Preview {
    VStack {
        CarouselDotsIndicator(count: 5, selection: 2)
    }
    .background(Color.black)
}
