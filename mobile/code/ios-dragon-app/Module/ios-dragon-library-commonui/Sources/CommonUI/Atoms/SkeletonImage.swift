//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/11/25.
//

import SwiftUI

public struct SkeletonImage: View {
    public init() {}
    public var body: some View {
        Rectangle()
            .skeletonLoader(shimmerType: .image)
    }
}

#Preview {
    VStack {
        SkeletonImage()
            .frame(width: 375, height: 375)
    }
}
