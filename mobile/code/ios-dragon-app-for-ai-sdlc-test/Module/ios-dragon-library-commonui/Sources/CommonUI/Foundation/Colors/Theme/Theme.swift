//
//  Theme.swift
//  Common
//
//  Created by Alan Downs on 10/1/24.
//

import SwiftUI

/// Theme protocol; defines the color role contract for specific values, categorized into groups
/// UnifiedColorSchemeColor is utilized to designate separate dark/light scheme color token values for a single color role 
public protocol Theme: Sendable {
    var backgroundColor: BackgroundColor { get }
    var iconColor: IconColor { get }
    var uiElementsColor: UIElementsColor { get }
    var textColor: TextColor { get }
    var borderColor: BorderColor { get }
    var loyaltyGradient: LoyaltyGradient { get }
    var solidOverlayColor: SolidOverlayColor { get }
    var gradientOverlay: GradientOverlay { get }
    var errorAttentionSuccessColor: ErrorAttentionSuccessColor { get }
}

public protocol BackgroundColor: Sendable {
    var baseBackground: UnifiedColorSchemeColor { get }
    var baseBackgroundInverse: UnifiedColorSchemeColor { get }
    var contentBackground: UnifiedColorSchemeColor { get }
    var contentBackgroundInverse: UnifiedColorSchemeColor { get }
    var cardBackground: UnifiedColorSchemeColor { get }
    var navBackground: UnifiedColorSchemeColor { get }
    var headerBackground: UnifiedColorSchemeColor { get }
    var headerBackgroundInverse: UnifiedColorSchemeColor { get }
    var actionBackground: UnifiedColorSchemeColor { get }
    var actionBackgroundInverse: UnifiedColorSchemeColor { get }
    var actionBackgroundReverse: UnifiedColorSchemeColor { get }
    var actionSecondary: UnifiedColorSchemeColor { get }
    var actionTertiary: UnifiedColorSchemeColor { get }
    var actionDisabled: UnifiedColorSchemeColor { get }
    var messageBackground: UnifiedColorSchemeColor { get }
    var messageBackgroundError: UnifiedColorSchemeColor { get }
    var bonvoyWhite: UnifiedColorSchemeColor { get }
}

public protocol IconColor: Sendable {
    var iconDefault: UnifiedColorSchemeColor { get }
    var iconDefaultInverse: UnifiedColorSchemeColor { get }
    var iconAlt: UnifiedColorSchemeColor { get }
    var iconAltInverse: UnifiedColorSchemeColor { get }
    var iconDecorative: UnifiedColorSchemeColor { get }
    var iconDecorativeInverse: UnifiedColorSchemeColor { get }
    var iconAction: UnifiedColorSchemeColor { get }
    var iconActionInverse: UnifiedColorSchemeColor { get }
    var iconActionAlt: UnifiedColorSchemeColor { get }
    var iconActionAltInverse: UnifiedColorSchemeColor { get }
    var iconActionSuccess: UnifiedColorSchemeColor { get }
    var iconActionSuccessInverse: UnifiedColorSchemeColor { get }
    var iconDisabled: UnifiedColorSchemeColor { get }
    var iconDisabledInverse: UnifiedColorSchemeColor { get }
    var iconBasic: UnifiedColorSchemeColor { get }
    var iconSilver: UnifiedColorSchemeColor { get }
    var iconGold: UnifiedColorSchemeColor { get }
    var iconPlatinum: UnifiedColorSchemeColor { get }
    var iconTitanium: UnifiedColorSchemeColor { get }
    var iconAmbassador: UnifiedColorSchemeColor { get }
}

public protocol UIElementsColor: Sendable {
    var separator: UnifiedColorSchemeColor { get }
    var separatorInverse: UnifiedColorSchemeColor { get }
    var divider: UnifiedColorSchemeColor { get }
    var dividerInverse: UnifiedColorSchemeColor { get }
    var knob: UnifiedColorSchemeColor { get }
    var knobInverse: UnifiedColorSchemeColor { get }
    var switchTrackOn: UnifiedColorSchemeColor { get }
    var switchTrackOff: UnifiedColorSchemeColor { get }
    var textField: UnifiedColorSchemeColor { get }
    var textFieldInverse: UnifiedColorSchemeColor { get }
    var badgeIndicator: UnifiedColorSchemeColor { get }
}

public protocol TextColor: Sendable {
    var defaultText: UnifiedColorSchemeColor { get }
    var defaultTextInverse: UnifiedColorSchemeColor { get }
    var defaultTextReverse: UnifiedColorSchemeColor { get }
    var alternateText: UnifiedColorSchemeColor { get }
    var alternateTextInverse: UnifiedColorSchemeColor { get }
    var errorText: UnifiedColorSchemeColor { get }
    var attentionText: UnifiedColorSchemeColor { get }
    var successText: UnifiedColorSchemeColor { get }
    var navDisabledText: UnifiedColorSchemeColor { get }
    var toastButtonText: UnifiedColorSchemeColor { get }
}

public protocol BorderColor: Sendable {
    var borderDefault: UnifiedColorSchemeColor { get }
    var borderAlternate: UnifiedColorSchemeColor { get }
    var cardBorderDefault: UnifiedColorSchemeColor { get }
    var actionBorder: UnifiedColorSchemeColor { get }
    var actionBorderInverse: UnifiedColorSchemeColor { get }
    var messageBorderError: UnifiedColorSchemeColor { get }
    var messageBorderAttention: UnifiedColorSchemeColor { get }
}

public protocol LoyaltyGradient: Sendable {
    var memberGradient: LinearGradient { get }
    var silverGradient: LinearGradient { get }
    var goldGradient: LinearGradient { get }
    var platinumGradient: LinearGradient { get }
    var titaniumGradient: LinearGradient { get }
    var ambassadorGradient: LinearGradient { get }
}

public protocol SolidOverlayColor: Sendable {
    var overlaySolid: UnifiedColorSchemeColor { get }
    var overlaySolidInverse: UnifiedColorSchemeColor { get }
    var overlayBlur: UnifiedColorSchemeColor { get }
    var overlayBlurInverse: UnifiedColorSchemeColor { get }
    var overlayBlurDark: UnifiedColorSchemeColor { get }
    var overlayModal: UnifiedColorSchemeColor { get }
    var overlaySystem: UnifiedColorSchemeColor { get }
}

public protocol GradientOverlay: Sendable {
    var gradientDefault: LinearGradient { get }
    var gradientHome: LinearGradient { get }
    var gradientRadial: EllipticalGradient { get }
    
    func gradientDynamic(using color: Color) -> LinearGradient
}

public protocol ErrorAttentionSuccessColor: Sendable {
    var messageBackgroundError: UnifiedColorSchemeColor { get }
    var errorText: UnifiedColorSchemeColor { get }
    var messageBorderError: UnifiedColorSchemeColor { get }
    var attentionText: UnifiedColorSchemeColor { get }
    var messageBorderAttention: UnifiedColorSchemeColor { get }
    var iconActionSuccess: UnifiedColorSchemeColor { get }
    var iconActionSuccessInverse: UnifiedColorSchemeColor { get }
    var successText: UnifiedColorSchemeColor { get }
}



