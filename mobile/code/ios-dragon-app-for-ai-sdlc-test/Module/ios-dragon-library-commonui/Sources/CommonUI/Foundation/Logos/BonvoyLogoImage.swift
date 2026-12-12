//
//  BonvoyLogoImage.swift
//  CommonUI
//
//  Created by Nobel on 2025/9/9.
//

import SwiftUI

public struct BonvoyLogoImage: View {
    public init() {}
    
    public var body: some View {
        Image.bonvoyLogo
    }
}

public extension Image {
    static var bonvoyLogo: Self {
        Image("DragonBonvoyLogo", bundle: .module)
    }
}

#Preview {
    BonvoyLogoImage()
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background {
            Rectangle()
                .fill(Color.gray.gradient.opacity(0.4))
                .ignoresSafeArea()
        }
        .preferredColorScheme(.dark)
}
