//
//  LargeTitle.swift
//  CommonUI
//
//  Created by Nobel on 2025/8/27.
//

import SwiftUI

struct LargeTitle: View {
    let title: String
    let subtitle: String?
    let icon: Icon?
    let bottom: AnyView?
    let accessory: AnyView?
    
    init(
        title: String,
        subtitle: String? = nil,
        icon: Icon? = nil,
        bottom: AnyView? = nil,
        accessory: AnyView? = nil
    ) {
        self.title = title
        self.subtitle = subtitle
        self.icon = icon
        self.bottom = bottom
        self.accessory = accessory
    }
    
    var body: some View {
        VStack(spacing: 0) {
            VStack(alignment: .leading, spacing: .space.large) {
                if let icon {
                    Image(icon: icon)
                        .resizable()
                        .frame(width: .spaceRole.iconLarge, height: .spaceRole.iconLarge)
                        .accessibilityIdentifier("navigationHeaderIcon")
                }
                VStack(spacing: .space.medium) {
                    if let subtitle {
                        Text(subtitle)
                            .textStyle(.overline)
                            .textCase(.uppercase)
                            .foregroundStyle(.theme.text.alternate)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .accessibilityIdentifier("navigationHeaderSubtitle")
                    }
                    HStack(spacing: .space.medium) {
                        Text(title)
                            .textStyle(.titleSmall)
                            .foregroundStyle(.theme.text.default)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .accessibilityIdentifier("navigationHeaderTitle")
                        accessory
                            .accessibilityIdentifier("navigationHeaderAccessory")
                    }
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.vertical, .space.large)
            if let bottom {
                bottom
            }
        }
        .background(.theme.background.content)
    }
}

#Preview {
    ScrollView {
        LargeTitle(
            title: "Title"
        )
        LargeTitle(
            title: "Title",
            subtitle: "Subtitle",
        )
        LargeTitle(
            title: "Title",
            subtitle: "Subtitle",
            accessory: AnyView(TertiaryButton("Action", action: {}))
        )
        LargeTitle(
            title: "Title",
            subtitle: "Subtitle",
            bottom: AnyView(
                HorizontalDivider()
                    .padding(.vertical, 8)
                    .padding(.horizontal, .spaceRole.appMargin)
            ),
            accessory: AnyView(TertiaryButton("Action", action: {}))
        )
        LargeTitle(
            title: "Title",
            accessory: AnyView(Image(icon: .system(type: .nav___account_alt)))
        )
        LargeTitle(
            title: "Title",
            subtitle: "Overline",
            icon: .system(type: .add),
            accessory: AnyView(TertiaryButton("Button", action: {}))
        )
    }
    .background(.theme.background.base)
}
