//
//  OverlayButton.swift
//  CommonUI
//
//  Created by Bain Kennedy on 10/28/24.
//

import SwiftUI

public struct OverlayButton: View {
    @Environment(\.colorTheme) var colorTheme
    
    var label: LocalizedStringResource?
    var icon: Image?
    
    var isOnScrim: Bool
    
    var action: () -> Void
    
    public init(_ label: LocalizedStringResource, icon: Icon, isOnScrim: Bool = false, action: @escaping () -> Void) {
        self.label = label
        self.icon = icon.image
        self.isOnScrim = isOnScrim
        self.action = action
    }
    
    public init(_ label: LocalizedStringResource, image: Image? = nil, isOnScrim: Bool = false, action: @escaping () -> Void) {
        self.label = label
        self.icon = image
        self.isOnScrim = isOnScrim
        self.action = action
    }
    
    public init(icon: Icon, isOnScrim: Bool = false, action: @escaping () -> Void) {
        self.icon = icon.image
        self.isOnScrim = isOnScrim
        self.action = action
    }
    
    public init(image: Image, isOnScrim: Bool = false, action: @escaping () -> Void) {
        self.icon = image
        self.isOnScrim = isOnScrim
        self.action = action
    }
    
    private var iconSize: CGFloat {
        label != nil ? 16 : 24
    }
    
    public var body: some View {
        Button(action: action) {
            HStack(spacing: 2) {
                if let icon {
                    icon
                        .resizable()
                        .frame(width: iconSize, height: iconSize)
                }
                if let label {
                    Text(label)
                }
            }
            .textStyle(.buttonSmall)
            .padding(.vertical, label != nil ? SpaceToken.spaceMedium.size : SpaceToken.spaceLarge.size)
            .padding(.horizontal, SpaceToken.spaceLarge.size)
        }
        
        .buttonStyle(OverlayButtonStyle(isOnScrim: isOnScrim))
    }
    
    
    @ViewBuilder
    var buttonShape: some View {
        if label != nil {
            RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusCircle(radius: 1000).radius)
        } else {
            Circle()
        }
        
    }
}


public struct OverlayButtonStyle: ButtonStyle {
    @Environment(\.colorTheme) var colorTheme
    
    var isOnScrim: Bool
    
    public func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .foregroundStyle(colorTheme.iconColor.iconDefaultInverse.colorValue)
            .blurBackground(isOnScrim ? .light : .systemChromeMaterialDark)
            .overlay {
                if configuration.isPressed {
                    Color.standard.base20.opacity(0.2)
                }
            }
            .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusCircle(radius: 1000).radius))
            .scaleEffect(configuration.isPressed ? 0.95 : 1.0)
            .animation(.easeInOut(duration: 0.1).delay(0.10), value: configuration.isPressed)
            
    }
}



public struct Blur: UIViewRepresentable {
    var style: UIBlurEffect.Style
    
    public init(style: UIBlurEffect.Style = .systemMaterial) {
        self.style = style
    }
    public func makeUIView(context: Context) -> UIVisualEffectView {
        UIVisualEffectView(effect: UIBlurEffect(style: style))
    }
    public func updateUIView(_ uiView: UIVisualEffectView, context: Context) {
        uiView.effect = UIBlurEffect(style: style)
    }
}

extension View {
    func blurBackground(_ material: UIBlurEffect.Style = .systemMaterial) -> some View {
        background(Blur(style: material))
    }
}


#Preview {
    VStack {
        HStack(spacing: 20) {
            OverlayButton("Overlay Button", icon: .hospitality(type: .activity)) {
                print("Action Pressed")
            }
            
            OverlayButton("Overlay Button") {
                print("Action Pressed")
            }
            .colorScheme(.light)
        }
        
        HStack (spacing:20) {
            OverlayButton(icon: .system(type: .plus)) {
                print("ActionPressed")
            }
        }
    }
}
