//
//  AppBar.swift
//  CommonUI
//
//  Created by Nobel on 2025/8/26.
//

import SwiftUI

public struct AppBar: View {
    let height: Double
    let mode: Mode
    let title: String
    let subtitle: String?
    let leading: ActionItem?
    let actions: [ActionItem]
    let bottom: AnyView?
    let isShowDivider: Bool
    
    public init(
        height: Double = 64.0,
        mode: Mode = .inline,
        title: String,
        subtitle: String? = nil,
        leading: ActionItem? = nil,
        actions: [ActionItem] = [],
        bottom: AnyView? = nil,
        isShowDivider: Bool = false
    ) {
        self.height = height
        self.mode = mode
        self.title = title
        self.subtitle = subtitle
        self.leading = leading
        self.actions = actions
        self.bottom = bottom
        self.isShowDivider = isShowDivider
    }
    
    public var body: some View {
        CustomLayout(defaultHeight: height) {
            if let leading {
                leading
                    .transition(.identity)
                    .tag(AppBar.Element.leading)
            }
            
            HStack(spacing: .space.large) {
                ForEach(actions) { $0 }
            }
            .transition(.identity)
            .tag(Element.actions)
            
            if mode == .inline {
                Text(title)
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                    .transition(.move(edge: .bottom).combined(with: .blurReplace))
                    .tag(Element.title)
                    .accessibilityIdentifier("customAppBarTitle")
            }
            
            if mode == .inline,
               let bottom {
                bottom
                    .tag(Element.bottom)
            }
        }
        .background(.theme.background.content)
        .overlay(alignment: .bottom) {
            if isShowDivider {
                Rectangle()
                    .fill(.theme.uiElement.divider)
                    .frame(height: 1)
                    .transition(.opacity)
            }
        }
    }
}

#Preview {
    ScrollView {
        AppBar(
            title: "AppBar"
        )
        AppBar(
            title: "AppBar",
            leading: .back(action: {}),
        )
        AppBar(
            title: "AppBar",
            leading: .back(action: {}),
            actions: [.dismiss(action: {})]
        )
        AppBar(
            title: "AppBar",
            actions: [.dismiss(action: {})]
        )
        AppBar(
            title: "AppBar",
            actions: [
                .text("Action", action: {})
            ]
        )
        AppBar(
            title: "AppBar",
            actions: [
                .custom(AnyView(PrimaryButton("Action", type: .small, action: {})))
            ]
        )
    }
    .background(.theme.background.base)
}
