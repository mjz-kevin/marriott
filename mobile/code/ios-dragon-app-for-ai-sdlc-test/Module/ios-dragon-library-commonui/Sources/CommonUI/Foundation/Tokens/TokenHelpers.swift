//
//  TokenHelpers.swift
//  CommonUI
//
//  Created by Paul Kim on 4/9/25.
//

import SwiftUI

public extension BinaryFloatingPoint {
    static var space: DesignToken.Spacing<Self>.Type { DesignToken.Spacing<Self>.self }
    static var spaceRole: DesignToken.SpaceRole<Self>.Type { DesignToken.SpaceRole.self }
    static var borderWidth: DesignToken.BorderWidth<Self>.Type { DesignToken.BorderWidth<Self>.self }
    static var borderRadius: DesignToken.BorderRadius<Self>.Type { DesignToken.BorderRadius<Self>.self }
    static var opacity: DesignToken.Opacity<Self>.Type { DesignToken.Opacity<Self>.self }
    static var imageAspectRatio: DesignToken.ImageAspectRatio<Self>.Type { DesignToken.ImageAspectRatio<Self>.self }
}

public enum DesignToken {
    
    public enum Spacing<T: BinaryFloatingPoint> {
        public static var small: T { .init(SpaceToken.spaceSmall.size) }
        public static var medium: T { .init(SpaceToken.spaceMedium.size) }
        public static var demiLarge: T { .init(SpaceToken.spaceDemiLarge.size) }
        public static var demiXLarge: T { .init(SpaceToken.demiXLarge.size) }
        public static var large: T { .init(SpaceToken.spaceLarge.size) }
        public static var xLarge: T { .init(SpaceToken.spaceXLarge.size) }
        public static var xxLarge: T { .init(SpaceToken.spaceXXLarge.size) }
        public static var xxxLarge: T { .init(SpaceToken.spaceXXXLarge.size) }
        public static var jumbo: T { .init(SpaceToken.spaceJumbo.size) }
    }

    public enum SpaceRole<T: BinaryFloatingPoint> {
        public static var appMargin: T { Spacing.xLarge }
        public static var cardMarginDefault: T { Spacing.large }
        public static var cardMarginLarge: T { Spacing.xLarge }
        public static var iconSmall: T { 16 }
        public static var iconDefault: T { 24 }
        public static var iconLarge: T { 32 }
        public static var iconXLarge: T { 48 }
    }
    
    public enum BorderWidth<T: BinaryFloatingPoint> {
        public static var hairline: T { .init(BorderStyleModifier.BorderWidth.borderWidthHairline.width) }
        public static var thin: T { .init(BorderStyleModifier.BorderWidth.borderWidthThin.width) }
        public static var standard: T { .init(BorderStyleModifier.BorderWidth.borderWidthStandard.width) }
        public static var medium: T { .init(BorderStyleModifier.BorderWidth.borderWidthMedium.width) }
        public static var thick: T { .init(BorderStyleModifier.BorderWidth.borderWidthThick.width) }
    }
    
    public enum BorderRadius<T: BinaryFloatingPoint> {
        public static var xxSmall: T { .init(BorderStyleModifier.BorderRadius.borderRadiusXXSmall.radius) }
        public static var xSmall: T { .init(BorderStyleModifier.BorderRadius.borderRadiusXSmall.radius) }
        public static var small: T { .init(BorderStyleModifier.BorderRadius.borderRadiusSmall.radius) }
        public static var medium: T { .init(BorderStyleModifier.BorderRadius.borderRadiusMedium.radius) }
        public static var large: T { .init(BorderStyleModifier.BorderRadius.borderRadiusLarge.radius) }
        public static var xLarge: T { .init(BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius) }
        public static var cardSharp: T { .init(BorderStyleModifier.BorderRadius.borderRadiusCardSharp.radius) }
        public static var cardDefault: T { .init(BorderStyleModifier.BorderRadius.borderRadiusCardDefault.radius) }
        public static var cardSmall: T { .init(BorderStyleModifier.BorderRadius.borderRadiusCardSmall.radius) }
        public static var circle: T { .init(BorderStyleModifier.BorderRadius.borderRadiusCircle(radius: .infinity).radius) }
    }

    public enum Opacity<T: BinaryFloatingPoint> {
        public static var p07: T { .init(Color.Opacity.opacity07.rawValue) }
        public static var p10: T { .init(Color.Opacity.opacity10.rawValue) }
        public static var p20: T { .init(Color.Opacity.opacity20.rawValue) }
        public static var p30: T { .init(Color.Opacity.opacity30.rawValue) }
        public static var p40: T { .init(Color.Opacity.opacity40.rawValue) }
        public static var p50: T { .init(Color.Opacity.opacity50.rawValue) }
    }

    public enum ImageAspectRatio<T: BinaryFloatingPoint> {
        /// 1 : 1
        public static var square: T { 1 }
        /// 2.35 : 1
        public static var extraWide: T { 2.35 }
        /// 5 : 4
        public static var fiveFour: T { 1.25 }
        /// 16 : 9
        public static var sixteenNine: T { 16 / 9 }
        /// 1 : 2
        public static var oneTwo: T { 0.5 }
    }
    
}


#Preview {
    
    Rectangle()
        .fill(.blue)
        .aspectRatio(.imageAspectRatio.fiveFour, contentMode: .fit)
        .cornerRadius(.borderRadius.circle)
        .opacity(.opacity.p40)
}
