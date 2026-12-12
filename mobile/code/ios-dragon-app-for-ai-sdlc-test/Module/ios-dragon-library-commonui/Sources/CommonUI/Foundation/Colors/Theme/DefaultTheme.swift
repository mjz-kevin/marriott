//
//  File.swift
//  Common
//
//  Created by Alan Downs on 10/4/24.
//

import SwiftUI

/// Default theme as specified in the Color Roles outlined in https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=329-13265&m=dev.  Utilizes color tokens for the values
public struct DefaultTheme: Theme {
    public var backgroundColor: any BackgroundColor
    public var iconColor: any IconColor
    public var uiElementsColor: any UIElementsColor
    public var textColor: any TextColor
    public var borderColor: any BorderColor
    public var loyaltyGradient: any LoyaltyGradient
    public var solidOverlayColor: any SolidOverlayColor
    public var gradientOverlay: any GradientOverlay
    public var errorAttentionSuccessColor: any ErrorAttentionSuccessColor
    
    public init() {
        backgroundColor = DefaultBackgroundColor()
        iconColor = DefaultIconColor()
        uiElementsColor = DefaultUIElementsColor()
        textColor = DefaultTextColor()
        borderColor = DefaultBorderColor()
        loyaltyGradient = DefaultLoyaltyGradient()
        solidOverlayColor = DefaultSolidOverlayColor()
        gradientOverlay = DefaultGradientOverlay()
        errorAttentionSuccessColor = DefaultErrorAttentionSuccessColor()
    }

    public struct DefaultBackgroundColor: BackgroundColor {
        public var baseBackground: any UnifiedColorSchemeColor
        public var baseBackgroundInverse: any UnifiedColorSchemeColor
        public var contentBackground: any UnifiedColorSchemeColor
        public var contentBackgroundInverse: any UnifiedColorSchemeColor
        public var cardBackground: any UnifiedColorSchemeColor
        public var navBackground: any UnifiedColorSchemeColor
        public var headerBackground: any UnifiedColorSchemeColor
        public var headerBackgroundInverse: any UnifiedColorSchemeColor
        public var actionBackground: any UnifiedColorSchemeColor
        public var actionBackgroundInverse: any UnifiedColorSchemeColor
        public var actionBackgroundReverse: any UnifiedColorSchemeColor
        public var actionSecondary: any UnifiedColorSchemeColor
        public var actionTertiary: any UnifiedColorSchemeColor
        public var actionDisabled: any UnifiedColorSchemeColor
        public var messageBackground: any UnifiedColorSchemeColor
        public var messageBackgroundError: any UnifiedColorSchemeColor
        public var bonvoyWhite: any UnifiedColorSchemeColor
        
        public init() {
            baseBackground = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral10, darkColorToken: ColorPaletteToken.Supplemental.neutral55)
            baseBackgroundInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base10, darkColorToken: ColorPaletteToken.Standard.base10)
            contentBackground = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base20, darkColorToken: ColorPaletteToken.Standard.neutral50)
            contentBackgroundInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base10, darkColorToken: ColorPaletteToken.Standard.base10)
            cardBackground = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base20, darkColorToken: ColorPaletteToken.Standard.neutral50)
            navBackground = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base20, darkColorToken: ColorPaletteToken.Standard.neutral50)
            headerBackground = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base20, darkColorToken: ColorPaletteToken.Standard.neutral50)
            headerBackgroundInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base10, darkColorToken: ColorPaletteToken.Standard.base10)
            actionBackground = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base10, darkColorToken: ColorPaletteToken.Standard.base20)
            actionBackgroundInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base20, darkColorToken: ColorPaletteToken.Standard.base20)
            actionBackgroundReverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base20, darkColorToken: ColorPaletteToken.Standard.base10)
            actionSecondary = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral30, darkColorToken: ColorPaletteToken.Standard.neutral40)
            actionTertiary = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral20, darkColorToken: ColorPaletteToken.Supplemental.neutral45)
            actionDisabled = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral30, darkColorToken: ColorPaletteToken.Standard.neutral40)
            messageBackground = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base10, darkColorToken: ColorPaletteToken.Standard.base20)
            messageBackgroundError = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert10, darkColorToken: ColorPaletteToken.Supplemental.alert10)
            bonvoyWhite = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.bonvoyWhiteLight, darkColorToken: ColorPaletteToken.Standard.bonvoyWhiteDark)
        }
    }
    
    public struct DefaultIconColor: IconColor {
        public var iconDefault: any UnifiedColorSchemeColor
        public var iconDefaultInverse: any UnifiedColorSchemeColor
        public var iconAlt: any UnifiedColorSchemeColor
        public var iconAltInverse: any UnifiedColorSchemeColor
        public var iconDecorative: any UnifiedColorSchemeColor
        public var iconDecorativeInverse: any UnifiedColorSchemeColor
        public var iconAction: any UnifiedColorSchemeColor
        public var iconActionInverse: any UnifiedColorSchemeColor
        public var iconActionAlt: any UnifiedColorSchemeColor
        public var iconActionAltInverse: any UnifiedColorSchemeColor
        public var iconActionSuccess: any UnifiedColorSchemeColor
        public var iconActionSuccessInverse: any UnifiedColorSchemeColor
        public var iconDisabled: any UnifiedColorSchemeColor
        public var iconDisabledInverse: any UnifiedColorSchemeColor
        public var iconBasic: any UnifiedColorSchemeColor
        public var iconSilver: any UnifiedColorSchemeColor
        public var iconGold: any UnifiedColorSchemeColor
        public var iconPlatinum: any UnifiedColorSchemeColor
        public var iconTitanium: any UnifiedColorSchemeColor
        public var iconAmbassador: any UnifiedColorSchemeColor
        
        public init() {
            iconDefault = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base10, darkColorToken: ColorPaletteToken.Standard.base20)
            iconDefaultInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base20, darkColorToken: ColorPaletteToken.Standard.base20)
            iconAlt = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral40, darkColorToken: ColorPaletteToken.Supplemental.neutral35)
            iconAltInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.neutral35, darkColorToken: ColorPaletteToken.Supplemental.neutral35)
            iconDecorative = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.accent10, darkColorToken: ColorPaletteToken.Standard.accent10)
            iconDecorativeInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.accent10, darkColorToken: ColorPaletteToken.Standard.accent10)
            iconAction = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base10, darkColorToken: ColorPaletteToken.Standard.base20)
            iconActionInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base20, darkColorToken: ColorPaletteToken.Standard.base10)
            iconActionAlt = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.accent20, darkColorToken: ColorPaletteToken.Standard.accent10)
            iconActionAltInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.accent10, darkColorToken: ColorPaletteToken.Standard.accent10)
            iconActionSuccess = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert50, darkColorToken: ColorPaletteToken.Supplemental.alert55)
            iconActionSuccessInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert55, darkColorToken: ColorPaletteToken.Supplemental.alert55)
            iconDisabled = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral30, darkColorToken: ColorPaletteToken.Supplemental.neutral35)
            iconDisabledInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.neutral35, darkColorToken: ColorPaletteToken.Supplemental.neutral35)
            iconBasic = UnifiedColor(lightColorToken: ColorPaletteToken.LoyaltySolid.memberSolid, darkColorToken: ColorPaletteToken.LoyaltyGradient.memberLight)
            iconSilver = UnifiedColor(lightColorToken: ColorPaletteToken.LoyaltySolid.memberSilver, darkColorToken: ColorPaletteToken.LoyaltyGradient.silverLight)
            iconGold = UnifiedColor(lightColorToken: ColorPaletteToken.LoyaltySolid.goldSolid, darkColorToken: ColorPaletteToken.LoyaltyGradient.goldLight)
            iconPlatinum = UnifiedColor(lightColorToken: ColorPaletteToken.LoyaltySolid.platinumSolid, darkColorToken: ColorPaletteToken.LoyaltyGradient.platinumLight)
            iconTitanium = UnifiedColor(lightColorToken: ColorPaletteToken.LoyaltySolid.titaniumSolid, darkColorToken: ColorPaletteToken.LoyaltySolid.titaniumSolidAlt)
            iconAmbassador = UnifiedColor(lightColorToken: ColorPaletteToken.LoyaltySolid.ambassadorSolid, darkColorToken: ColorPaletteToken.LoyaltyGradient.ambassadorLight)
        }
    }
    
    public struct DefaultUIElementsColor: UIElementsColor {
        public var separator: any UnifiedColorSchemeColor
        public var separatorInverse: any UnifiedColorSchemeColor
        public var divider: any UnifiedColorSchemeColor
        public var dividerInverse: any UnifiedColorSchemeColor
        public var knob: any UnifiedColorSchemeColor
        public var knobInverse: any UnifiedColorSchemeColor
        public var switchTrackOn: any UnifiedColorSchemeColor
        public var switchTrackOff: any UnifiedColorSchemeColor
        public var textField: any UnifiedColorSchemeColor
        public var textFieldInverse: any UnifiedColorSchemeColor
        public var badgeIndicator: any UnifiedColorSchemeColor
        
        public init() {
            separator = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral40, darkColorToken: ColorPaletteToken.Standard.neutral40)
            separatorInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral40, darkColorToken: ColorPaletteToken.Standard.neutral40)
            divider = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral20, darkColorToken: ColorPaletteToken.Supplemental.neutral45)
            dividerInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base20, darkColorToken: ColorPaletteToken.Standard.base20)
            knob = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base20, darkColorToken: ColorPaletteToken.Standard.base20)
            knobInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral50, darkColorToken: ColorPaletteToken.Standard.neutral50)
            switchTrackOn = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base10, darkColorToken: ColorPaletteToken.Standard.accent10)
            switchTrackOff = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral30, darkColorToken: ColorPaletteToken.Standard.neutral40)
            textField = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral30, darkColorToken: ColorPaletteToken.Standard.neutral30)
            textFieldInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral30, darkColorToken: ColorPaletteToken.Standard.neutral30)
            badgeIndicator = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert30, darkColorToken: ColorPaletteToken.Supplemental.alert35)
        }
    }
    
    public struct DefaultTextColor: TextColor {
        public var defaultText: any UnifiedColorSchemeColor
        public var defaultTextInverse: any UnifiedColorSchemeColor
        public var defaultTextReverse: any UnifiedColorSchemeColor
        public var alternateText: any UnifiedColorSchemeColor
        public var alternateTextInverse: any UnifiedColorSchemeColor
        public var errorText: any UnifiedColorSchemeColor
        public var attentionText: any UnifiedColorSchemeColor
        public var successText: any UnifiedColorSchemeColor
        public var navDisabledText: any UnifiedColorSchemeColor
        public var toastButtonText: any UnifiedColorSchemeColor
        
        public init() {
            defaultText = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base10, darkColorToken: ColorPaletteToken.Standard.base20)
            defaultTextInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base20, darkColorToken: ColorPaletteToken.Standard.base20)
            defaultTextReverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base20, darkColorToken: ColorPaletteToken.Standard.base10)
            alternateText = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral40, darkColorToken: ColorPaletteToken.Supplemental.neutral35)
            alternateTextInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.neutral35, darkColorToken: ColorPaletteToken.Supplemental.neutral35)
            errorText = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert30, darkColorToken: ColorPaletteToken.Supplemental.alert35)
            attentionText = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert40, darkColorToken: ColorPaletteToken.Supplemental.alert45)
            successText = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert50, darkColorToken: ColorPaletteToken.Supplemental.alert55)
            navDisabledText = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral30, darkColorToken: ColorPaletteToken.Supplemental.neutral35)
            toastButtonText = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert45, darkColorToken: ColorPaletteToken.Supplemental.alert40)
        }
    }
    
    public struct DefaultBorderColor: BorderColor {
        public var borderDefault: any UnifiedColorSchemeColor
        public var borderAlternate: any UnifiedColorSchemeColor
        public var cardBorderDefault: any UnifiedColorSchemeColor
        public var actionBorder: any UnifiedColorSchemeColor
        public var actionBorderInverse: any UnifiedColorSchemeColor
        public var messageBorderError: any UnifiedColorSchemeColor
        public var messageBorderAttention: any UnifiedColorSchemeColor
        
        public init() {
            borderDefault = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral30, darkColorToken: ColorPaletteToken.Standard.neutral40)
            borderAlternate = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral30, darkColorToken: ColorPaletteToken.Supplemental.neutral35)
            cardBorderDefault = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.neutral20, darkColorToken: ColorPaletteToken.Supplemental.neutral45)
            actionBorder = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base10, darkColorToken: ColorPaletteToken.Standard.base20)
            actionBorderInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Standard.base20, darkColorToken: ColorPaletteToken.Standard.base20)
            messageBorderError = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert10, darkColorToken: ColorPaletteToken.Supplemental.alert35)
            messageBorderAttention = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert40, darkColorToken: ColorPaletteToken.Supplemental.alert45)
        }
    }
    
    public struct DefaultLoyaltyGradient: LoyaltyGradient {
        public var memberGradient: LinearGradient
        public var memberGradientInverse: LinearGradient
        public var silverGradient: LinearGradient
        public var silverGradientInverse: LinearGradient
        public var goldGradient: LinearGradient
        public var goldGradientInverse: LinearGradient
        public var platinumGradient: LinearGradient
        public var platinumGradientInverse: LinearGradient
        public var titaniumGradient: LinearGradient
        public var titaniumGradientInverse: LinearGradient
        public var ambassadorGradient: LinearGradient
        public var ambassadorGradientInverse: LinearGradient
        
        public init() {
            memberGradient = LinearGradient(
                stops: [Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.memberDark.colorValue, location: 0.00),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.memberMiddle.colorValue, location: 0.52),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.memberLight.colorValue, location: 1.00)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            
            memberGradientInverse = LinearGradient(
                stops: [Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.memberLight.colorValue, location: 0.00),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.memberMiddle.colorValue, location: 0.52),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.memberDark.colorValue, location: 1.00)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            
            silverGradient = LinearGradient(
                stops: [Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.silverDark.colorValue, location: 0.00),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.silverMiddle.colorValue, location: 0.52),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.silverLight.colorValue, location: 1.00)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            
            silverGradientInverse = LinearGradient(
                stops: [Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.silverLight.colorValue, location: 0.00),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.silverMiddle.colorValue, location: 0.52),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.silverDark.colorValue, location: 1.00)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            
            goldGradient = LinearGradient(
                stops: [Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.goldDark.colorValue, location: 0.00),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.goldMiddle.colorValue, location: 0.52),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.goldLight.colorValue, location: 1.00)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            
            goldGradientInverse = LinearGradient(
                stops: [Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.goldLight.colorValue, location: 0.00),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.goldMiddle.colorValue, location: 0.52),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.goldDark.colorValue, location: 1.00)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            
            platinumGradient = LinearGradient(
                stops: [Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.platinumDark.colorValue, location: 0.00),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.platinumMiddle.colorValue, location: 0.52),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.platinumLight.colorValue, location: 1.00)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            
            platinumGradientInverse = LinearGradient(
                stops: [Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.platinumLight.colorValue, location: 0.00),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.platinumMiddle.colorValue, location: 0.52),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.platinumDark.colorValue, location: 1.00)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            
            titaniumGradient = LinearGradient(
                stops: [Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.titaniumDark.colorValue, location: 0.00),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.titaniumMiddle.colorValue, location: 0.52),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.titaniumLight.colorValue, location: 1.00)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            
            titaniumGradientInverse = LinearGradient(
                stops: [Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.titaniumLight.colorValue, location: 0.00),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.titaniumMiddle.colorValue, location: 0.52),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.titaniumDark.colorValue, location: 1.00)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            
            ambassadorGradient = LinearGradient(
                stops: [Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.ambassadorDark.colorValue, location: 0.00),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.ambassadorMiddle.colorValue, location: 0.52),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.ambassadorLight.colorValue, location: 1.00)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            
            ambassadorGradientInverse = LinearGradient(
                stops: [Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.ambassadorLight.colorValue, location: 0.00),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.ambassadorMiddle.colorValue, location: 0.52),
                        Gradient.Stop(color: ColorPaletteToken.LoyaltyGradient.ambassadorDark.colorValue, location: 1.00)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        }
    }
    
    public struct DefaultSolidOverlayColor: SolidOverlayColor {
        public var overlaySolid: any UnifiedColorSchemeColor
        public var overlaySolidInverse: any UnifiedColorSchemeColor
        public var overlayBlur: any UnifiedColorSchemeColor
        public var overlayBlurInverse: any UnifiedColorSchemeColor
        public var overlayBlurDark: any UnifiedColorSchemeColor
        public var overlayModal: any UnifiedColorSchemeColor
        public var overlaySystem: any UnifiedColorSchemeColor
        
        public init() {
            overlaySolid = UnifiedColor(lightColor: ColorPaletteToken.Standard.neutral00.uiColor.withAlphaComponent(0.65), darkColor: ColorPaletteToken.Standard.neutral00.uiColor.withAlphaComponent(0.65))
            overlaySolidInverse = UnifiedColor(lightColor: ColorPaletteToken.Standard.base20.uiColor.withAlphaComponent(0.25), darkColor: ColorPaletteToken.Standard.base20.uiColor.withAlphaComponent(0.25))
            overlayBlur = UnifiedColor(lightColor: ColorPaletteToken.Standard.neutral00.uiColor.withAlphaComponent(0.45), darkColor: ColorPaletteToken.Standard.neutral00.uiColor.withAlphaComponent(0.45))
            overlayBlurInverse = UnifiedColor(lightColor: ColorPaletteToken.Standard.base20.uiColor.withAlphaComponent(0.25), darkColor: ColorPaletteToken.Standard.base20.uiColor.withAlphaComponent(0.25))
            overlayBlurDark = UnifiedColor(lightColor: ColorPaletteToken.Standard.neutral30.uiColor.withAlphaComponent(0.35), darkColor: ColorPaletteToken.Standard.neutral30.uiColor.withAlphaComponent(0.35))
            overlayModal = UnifiedColor(lightColor: ColorPaletteToken.Standard.neutral00.uiColor.withAlphaComponent(0.50), darkColor: ColorPaletteToken.Standard.neutral00.uiColor.withAlphaComponent(0.50))
            overlaySystem = UnifiedColor(lightColor: ColorPaletteToken.Standard.neutral00.uiColor.withAlphaComponent(0.40), darkColor: ColorPaletteToken.Standard.neutral00.uiColor.withAlphaComponent(0.40))
        }
    }
    
    public struct DefaultGradientOverlay: GradientOverlay {
        public var gradientDefault: LinearGradient
        public var gradientHome: LinearGradient
        public var gradientRadial: EllipticalGradient
        
        public init() {
            gradientDefault = LinearGradient(
                colors: [ColorPaletteToken.Standard.neutral00.colorValue.opacity(0.0),
                         ColorPaletteToken.Standard.neutral00.colorValue.opacity(0.54)],
                startPoint: .top,
                endPoint: .bottom
            )
            
            gradientHome = LinearGradient(
                colors: [ColorPaletteToken.Standard.neutral00.colorValue.opacity(0),
                         ColorPaletteToken.Standard.neutral00.colorValue.opacity(0.55),
                         ColorPaletteToken.Standard.neutral00.colorValue.opacity(0.55)],
                startPoint: .top,
                endPoint: .bottom
            )

            gradientRadial = EllipticalGradient(
                colors: [ColorPaletteToken.Standard.base20.colorValue.opacity(0.33),
                         ColorPaletteToken.Standard.base20.colorValue.opacity(0)]
            )
        }
        
        public func gradientDynamic(using color: Color) -> LinearGradient {
            LinearGradient(
                colors: [color.opacity(0),
                         color.opacity(0.6)],
                startPoint: .top,
                endPoint: .bottom
            )
        }
    }
    
    public struct DefaultErrorAttentionSuccessColor: ErrorAttentionSuccessColor {
        public var messageBackgroundError: any UnifiedColorSchemeColor
        public var errorText: any UnifiedColorSchemeColor
        public var messageBorderError: any UnifiedColorSchemeColor
        public var attentionText: any UnifiedColorSchemeColor
        public var messageBorderAttention: any UnifiedColorSchemeColor
        public var iconActionSuccess: any UnifiedColorSchemeColor
        public var iconActionSuccessInverse: any UnifiedColorSchemeColor
        public var successText: any UnifiedColorSchemeColor
        
        public init() {
            messageBackgroundError = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert10, darkColorToken: ColorPaletteToken.Supplemental.alert10)
            errorText = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert30, darkColorToken: ColorPaletteToken.Supplemental.alert35)
            messageBorderError = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert10, darkColorToken: ColorPaletteToken.Supplemental.alert35)
            attentionText = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert40, darkColorToken: ColorPaletteToken.Supplemental.alert45)
            messageBorderAttention = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert40, darkColorToken: ColorPaletteToken.Supplemental.alert45)
            iconActionSuccess = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert50, darkColorToken: ColorPaletteToken.Supplemental.alert55)
            iconActionSuccessInverse = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert55, darkColorToken: ColorPaletteToken.Supplemental.alert55)
            successText = UnifiedColor(lightColorToken: ColorPaletteToken.Supplemental.alert50, darkColorToken: ColorPaletteToken.Supplemental.alert55)
        }
    }
}
