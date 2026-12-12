//
//  BrandStyle.swift
//  CommonUI
//
//  Created by Paul Kim on 4/2/25.
//

import SwiftUI

public struct BrandStyle: ShapeStyle {

    private let brandColor: Color.HotelBrand.BrandColor
    private let fallbackThemeStyle: ThemeStyleBridgeable

    public init(brandColor: Color.HotelBrand.BrandColor, fallbackThemeStyle: ThemeStyleBridgeable) {
        self.brandColor = brandColor
        self.fallbackThemeStyle = fallbackThemeStyle
    }

    public func resolve(in environment: EnvironmentValues) -> some ShapeStyle {
        if let brand = environment.hotelBrand {
            return AnyShapeStyle(brand.category(brandColor))
        } else {
            let theme = environment.colorTheme
            return AnyShapeStyle(fallbackThemeStyle.resolve(in: theme))
        }
    }
}

// TODO: verify fallbacks
extension BrandStyle {
    public static var actionBackground: BrandStyle {
        BrandStyle(brandColor: .brandActionBackground, fallbackThemeStyle: ThemeStyleToken.Background.action)
    }
    public static var actionReverse: BrandStyle {
        BrandStyle(brandColor: .brandActionReverse, fallbackThemeStyle: ThemeStyleToken.Background.actionInverse)
    }
    public static var icon: BrandStyle {
        BrandStyle(brandColor: .brandIcon, fallbackThemeStyle: ThemeStyleToken.Icon.default)
    }
    public static var textLink: BrandStyle {
        BrandStyle(brandColor: .brandTextLink, fallbackThemeStyle: ThemeStyleToken.Text.alternate)
    }
    public static var background: BrandStyle {
        BrandStyle(brandColor: .brandBackground, fallbackThemeStyle: ThemeStyleToken.Background.base)
    }
}

public extension ShapeStyle where Self == BrandStyle {
    static var brand: BrandStyle.Type { BrandStyle.self }
}


#Preview {

    HStack {
        VStack {
            Text("Action Background")
                .foregroundStyle(.brand.actionBackground)
            Text("Action Reverse")
                .foregroundStyle(.brand.actionReverse)
            Text("Icon")
                .foregroundStyle(.brand.icon)
            Text("Text Link")
                .foregroundStyle(.brand.textLink)
            Text("Background")
                .foregroundStyle(.brand.background)
        }
    }
    .environment(\.hotelBrand, .autographCollection)
    .previewLocale()

}
