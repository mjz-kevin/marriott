//
//  ActionChip.swift
//  CommonUI
//
//  figma-name: m-chip-action
//  figma-type: molecule
//  figma-link: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=21376-12528&m=dev
//
//  Created by Bain Kennedy on 10/23/24.
//


import SwiftUI

///
/// - Behavior:  Action chips can trigger an action or show progress and confirmation. When presented in a list, the chips should either stack or scroll horizontally if its width (due to the number of buttons, exceeds the available viewport width.  Each chip maintains a minnimum padding of 12px.  If the chips fall short of filling the screen, their width will be stretched to fill it entirely. Chips truncate at a max width of 200px.
///
public struct ActionChip: View {
    @Environment(\.colorTheme) var colorTheme
    
    var label: LocalizedStringResource
    var image: Image?
    
    var stretch: Bool
    
    var action: (() -> Void)
    
//    @available(*, deprecated, message: "Use init(_ label: LocalizedStringResource, icon: Icon, stretch: Bool = false, action: @escaping () -> Void) instead")
//    /// - Parameter label - The text you would like to display in the chip
//    /// - Parameter icon - The Bonvoy Icon to use as the label image
//    /// - Parameter stretch - Whether the chip should stretch
//    /// - Parameter action - Closure for the action to take on pressing the chip
//    public init(_ label: String, icon: Icon, stretch: Bool = false, action: @escaping () -> Void) {
//        self.label = LocalizedStringResource(stringLiteral: label)
//        self.image = Image(icon: icon)
//        self.stretch = stretch
//        self.action = action
//    }
//    
//    @available(*, deprecated, message: "Use init(_ label: LocalizedStringResource, image: Image? = nil, stretch: Bool = false, action: @escaping () -> Void) instead")
//    /// - Parameter label - The text you would like to display in the chip
//    /// - Parameter image - [Optional] The SwiftUI Image to use as the label image
//    /// - Parameter stretch - Whether the chip should stretch
//    /// - Parameter action - Closure for the action to take on pressing the chip
//    public init(_ label: String, image: Image? = nil, stretch: Bool = false, action: @escaping () -> Void) {
//        self.label = LocalizedStringResource(stringLiteral: label)
//        self.image = image
//        self.stretch = stretch
//        self.action = action
//    }
//    
    /// - Parameter label - The text you would like to display in the chip
    /// - Parameter icon - The Bonvoy Icon to use as the label image
    /// - Parameter stretch - Whether the chip should stretch
    /// - Parameter action - Closure for the action to take on pressing the chip
    public init(_ label: LocalizedStringResource, icon: Icon, stretch: Bool = false, action: @escaping () -> Void) {
        self.label = label
        self.image = Image(icon: icon)
        self.stretch = stretch
        self.action = action
    }
    
    /// - Parameter label - The text you would like to display in the chip
    /// - Parameter image - [Optional] The SwiftUI Image to use as the label image
    /// - Parameter stretch - Whether the chip should stretch
    /// - Parameter action - Closure for the action to take on pressing the chip
    public init(_ label: LocalizedStringResource, image: Image? = nil, stretch: Bool = false, action: @escaping () -> Void) {
        self.label = label
        self.image = image
        self.stretch = stretch
        self.action = action
    }
    
    public var body: some View {
        Button {
            action()
        } label: {
            HStack {
                if let image {
                    image
                }
                Text(label)
                    .lineLimit(1)
                    .padding(.vertical, 12)
            }
            .padding(.leading, 12)
            .padding(.trailing, SpaceToken.spaceLarge.size)
            .textStyle(.buttonSmall)
            .frame(minWidth: 44, maxWidth: stretch ? .infinity : 200)
            .tint(colorTheme.textColor.defaultText.colorValue)
            .background(colorTheme.backgroundColor.actionTertiary.colorValue)
            .cornerRadius(BorderStyleModifier.BorderRadius.borderRadiusMedium.radius)
        }
    }
    
    
}


#Preview("With Bonvoy Icon") {
    ScrollView(.horizontal) {
        HStack {
            ActionChip(LocalizedStringResource(stringLiteral: "Action Chip"), icon: .hospitality(type: .location)) {
                print("Action Chip Pressed.")
            }
            ActionChip(LocalizedStringResource(stringLiteral: "Action Chip"), icon: .hospitality(type: .location)) {
                print("Action Chip Pressed.")
            }
            ActionChip(LocalizedStringResource(stringLiteral: "Action Chip"), icon: .hospitality(type: .location)) {
                print("Action Chip Pressed.")
            }
            ActionChip(LocalizedStringResource(stringLiteral: "Action Chip"), icon: .hospitality(type: .location)) {
                print("Action Chip Pressed.")
            }
        }
        

    }
    .safeAreaPadding(.horizontal)
    .scrollIndicators(.never)
    
}

#Preview("With Image") {
    ActionChip(LocalizedStringResource(stringLiteral: "Action Chip"), image: Image(systemName: "location"), stretch: true) {
        print("Action Chip Pressed.")
    }
}

#Preview("Without Image") {
    HStack {
        ActionChip(LocalizedStringResource(stringLiteral: "Action Chip"), stretch: true) {
            print("Action Chip Pressed.")
        }
    }.padding()
}
