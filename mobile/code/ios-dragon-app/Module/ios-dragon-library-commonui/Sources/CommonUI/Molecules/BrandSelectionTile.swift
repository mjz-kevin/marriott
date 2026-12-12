//
//  BrandSelectionTile.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/15/25.
//

import SwiftUI

public enum BrandTierState {
    case `default`
    case selected
    case unavailable
}

public struct BrandSelectionTile: View {
    @Environment(\.colorTheme) var colorTheme
    
    public init(logo: BrandLogo, state: BrandTierState = .default) {
        self.logo = logo
        self.state = state
    }
    
    var logo: BrandLogo
    var state: BrandTierState = .default
    
    public var body: some View {
        BrandLogoImage(
            logo,
            layout: .threeByTwo,
            renderingMode: .template(state == .unavailable ? AnyShapeStyle(.theme.icon.disabled) : AnyShapeStyle(.theme.icon.default))
        )
        .frame(width: 64)
        .padding(.space.large)
        .frame(height: 80)
        .frame(maxWidth: .infinity)
        .background(state == .unavailable ? colorTheme.backgroundColor.baseBackground.colorValue : .clear)
        .border(color: state == .selected ? colorTheme.borderColor.actionBorder.colorValue : colorTheme.borderColor.cardBorderDefault.colorValue, borderStyle: .borderStyleSolid, borderWidth: .borderWidthThin, borderRadius: .borderRadiusMedium)
        .clipped()
    }
}

#Preview {
    VStack {
        VStack {
            BrandSelectionTile(logo: BrandLogo.stRegis)
            BrandSelectionTile(logo: BrandLogo.stRegis, state: .selected)
            BrandSelectionTile(logo: BrandLogo.stRegis, state: .unavailable)
        }
        .frame(width: 200)
        
        VStack {
            HStack {
                BrandSelectionTile(logo: BrandLogo.edition, state: .selected)
                BrandSelectionTile(logo: BrandLogo.theRitzCarlton)
                BrandSelectionTile(logo: BrandLogo.theLuxuryCollection)
            }
            HStack {
                BrandSelectionTile(logo: BrandLogo.stRegis, state: .selected)
                BrandSelectionTile(logo: BrandLogo.jwMarriott, state: .selected)
                BrandSelectionTile(logo: BrandLogo.wHotels, state: .unavailable)
            }
        }
    }
    .safeAreaPadding(.spaceRole.appMargin)
}
