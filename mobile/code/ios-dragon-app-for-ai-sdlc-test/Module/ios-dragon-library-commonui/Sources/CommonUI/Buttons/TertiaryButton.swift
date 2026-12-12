//
//  TertiaryButton.swift
//  CommonUI
//
//  figma-name: a-control-checkbox
//  figma-type: atom
//  figma-link: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=20220-12776&m=dev
//  Created by Bain Kennedy on 10/28/24.
//

import SwiftUI

public enum TertiaryButtonType {
    case noIcon
    case rightIcon(icon: Icon)
    case leftIcon(icon: Icon)
    case leftIconWithCounter(counter: Int)
    case underline
}

/// Tertiary Button
/// Tertiary buttons are typically used for less-pronounced actions. In 3.0, tertiary buttons are sometimes paired with carousels and drive users to landing pages.
///
/// On tap, tertiary buttons initiate app-specific actions that include the following:
/// * Open a new screen/page
/// * Open a modal
/// * Display a picker
/// * Display an action sheet
public struct TertiaryButton: View {
    
    let label: LocalizedStringResource
    let type: TertiaryButtonType
    
    let inverse: Bool
    let customTextColor: Color?
    let verticalPadding: CGFloat
    let action: () -> Void
    
    /// - Parameter label: The Label String to display
    /// - Parameter type: TertiaryButtonType enum (noIcon (Default), leftIcon, rightIcon, underline, leftIcon (counter)
    /// - Parameter inverse: Boolean to display  inverse color (Default is false)
    /// - Parameter action: The action to perfom on tap
    public init(_ label: LocalizedStringResource,
                type: TertiaryButtonType = .noIcon,
                inverse: Bool = false,
                customTextColor: Color? = nil,
                verticalPadding: CGFloat = 10,
                action: @escaping () -> Void) {
        self.label = label
        self.type = type
        self.inverse = inverse
        self.customTextColor = customTextColor
        self.verticalPadding = verticalPadding
        self.action = action
    }
    
    public var body: some View {
        Button {
            action()
        } label: {
            TertiaryButtonLabel(label: label, type: type, inverse: inverse, customTextColor: customTextColor, verticalPadding: verticalPadding)
        }
        .buttonStyle(.navStyle)
        .accessibilityIdentifier("tertiaryButton")
    }
}

public struct TertiaryButtonNavigation<V>: View where V : Hashable {
    let label: LocalizedStringResource
    let type: TertiaryButtonType
    
    let inverse: Bool
    let customTextColor: Color?
    let verticalPadding: CGFloat
    let value: V
    
    /// - Parameter label: The Label String to display
    /// - Parameter type: TertiaryButtonType enum (noIcon (Default), leftIcon, rightIcon, underline, leftIcon (counter)
    /// - Parameter inverse: Boolean to display  inverse color (Default is false)
    /// - Parameter action: The action to perfom on tap
    public init(_ label: LocalizedStringResource,
                type: TertiaryButtonType = .noIcon,
                inverse: Bool = false,
                customTextColor: Color? = nil,
                verticalPadding: CGFloat = 10,
                value: V) {
        self.label = label
        self.type = type
        self.inverse = inverse
        self.customTextColor = customTextColor
        self.verticalPadding = verticalPadding
        self.value = value
    }
    
    public var body: some View {
        NavigationLink(value: value) {
            TertiaryButtonLabel(label: label, type: type, inverse: inverse, customTextColor: customTextColor, verticalPadding: verticalPadding)
        }
    }
}


struct TertiaryButtonLabel: View {
    @Environment(\.colorTheme) var colorTheme
    
    let label: LocalizedStringResource
    let type: TertiaryButtonType
    let inverse: Bool
    let customTextColor: Color?
    let verticalPadding: CGFloat
    
    var tintColor: Color {
        customTextColor ?? (inverse ? colorTheme.textColor.defaultTextInverse.colorValue : colorTheme.textColor.defaultText.colorValue)
    }
    
    var body: some View {
        HStack(spacing: SpaceToken.spaceSmall.size) {
            if case .leftIcon(let icon) = type {
                icon.image
                    .resizable()
                    .frame(width: 16, height: 16)
                    .accessibilityIdentifier("tertiaryLeadIcon")
            }
            if case .leftIconWithCounter(let counter) = type {
                Image(systemName: "\(counter).circle.fill")
                    .padding(.trailing, 2)
                    .accessibilityIdentifier("tertiaryLeadIconCounter")
            }
            Text(label)
                .textStyle(.buttonSmall)
                .buttonStyle(.navStyle)
                .accessibilityIdentifier("tertiaryLabel")
                
            if case .rightIcon(let icon) = type {
                icon.image
                    .resizable()
                    .frame(width: 16, height: 16)
                    .accessibilityIdentifier("tertiaryTrailIcon")
            }
        }
        .overlay(alignment: .bottom) {
            if case .underline = type {
                Rectangle()
                    .frame(height: 1)
                    .offset(y: 4)
            }
        }
        .padding(.vertical, verticalPadding) // Increases Button Tapable Size
        .tint(tintColor)
    }
}

public struct NavigationButtonStyle: ButtonStyle {
    public func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.97 : 1.0)
            .animation(.easeInOut, value: configuration.isPressed)
    }
}

extension ButtonStyle where Self == NavigationButtonStyle {
    public static var navStyle: NavigationButtonStyle { .init() }
}


#Preview {
    @Previewable @State var counter: Int = 3
    VStack {
        VStack(spacing: 20) {
            TertiaryButton("Button") { print("No Icon Activated")}
            TertiaryButton("Button", type: .leftIcon(icon: .system(type: .search))) { print("Search Button Activated")}
            TertiaryButton("Button", type: .rightIcon(icon: .system(type: .arrow_forward))) { print("Search Button Activated")}
            TertiaryButton("Button", type: .rightIcon(icon: .system(type: .arrow_right))) { print("Search Button Activated")}
            
            TertiaryButton("Button", type: .underline) {
                print("Underline Button Activated")
            }
            
            TertiaryButton("Button", type: .leftIconWithCounter(counter: counter)) {
                counter += 1
            }
        }
        
        Divider()
        // Inverse
        Text("Inverse")
        VStack(spacing: 20) {
            TertiaryButton("Button", inverse: true) { print("No Icon Activated")}
            TertiaryButton("Button",
                           type: .leftIcon(icon: .system(type: .search)),
                           inverse: true
            ) { print("Search Button Activated")}
            TertiaryButton("Button", type: .rightIcon(icon: .system(type: .external_arrow)), inverse: true) { print("Search Button Activated")}
            TertiaryButton("Button", type: .rightIcon(icon: .system(type: .arrow_right)), inverse: true) { print("Search Button Activated")}
            
            TertiaryButton("Button", type: .underline, inverse: true) {
                print("Underline Button Activated")
            }
            
            TertiaryButton("Button", type: .leftIconWithCounter(counter: counter), inverse: true) {
                counter += 1
            }
        }
        .padding()
        .background(Color.black)
    }
}
