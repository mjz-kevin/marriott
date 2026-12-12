//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Nobel on 2025/7/21.
//

import SwiftUI

public struct CarouselNumberIndicator: View {
    let count: Int
    var selection: Int
    
    public init(count: Int, selection: Int) {
        self.count = count
        self.selection = selection
    }
    
    public var body: some View {
        // Ensure selection is within valid range
        if selection >= 0 && selection < count {
            HStack(space: .spaceSmall) {
                Image(icon: .system(type: .photo_gallery))
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(width: 12, height: 12)
                Text("\(selection + 1)/\(count)")
                    .textStyle(.bodyExtraSmall)
            }
            .foregroundStyle(.theme.text.defaultInverse)
            .frame(height: 32)
            .padding(.horizontal, .space.medium)
            .background {
                RoundedRectangle(cornerRadius: .borderRadius.medium)
                    .fill(.theme.solidOverlay.blur)
            }
        }
    }
}

#Preview {
    CarouselNumberIndicator(count: 5, selection: 2)
}
