//
//  File.swift
//  Common
//
//  Created by Alan Downs on 10/2/24.
//

import SwiftUI

/// Color tokens that are outlined in:  https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=329-13265&m=dev
/// Catagories are namespaced within the ColorPaletteToken enum
public enum ColorPaletteToken {
    public enum Standard: String, CaseIterable, ColorTokenBridgeable {
        case base10 = "base-10"
        case base20 = "base-20"
        case accent10 = "accent-10"
        case accent20 = "accent-20"
        case neutral10 = "neutral-10"
        case neutral20 = "neutral-20"
        case neutral30 = "neutral-30"
        case neutral40 = "neutral-40"
        case neutral50 = "neutral-50"
        case neutral00 = "neutral-00"
        case bonvoyWhiteLight = "bonvoy-white-light"
        case bonvoyWhiteDark = "bonvoy-white-dark"
    }
    
    public enum Supplemental: String, ColorTokenBridgeable {
        case neutral35 = "neutral-35"
        case neutral45 = "neutral-45"
        case neutral55 = "neutral-55"
        case alert10 = "alert-10"
        case alert20 = "alert-20"
        case alert30 = "alert-30"
        case alert35 = "alert-35"
        case alert40 = "alert-40"
        case alert45 = "alert-45"
        case alert50 = "alert-50"
        case alert55 = "alert-55"
    }
    
    public enum LoyaltySolid: String, ColorTokenBridgeable {
        case memberSolid = "member-solid"
        case memberSolidAlt = "member-solidAlt"
        case memberSilver = "member-silver"
        case goldSolid = "gold-solid"
        case platinumSolid = "platinum-solid"
        case titaniumSolid = "titanium-solid"
        case titaniumSolidAlt = "titanium-solidAlt"
        case ambassadorSolid = "ambassador-solid"
    }
    
    public enum LoyaltyGradient: String, ColorTokenBridgeable {
        case memberLight = "member-light"
        case memberMiddle = "member-middle"
        case memberDark = "member-dark"
        case silverLight = "silver-light"
        case silverMiddle = "silver-middle"
        case silverDark = "silver-dark"
        case goldLight = "gold-light"
        case goldMiddle = "gold-middle"
        case goldDark = "gold-dark"
        case platinumLight = "platinum-light"
        case platinumMiddle = "platinum-middle"
        case platinumDark = "platinum-dark"
        case titaniumLight = "titanium-light"
        case titaniumMiddle = "titanium-middle"
        case titaniumDark = "titanium-dark"
        case ambassadorLight = "ambassador-light"
        case ambassadorMiddle = "ambassador-middle"
        case ambassadorDark = "ambassador-dark"
    }
    
    public enum LoyaltyHighlight: String, ColorTokenBridgeable {
        case memberHighlight = "member-highlight"
        case silverHighlight = "silver-highlight"
        case goldHighlight = "gold-highlight"
        case platinumHighlight = "platinum-highlight"
        case titaniumHighlight = "titanium-highlight"
        case ambassadorHighlight = "ambassador-highlight"
    }

    public enum LoyaltyActionBackground: String, ColorTokenBridgeable {
        case member = "loyalty-action-member"
        case silver = "loyalty-action-silver"
        case gold = "loyalty-action-gold"
        case platinum = "loyalty-action-platinum"
        case titanium = "loyalty-action-titanium"
        case ambassador = "loyalty-action-ambassador"
    }
}

public extension Color {
    static let standard: Standard = .init()
    static let supplemental: Supplemental = .init()
    static let loyaltySolid: LoyaltySolid = .init()
    static let loyaltyHighlight: LoyaltyHighlight = .init()
    static let loyaltyActionBackground: LoyaltyActionBackground = .init()
    static let loyaltyGradient: LoyaltyGradient = .init()

    struct Standard: Sendable {
        public let base10: Color = ColorPaletteToken.Standard.base10.colorValue
        public let base20: Color = ColorPaletteToken.Standard.base20.colorValue
        public let accent10: Color = ColorPaletteToken.Standard.accent10.colorValue
        public let accent20: Color = ColorPaletteToken.Standard.accent20.colorValue
        public let neutral10: Color = ColorPaletteToken.Standard.neutral10.colorValue
        public let neutral20: Color = ColorPaletteToken.Standard.neutral20.colorValue
        public let neutral30: Color = ColorPaletteToken.Standard.neutral30.colorValue
        public let neutral40: Color = ColorPaletteToken.Standard.neutral40.colorValue
        public let neutral50: Color = ColorPaletteToken.Standard.neutral50.colorValue
        public let neutral00: Color = ColorPaletteToken.Standard.neutral00.colorValue
    }
    
    struct Supplemental: Sendable {
        public let neutral35 =  ColorPaletteToken.Supplemental.neutral35.colorValue
        public let neutral45 = ColorPaletteToken.Supplemental.neutral45.colorValue
        public let neutral55 = ColorPaletteToken.Supplemental.neutral55.colorValue
        public let alert10 = ColorPaletteToken.Supplemental.alert10.colorValue
        public let alert20 = ColorPaletteToken.Supplemental.alert20.colorValue
        public let alert30 = ColorPaletteToken.Supplemental.alert30.colorValue
        public let alert35 = ColorPaletteToken.Supplemental.alert35.colorValue
        public let alert40 = ColorPaletteToken.Supplemental.alert40.colorValue
        public let alert45 = ColorPaletteToken.Supplemental.alert45.colorValue
        public let alert50 = ColorPaletteToken.Supplemental.alert50.colorValue
        public let alert55 = ColorPaletteToken.Supplemental.alert55.colorValue
    }
    
    struct LoyaltySolid: Sendable {
        public let memberSolid: Color = ColorPaletteToken.LoyaltySolid.memberSolid.colorValue
        public let memberSolidAt: Color = ColorPaletteToken.LoyaltySolid.memberSolidAlt.colorValue
        public let memberSilver: Color = ColorPaletteToken.LoyaltySolid.memberSilver.colorValue
        public let goldSolid: Color = ColorPaletteToken.LoyaltySolid.goldSolid.colorValue
        public let platinumSolid: Color = ColorPaletteToken.LoyaltySolid.platinumSolid.colorValue
        public let titaniumSolid: Color = ColorPaletteToken.LoyaltySolid.titaniumSolid.colorValue
        public let titaniumSolidAlt: Color = ColorPaletteToken.LoyaltySolid.titaniumSolidAlt.colorValue
        public let ambassadorSolid: Color = ColorPaletteToken.LoyaltySolid.ambassadorSolid.colorValue
    }
    
    struct LoyaltyHighlight: Sendable {
        public let memberHighlight: Color = ColorPaletteToken.LoyaltyHighlight.memberHighlight.colorValue
        public let silverHighlight: Color = ColorPaletteToken.LoyaltyHighlight.silverHighlight.colorValue
        public let goldHighlight: Color = ColorPaletteToken.LoyaltyHighlight.goldHighlight.colorValue
        public let platinumHighlight: Color = ColorPaletteToken.LoyaltyHighlight.platinumHighlight.colorValue
        public let titaniumHighlight: Color = ColorPaletteToken.LoyaltyHighlight.titaniumHighlight.colorValue
        public let ambassadorHighlight: Color = ColorPaletteToken.LoyaltyHighlight.ambassadorHighlight.colorValue
    }

    struct LoyaltyActionBackground: Sendable {
        public let member: Color = ColorPaletteToken.LoyaltyActionBackground.member.colorValue
        public let silver: Color = ColorPaletteToken.LoyaltyActionBackground.silver.colorValue
        public let gold: Color = ColorPaletteToken.LoyaltyActionBackground.gold.colorValue
        public let platinum: Color = ColorPaletteToken.LoyaltyActionBackground.platinum.colorValue
        public let titanium: Color = ColorPaletteToken.LoyaltyActionBackground.titanium.colorValue
        public let ambassador: Color = ColorPaletteToken.LoyaltyActionBackground.ambassador.colorValue
    }
    
    struct LoyaltyGradient: Sendable {
        public let memberLight: Color = ColorPaletteToken.LoyaltyGradient.memberLight.colorValue
        public let memberMiddle: Color = ColorPaletteToken.LoyaltyGradient.memberMiddle.colorValue
        public let memberDark: Color = ColorPaletteToken.LoyaltyGradient.memberDark.colorValue
        public let silverLight: Color = ColorPaletteToken.LoyaltyGradient.silverLight.colorValue
        public let silverMiddle: Color = ColorPaletteToken.LoyaltyGradient.silverMiddle.colorValue
        public let silverDark: Color = ColorPaletteToken.LoyaltyGradient.silverDark.colorValue
        public let goldLight: Color = ColorPaletteToken.LoyaltyGradient.goldLight.colorValue
        public let goldMiddle: Color = ColorPaletteToken.LoyaltyGradient.goldMiddle.colorValue
        public let goldDark: Color = ColorPaletteToken.LoyaltyGradient.goldDark.colorValue
        public let platinumLight: Color = ColorPaletteToken.LoyaltyGradient.platinumLight.colorValue
        public let platinumMiddle: Color = ColorPaletteToken.LoyaltyGradient.platinumMiddle.colorValue
        public let platinumDark: Color = ColorPaletteToken.LoyaltyGradient.platinumDark.colorValue
        public let titaniumLight: Color = ColorPaletteToken.LoyaltyGradient.titaniumLight.colorValue
        public let titaniumMiddle: Color = ColorPaletteToken.LoyaltyGradient.titaniumMiddle.colorValue
        public let titaniumDark: Color = ColorPaletteToken.LoyaltyGradient.titaniumDark.colorValue
        public let ambassadorLight: Color = ColorPaletteToken.LoyaltyGradient.ambassadorLight.colorValue
        public let ambassadorMiddle: Color = ColorPaletteToken.LoyaltyGradient.ambassadorMiddle.colorValue
        public let ambassadorDark: Color = ColorPaletteToken.LoyaltyGradient.ambassadorDark.colorValue
    }
    
}
