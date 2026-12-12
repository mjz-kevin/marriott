//
//  SecondaryButton.swift
//  CommonUI
//
//  figma-name: a-button-secondary
//  figma-type: atom
//  figma-link: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=20909-7138&node-type=frame&m=dev

//  Created by Bain Kennedy on 10/28/24.
//

import SwiftUI

public enum SecondaryButtonType {
    case large
    case medium
    case small
    case smallFill
    case round(icon: Icon)
}



/// Secondary Button
/// Definition: Secondary buttons span the entirety of our 16-column grid. Outlined buttons should be used for secondary actions and can be paired with Primary buttons.
/// Behavior: The recommended maximum width is 476px On tap, Secondary buttons initiate app-specific actions that include the following:
///  * Open a new screen / page
///  * Open a modal
public struct SecondaryButton: View {
    @Environment(\.colorTheme) var colorTheme
    
    var label: LocalizedStringResource
    var type: SecondaryButtonType = .large
    var inverse: Bool = false
    var action: () -> Void
    
    
    
    var iconSize: CGFloat {
        switch type {
        case .large: return 24
        case .small, .smallFill, .medium: return 16
        case .round: return 24
        }
    }
    

    var buttonTextStyle: TextStyleModifier.Style {
        switch type {
        case .small, .smallFill, .medium: return .buttonSmall
        default: return .buttonLarge
        }
    }
    
    public init(_ label: LocalizedStringResource,
                type: SecondaryButtonType = .large,
                inverse: Bool = false,
                action: @escaping () -> Void) {
        self.label = label
        self.type = type
        self.inverse = inverse
        self.action = action
    }
    
    var frameWidth: CGFloat? {
        switch type {
        case .smallFill, .large: return .infinity
        default: return nil
        }
    }
    
    public var body: some View {
        Button {
            action()
        } label: {
            HStack {
                if case .round(let icon) = type {
                    icon.image
                        .resizable()
                        .frame(width: 24, height: 24)
                } else {
                    Text(label)
                }
            }
        }
        .buttonStyle(SecondaryButtonStyle(type: type, inverse: inverse))
    }
}


struct SecondaryButtonStyle: ButtonStyle {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.colorScheme) var colorScheme
    @Environment(\.isEnabled) private var isEnabled
    
    var type: SecondaryButtonType
    var inverse: Bool
    
    var foregroundColor: Color {
        if !isEnabled {
            colorTheme.backgroundColor.actionDisabled.colorValue
        } else if inverse {
            colorTheme.textColor.defaultTextInverse.colorValue
        } else {
            colorTheme.textColor.defaultText.colorValue
        }
    }
    
    var paddingVertical: CGFloat {
        switch type {
        case .large: return 12
        case .small, .smallFill, .medium: return 8
        case .round: return 11
        }
        
    }
    
    var paddingHorizontal: CGFloat {
        switch type {
        case .large: return 32
        case .medium: return 20
        case .small, .smallFill: return 12
        case .round: return 11
        }
    }
    
    
    var buttonTextStyle: TextStyleModifier.Style {
        switch type {
        case .small, .smallFill, .medium: return .buttonSmall
        default: return .buttonLarge
        }
    }
    
    var frameWidth: CGFloat? {
        switch type {
        case .large, .smallFill, .medium: return .infinity
        default: return nil
        }
    }
    
    var borderWidth: BorderStyleModifier.BorderWidth {
        switch type {
        case .large:
            return .borderWidthMedium
        default:
            return .borderWidthThin
        }
    }
    
    var pressedColor: Color {
        colorScheme == .dark ?
            .standard.base20.opacity(0.2) :
            .standard.base10.opacity(0.2)
    }
    
    func makeBody(configuration: Configuration) -> some View {
        let shape = RoundedRectangle(
            cornerRadius: BorderStyleModifier.BorderRadius
                .borderRadiusCircle(radius: 1000)
                .radius
        )
        return configuration.label
            .padding(.vertical, paddingVertical)
            .padding(.horizontal, paddingHorizontal)
            .frame(maxWidth: frameWidth)
            .textStyle(buttonTextStyle)
            .foregroundStyle(foregroundColor)
            .border(color: foregroundColor, borderStyle: .borderStyleSolid, borderWidth: borderWidth, borderRadius: .borderRadiusCircle(radius: 1000))
            .background(
                // ensure the whole rounded area participates in hit‑testing
                Color.clear
                    .contentShape(shape)
            )
            .overlay {
                if configuration.isPressed {
                    // make the pressed overlay non‑interactive
                    shape
                        .fill(pressedColor)
                        .allowsHitTesting(false)
                }
            }
            .clipShape(shape)
            .scaleEffect(configuration.isPressed ? 0.98 : 1.0)
            .animation(.easeInOut(duration: 0.1).delay(0.10), value: configuration.isPressed)
    }
}




#Preview {
    VStack {
        SecondaryButton("Secondary Large") { print("Secondary Button Pressed") }
        SecondaryButton("Button", type: .small) { print("Secondary Small Button Pressed") }
        SecondaryButton("Button", type: .smallFill) { print("Secondary Small Fill Button Pressed") }
        SecondaryButton("Button", type: .round(icon: .system(type: .arrow_forward))) { print("Secondary Forward Button Pressed")}
        
        SecondaryButton("Secondary Large (Disabled ") { print("Secondary Button Pressed") }
            .disabled(true)
        SecondaryButton("Button (Disabled)", type: .small) { print("Secondary Small Button Pressed") }
            .disabled(true)
        SecondaryButton("Button (Disabled)", type: .round(icon: .system(type: .arrow_forward))) { print("Secondary Forward Button Pressed")}
            .disabled(true)
                        
    }
    .padding()
    .task {
        Font.registerMarriottFonts()
    }
}
