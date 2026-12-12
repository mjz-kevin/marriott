//
//  ThemeStyleToken.swift
//  CommonUI
//
//  Created by Paul Kim on 4/1/25.
//

import SwiftUI

public enum ThemeStyleToken {
    
    public enum Text: ThemeStyleBridgeable {
        
        case `default`
        case defaultInverse
        case defaultReverse
        case alternate
        case alternateInverse
        case error
        case attention
        case success
        case navDisabled
        case toastButton
        
        public func resolve(in theme: any Theme) -> any ShapeStyle {
            switch self {
            case .default: theme.textColor.defaultText.colorValue
            case .defaultInverse: theme.textColor.defaultTextInverse.colorValue
            case .defaultReverse: theme.textColor.defaultTextReverse.colorValue
            case .alternate: theme.textColor.alternateText.colorValue
            case .alternateInverse: theme.textColor.alternateTextInverse.colorValue
            case .error: theme.textColor.errorText.colorValue
            case .attention: theme.textColor.attentionText.colorValue
            case .success: theme.textColor.successText.colorValue
            case .navDisabled: theme.textColor.navDisabledText.colorValue
            case .toastButton: theme.textColor.toastButtonText.colorValue
            }
        }
    }

    public enum Background: ThemeStyleBridgeable {
        case base
        case baseInverse
        case clear
        case content
        case contentInverse
        case card
        case nav
        case header
        case headerInverse
        case action
        case actionInverse
        case actionReverse
        case actionSecondary
        case actionTertiary
        case actionDisabled
        case message
        case messageError
        case bonvoyWhite
        
        
        public func resolve(in theme: any Theme) -> any ShapeStyle {
            switch self {
            case .base: theme.backgroundColor.baseBackground.colorValue
            case .baseInverse: theme.backgroundColor.baseBackgroundInverse.colorValue
            case .clear: Color.clear
            case .content: theme.backgroundColor.contentBackground.colorValue
            case .contentInverse: theme.backgroundColor.contentBackgroundInverse.colorValue
            case .card: theme.backgroundColor.cardBackground.colorValue
            case .nav: theme.backgroundColor.navBackground.colorValue
            case .header: theme.backgroundColor.headerBackground.colorValue
            case .headerInverse: theme.backgroundColor.headerBackgroundInverse.colorValue
            case .action: theme.backgroundColor.actionBackground.colorValue
            case .actionInverse: theme.backgroundColor.actionBackgroundInverse.colorValue
            case .actionReverse: theme.backgroundColor.actionBackgroundReverse.colorValue
            case .actionSecondary: theme.backgroundColor.actionSecondary.colorValue
            case .actionTertiary: theme.backgroundColor.actionTertiary.colorValue
            case .actionDisabled: theme.backgroundColor.actionDisabled.colorValue
            case .message: theme.backgroundColor.messageBackground.colorValue
            case .messageError: theme.backgroundColor.messageBackgroundError.colorValue
            case .bonvoyWhite: theme.backgroundColor.bonvoyWhite.colorValue
            }
        }
    }

    public enum Icon: ThemeStyleBridgeable {
        case `default`
        case defaultInverse
        case alternate
        case alternateInverse
        case decorative
        case decorativeInverse
        case action
        case actionInverse
        case actionAlternate
        case actionAlternateInverse
        case actionSuccess
        case actionSuccessInverse
        case disabled
        case disabledInverse
        case basic
        case silver
        case gold
        case platinum
        case titanium
        case ambassador
        
        public func resolve(in theme: any Theme) -> any ShapeStyle {
            switch self {
            case .default: theme.iconColor.iconDefault.colorValue
            case .defaultInverse: theme.iconColor.iconDefaultInverse.colorValue
            case .alternate: theme.iconColor.iconAlt.colorValue
            case .alternateInverse: theme.iconColor.iconAltInverse.colorValue
            case .decorative: theme.iconColor.iconDecorative.colorValue
            case .decorativeInverse: theme.iconColor.iconDecorativeInverse.colorValue
            case .action: theme.iconColor.iconAction.colorValue
            case .actionInverse: theme.iconColor.iconActionInverse.colorValue
            case .actionAlternate: theme.iconColor.iconActionAlt.colorValue
            case .actionAlternateInverse: theme.iconColor.iconActionAltInverse.colorValue
            case .actionSuccess: theme.iconColor.iconActionSuccess.colorValue
            case .actionSuccessInverse: theme.iconColor.iconActionSuccessInverse.colorValue
            case .disabled: theme.iconColor.iconDisabled.colorValue
            case .disabledInverse: theme.iconColor.iconDisabledInverse.colorValue
            case .basic: theme.iconColor.iconBasic.colorValue
            case .silver: theme.iconColor.iconSilver.colorValue
            case .gold: theme.iconColor.iconGold.colorValue
            case .platinum: theme.iconColor.iconPlatinum.colorValue
            case .titanium: theme.iconColor.iconTitanium.colorValue
            case .ambassador: theme.iconColor.iconAmbassador.colorValue
            }
        }
    }

    public enum UIElement: ThemeStyleBridgeable {
        case separator
        case separatorInverse
        case divider
        case dividerInverse
        case knob
        case knobInverse
        case switchTrackOn
        case switchTrackOff
        case textField
        case textFieldInverse
        case badgeIndicator
        
        public func resolve(in theme: any Theme) -> any ShapeStyle {
            switch self {
            case .separator: theme.uiElementsColor.separator.colorValue
            case .separatorInverse: theme.uiElementsColor.separatorInverse.colorValue
            case .divider: theme.uiElementsColor.divider.colorValue
            case .dividerInverse: theme.uiElementsColor.dividerInverse.colorValue
            case .knob: theme.uiElementsColor.knob.colorValue
            case .knobInverse: theme.uiElementsColor.knobInverse.colorValue
            case .switchTrackOn: theme.uiElementsColor.switchTrackOn.colorValue
            case .switchTrackOff: theme.uiElementsColor.switchTrackOff.colorValue
            case .textField: theme.uiElementsColor.textField.colorValue
            case .textFieldInverse: theme.uiElementsColor.textFieldInverse.colorValue
            case .badgeIndicator: theme.uiElementsColor.badgeIndicator.colorValue
            }
        }
    }

    public enum Border: ThemeStyleBridgeable {
        case `default`
        case alternate
        case card
        case cardTransparent
        case action
        case actionInverse
        case messageError
        case messageAttention
        
        public func resolve(in theme: any Theme) -> any ShapeStyle {
            switch self {
            case .default: theme.borderColor.borderDefault.colorValue
            case .alternate: theme.borderColor.borderAlternate.colorValue
            case .card: theme.borderColor.cardBorderDefault.colorValue
            case .cardTransparent: theme.borderColor.cardBorderDefault.colorValue.opacity(0.2)
            case .action: theme.borderColor.actionBorder.colorValue
            case .actionInverse: theme.borderColor.actionBorderInverse.colorValue
            case .messageError: theme.borderColor.messageBorderError.colorValue
            case .messageAttention: theme.borderColor.messageBorderAttention.colorValue
            }
        }
    }

    public enum SolidOverlay: ThemeStyleBridgeable {
        case solid
        case solidInverse
        case blur
        case blurInverse
        case blurDark
        case modal
        case system
        
        public func resolve(in theme: any Theme) -> any ShapeStyle {
            switch self {
            case .solid: theme.solidOverlayColor.overlaySolid.colorValue
            case .solidInverse: theme.solidOverlayColor.overlaySolidInverse.colorValue
            case .blur: theme.solidOverlayColor.overlayBlur.colorValue
            case .blurInverse: theme.solidOverlayColor.overlayBlurInverse.colorValue
            case .blurDark: theme.solidOverlayColor.overlayBlurDark.colorValue
            case .modal: theme.solidOverlayColor.overlayModal.colorValue
            case .system: theme.solidOverlayColor.overlaySystem.colorValue
            }
        }
    }

    public enum ErrorAttentionSuccess: ThemeStyleBridgeable {
        case messageBackgroundError
        case errorText
        case messageBorderError
        case attentionText
        case messageBorderAttention
        case iconActionSuccess
        case iconActionSuccessInverse
        case successText

        public func resolve(in theme: any Theme) -> any ShapeStyle {
            switch self {
            case .messageBackgroundError: theme.errorAttentionSuccessColor.messageBackgroundError.colorValue
            case .errorText: theme.errorAttentionSuccessColor.errorText.colorValue
            case .messageBorderError: theme.errorAttentionSuccessColor.messageBorderError.colorValue
            case .attentionText: theme.errorAttentionSuccessColor.attentionText.colorValue
            case .messageBorderAttention: theme.errorAttentionSuccessColor.messageBorderAttention.colorValue
            case .iconActionSuccess: theme.errorAttentionSuccessColor.iconActionSuccess.colorValue
            case .iconActionSuccessInverse: theme.errorAttentionSuccessColor.iconActionSuccessInverse.colorValue
            case .successText: theme.errorAttentionSuccessColor.successText.colorValue
            }
        }
    }
    
    public enum LoyaltyGradient: ThemeStyleBridgeable {
        case member
        case silver
        case gold
        case platinum
        case titanium
        case ambassador
        
        public func resolve(in theme: any Theme) -> any ShapeStyle {
            switch self {
            case .member: theme.loyaltyGradient.memberGradient
            case .silver: theme.loyaltyGradient.silverGradient
            case .gold: theme.loyaltyGradient.goldGradient
            case .platinum: theme.loyaltyGradient.platinumGradient
            case .titanium: theme.loyaltyGradient.titaniumGradient
            case .ambassador: theme.loyaltyGradient.ambassadorGradient
            }
        }
    }
    
    public enum GradientOverlay: ThemeStyleBridgeable {
        case `default`
        case home
        case radial
        case dynamic(using: Color)
        
        public func resolve(in theme: any Theme) -> any ShapeStyle {
            switch self {
            case .default: theme.gradientOverlay.gradientDefault
            case .home: theme.gradientOverlay.gradientHome
            case .radial: theme.gradientOverlay.gradientRadial
            case .dynamic(let color): theme.gradientOverlay.gradientDynamic(using: color)
            }
        }
    }
    
}

