//
//  SwiftUIView.swift
//  Common
//
//  Created by Alan Downs on 10/9/24.
//

import SwiftUI
import CommonUI

struct ThemeExampleView: View {
    @Environment(\.colorTheme) var theme: Theme
    @Environment(\.colorScheme) private var colorScheme
    @State var preferredColorScheme: ColorScheme = .light
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                Button("Switch to \(colorScheme == .dark ? "Light" : "Dark")") {
                    switch colorScheme {
                    case .dark:
                        preferredColorScheme = .light
                    case .light:
                        preferredColorScheme = .dark
                    @unknown default:
                        break
                    }
                }
                
                backgroundColorsView
                iconColorsView
                uiElementColorsView
                textColorsView
                borderColorsView
                loyaltyGradientColorsView
                solidOverlayColorsView
                gradientOverlayColorsView
                errorAttentionSuccessColorsView
                
                Spacer()
            }
        }
        .padding()
        .preferredColorScheme(preferredColorScheme)
    }
    
    var backgroundColorsView: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Background Colors")
            
            viewForElement(name: "baseBackground", element: theme.backgroundColor.baseBackground.colorValue)
            viewForElement(name: "baseBackgroundInverse", element: theme.backgroundColor.baseBackgroundInverse.colorValue)
            viewForElement(name: "contentBackground", element: theme.backgroundColor.contentBackground.colorValue)
            viewForElement(name: "contentBackgroundInverse", element: theme.backgroundColor.contentBackgroundInverse.colorValue)
            viewForElement(name: "cardBackground", element: theme.backgroundColor.cardBackground.colorValue)
            viewForElement(name: "navBackground", element: theme.backgroundColor.navBackground.colorValue)
            viewForElement(name: "headerBackground", element: theme.backgroundColor.headerBackground.colorValue)
            viewForElement(name: "headerBackgroundInverse", element: theme.backgroundColor.headerBackgroundInverse.colorValue)
            viewForElement(name: "actionBackground", element: theme.backgroundColor.actionBackground.colorValue)
            viewForElement(name: "actionBackgroundInverse", element: theme.backgroundColor.actionBackgroundInverse.colorValue)
            viewForElement(name: "actionSecondary", element: theme.backgroundColor.actionSecondary.colorValue)
            viewForElement(name: "actionTertiary", element: theme.backgroundColor.actionTertiary.colorValue)
            viewForElement(name: "actionDisabled", element: theme.backgroundColor.actionDisabled.colorValue)
            viewForElement(name: "messageBackground", element: theme.backgroundColor.messageBackground.colorValue)
            viewForElement(name: "messageBackgroundError", element: theme.backgroundColor.messageBackgroundError.colorValue)
            
            Divider()
        }
        
    }
    
    var iconColorsView: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Icon Colors")
            
            viewForElement(name: "iconDefault", element: theme.iconColor.iconDefault.colorValue)
            viewForElement(name: "iconDefaultInverse", element: theme.iconColor.iconDefaultInverse.colorValue)
            viewForElement(name: "iconAlt", element: theme.iconColor.iconAlt.colorValue)
            viewForElement(name: "iconAltInverse", element: theme.iconColor.iconAltInverse.colorValue)
            viewForElement(name: "iconDecorative", element: theme.iconColor.iconDecorative.colorValue)
            viewForElement(name: "iconDecorativeInverse", element: theme.iconColor.iconDecorativeInverse.colorValue)
            viewForElement(name: "iconAction", element: theme.iconColor.iconAction.colorValue)
            viewForElement(name: "iconActionInverse", element: theme.iconColor.iconActionInverse.colorValue)
            viewForElement(name: "iconActionAlt", element: theme.iconColor.iconActionAlt.colorValue)
            viewForElement(name: "iconActionAltInverse", element: theme.iconColor.iconActionAltInverse.colorValue)
            viewForElement(name: "iconActionSuccess", element: theme.iconColor.iconActionSuccess.colorValue)
            viewForElement(name: "iconActionSuccessInverse", element: theme.iconColor.iconActionSuccessInverse.colorValue)
            viewForElement(name: "iconDisabled", element: theme.iconColor.iconDisabled.colorValue)
            viewForElement(name: "iconDisabledInverse", element: theme.iconColor.iconDisabledInverse.colorValue)
            viewForElement(name: "iconBasic", element: theme.iconColor.iconBasic.colorValue)
            viewForElement(name: "iconSilver", element: theme.iconColor.iconSilver.colorValue)
            viewForElement(name: "iconGold", element: theme.iconColor.iconGold.colorValue)
            viewForElement(name: "iconPlatinum", element: theme.iconColor.iconPlatinum.colorValue)
            viewForElement(name: "iconTitanium", element: theme.iconColor.iconTitanium.colorValue)
            viewForElement(name: "iconAmbassador", element: theme.iconColor.iconAmbassador.colorValue)
            
            Divider()
        }
    }
    
    var uiElementColorsView: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("UI Elements Colors")
            
            viewForElement(name: "separator", element: theme.uiElementsColor.separator.colorValue)
            viewForElement(name: "separatorInverse", element: theme.uiElementsColor.separatorInverse.colorValue)
            viewForElement(name: "divider", element: theme.uiElementsColor.divider.colorValue)
            viewForElement(name: "dividerInverse", element: theme.uiElementsColor.dividerInverse.colorValue)
            viewForElement(name: "knob", element: theme.uiElementsColor.knob.colorValue)
            viewForElement(name: "knobInverse", element: theme.uiElementsColor.knobInverse.colorValue)
            viewForElement(name: "switchTrackOn", element: theme.uiElementsColor.switchTrackOn.colorValue)
            viewForElement(name: "switchTrackOff", element: theme.uiElementsColor.switchTrackOff.colorValue)
            viewForElement(name: "textField", element: theme.uiElementsColor.textField.colorValue)
            viewForElement(name: "textFieldInverse", element: theme.uiElementsColor.textFieldInverse.colorValue)
            
            Divider()
        }
    }
    
    var textColorsView: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Text Colors")
            
            viewForElement(name: "defaultText", element: theme.textColor.defaultText.colorValue)
            viewForElement(name: "defaultTextInverse", element: theme.textColor.defaultTextInverse.colorValue)
            viewForElement(name: "defaultReverse", element: theme.textColor.defaultTextReverse.colorValue)
            viewForElement(name: "alternateText", element: theme.textColor.alternateText.colorValue)
            viewForElement(name: "alternateTextInverse", element: theme.textColor.alternateTextInverse.colorValue)
            viewForElement(name: "errorText", element: theme.textColor.errorText.colorValue)
            viewForElement(name: "attentionText", element: theme.textColor.attentionText.colorValue)
            viewForElement(name: "successText", element: theme.textColor.successText.colorValue)
            viewForElement(name: "navDisabledText", element: theme.textColor.navDisabledText.colorValue)
            viewForElement(name: "toastButtonText", element: theme.textColor.toastButtonText.colorValue)
            
            Divider()
        }
    }
    
    var borderColorsView: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Border Colors")
            
            viewForElement(name: "borderDefault", element: theme.borderColor.borderDefault.colorValue)
            viewForElement(name: "borderAlternate", element: theme.borderColor.borderAlternate.colorValue)
            viewForElement(name: "cardBorderDefault", element: theme.borderColor.cardBorderDefault.colorValue)
            viewForElement(name: "actionBorder", element: theme.borderColor.actionBorder.colorValue)
            viewForElement(name: "actionBorderInverse", element: theme.borderColor.actionBorderInverse.colorValue)
            viewForElement(name: "messageBorderError", element: theme.borderColor.messageBorderError.colorValue)
            viewForElement(name: "messageBorderAttention", element: theme.borderColor.messageBorderAttention.colorValue)
            
            Divider()
        }
    }
    
    var loyaltyGradientColorsView: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Loyalty Gradient Colors")
            
            viewForElement(name: "memberGradient", element: theme.loyaltyGradient.memberGradient)
            viewForElement(name: "silverGradient", element: theme.loyaltyGradient.silverGradient)
            viewForElement(name: "goldGradient", element: theme.loyaltyGradient.goldGradient)
            viewForElement(name: "platinumGradient", element: theme.loyaltyGradient.platinumGradient)
            viewForElement(name: "titaniumGradient", element: theme.loyaltyGradient.titaniumGradient)
            viewForElement(name: "ambassadorGradient", element: theme.loyaltyGradient.ambassadorGradient)
            
            Divider()
        }
    }
    
    var solidOverlayColorsView: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Solid Overlay Colors")
            
            viewForElement(name: "overlaySolid", element: theme.solidOverlayColor.overlaySolid.colorValue)
            viewForElement(name: "overlaySolidInverse", element: theme.solidOverlayColor.overlaySolidInverse.colorValue)
            viewForElement(name: "overlayBlur", element: theme.solidOverlayColor.overlayBlur.colorValue)
            viewForElement(name: "overlayBlurInverse", element: theme.solidOverlayColor.overlayBlurInverse.colorValue)
            viewForElement(name: "overlayBlurDark", element: theme.solidOverlayColor.overlayBlurDark.colorValue)
            viewForElement(name: "overlayModal", element: theme.solidOverlayColor.overlayModal.colorValue)
            viewForElement(name: "overlaySystem", element: theme.solidOverlayColor.overlaySystem.colorValue)
            
            Divider()
        }
    }
    
    var gradientOverlayColorsView: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Gradient Overlay Colors")
            
            viewForElement(name: "gradientDefault", element: theme.gradientOverlay.gradientDefault)
            viewForElement(name: "gradientHome", element: theme.gradientOverlay.gradientHome)
            viewForElement(name: "gradientDynamic", element: theme.gradientOverlay.gradientDynamic(using: .purple))
            
            Divider()
        }
    }
    
    var errorAttentionSuccessColorsView: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Error Attention Success Colors")
            
            viewForElement(name: "messageBackgroundError", element: theme.errorAttentionSuccessColor.messageBackgroundError.colorValue)
            viewForElement(name: "errorText", element: theme.errorAttentionSuccessColor.errorText.colorValue)
            viewForElement(name: "messageBorderError", element: theme.errorAttentionSuccessColor.messageBorderError.colorValue)
            viewForElement(name: "attentionText", element: theme.errorAttentionSuccessColor.attentionText.colorValue)
            viewForElement(name: "messageBorderAttention", element: theme.errorAttentionSuccessColor.messageBorderAttention.colorValue)
            viewForElement(name: "iconActionSuccess", element: theme.errorAttentionSuccessColor.iconActionSuccess.colorValue)
            viewForElement(name: "iconActionSuccessInverse", element: theme.errorAttentionSuccessColor.iconActionSuccessInverse.colorValue)
            viewForElement(name: "successText", element: theme.errorAttentionSuccessColor.successText.colorValue)
            
            Divider()
        }
    }
    
    @ViewBuilder func viewForElement(name: String, element: some View) -> some View {
        HStack(spacing: 10) {
            Text(name)
            
            Spacer()
            
            element
                .frame(width: 25, height: 25)
                .cornerRadius(5)
                .overlay {
                    RoundedRectangle(cornerRadius: 5)
                        .stroke(theme.borderColor.borderDefault.colorValue, lineWidth: 1)
                }
        }
        .padding(.horizontal, 15)
    }
}

#Preview {
    ThemeExampleView()
}
