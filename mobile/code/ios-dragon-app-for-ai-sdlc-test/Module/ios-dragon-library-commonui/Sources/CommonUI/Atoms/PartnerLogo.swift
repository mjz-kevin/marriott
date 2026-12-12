//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/9/25.
//

import SwiftUI

public enum PartnerLogoSize {
    case small
    case large
}

public struct PartnerLogo: View {
    @Environment(\.colorTheme) var colorTheme
    
    var size: PartnerLogoSize = .small
    var isWhiteRingVisible: Bool = true
    var image: Image
    
    public init(size: PartnerLogoSize = .small, isWhiteRingVisible: Bool = true, image: Image) {
        self.size = size
        self.isWhiteRingVisible = isWhiteRingVisible
        self.image = image
    }
    
    public var body: some View {
        StandardCard(cardType: .type5()) {
            image
                .resizable()
                .aspectRatio(contentMode: .fit)
                .padding(isWhiteRingVisible ? (size == .small ? 6 : 8) : 0)
                .frame(width: size == .small ? SpaceToken.spaceXXLarge.size : 64)
                .overlay {
                    Circle()
                        .stroke(isWhiteRingVisible ? colorTheme.backgroundColor.cardBackground.colorValue : .clear, lineWidth: size == .small ? 12 : 16)
                }
        }
        .clipShape(Circle())
    }
}

#Preview {
    VStack {
        PartnerLogo(size: .large, isWhiteRingVisible: true, image: Image("MGMIcon", bundle: .module))
        PartnerLogo(size: .large, isWhiteRingVisible: false, image: Image("MGMIcon", bundle: .module))
        PartnerLogo(size: .small, isWhiteRingVisible: true, image: Image("MGMIcon", bundle: .module))
        PartnerLogo(size: .small, isWhiteRingVisible: false, image: Image("MGMIcon", bundle: .module))
    }
    .previewLocale()
}
