//
//  ToolTipButton.swift
//  CommonUI
//
//  figma-name: a-button-toolTip
//  figma-type: atom
//  figma-link: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=21248-11321&node-type=frame&m=dev
//
//  Created by Bain Kennedy on 10/29/24.
//


import SwiftUI

/// Tool Tip Button
/// Description: Tool tip buttons offer additional information may help the user but isn’t required to complete an action. Information icon is not image, it is unicode as part of the text. so it can be scalable.
/// Behavior: On tap, tool tip buttons initiate open a tool tip modal with additional information and optional CTAs.
public struct ToolTipButton: View {
    @Environment(\.colorTheme) var colorTheme
    
    var label: LocalizedStringResource
    var inverse: Bool = false
    var action: () -> Void
    
    var foregroundColor: Color? {
        inverse ?
            colorTheme.textColor.defaultTextInverse.colorValue :
            nil
    }
    
    /// - Parameter label: The label to show with the tooltip. The icon is always present.
    /// - Parameter inverse: Notification that should show inverse
    /// - Parameter action: The action to occur when the tool tip is tapped
    public init(_ label: LocalizedStringResource, inverse: Bool = false, action: @escaping () -> Void) {
        self.label = label
        self.inverse = inverse
        self.action = action
    }
    
    
    public var body: some View {
        Button {
           action()
        } label: {
            HStack {
                Text(label) + Text(" ⓘ").textScale(.secondary)
            }
            .padding()
        }
        .textStyle(.bodyExtraSmall)
//        .foregroundStyle(foregroundColor)
        .accessibilityIdentifier("toolTipButton")
    }
}


#Preview {
    HStack(spacing: 0) {
        VStack {
            Text("Regular")
            Divider()
            ToolTipButton("Tool Tip") { print("Tip Clicked") }
        }
        .padding()
        Divider()
        
        VStack {
            Text("Inverse").foregroundStyle(.white)
            Divider().preferredColorScheme(.dark)
            ToolTipButton("Tool Tip", inverse: true) { print("Tip Clicked") }
                
        }
        .frame(maxHeight: .infinity)
        .background(Color(uiColor: .darkGray))
    }
}
