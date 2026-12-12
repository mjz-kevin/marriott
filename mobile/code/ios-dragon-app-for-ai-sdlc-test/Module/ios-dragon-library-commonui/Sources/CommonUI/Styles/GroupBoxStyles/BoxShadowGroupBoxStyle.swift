//
//  BoxShadowGroupBoxStyle.swift
//  CommonUI
//
//  Created by Paul Kim on 10/14/25.
//

import SwiftUI

public struct BoxShadowGroupBoxStyle: GroupBoxStyle {
    private let labelStyle: TextStyleModifier.Style?
    private let contentStyle: TextStyleModifier.Style?

    public init(
        labelStyle: TextStyleModifier.Style? = .subtitleLarge,
        contentStyle: TextStyleModifier.Style? = .bodySmall
    ) {
        self.labelStyle = labelStyle
        self.contentStyle = contentStyle
    }

    public func makeBody(configuration: Configuration) -> some View {
        VStack(alignment: .leading, spacing: .space.demiXLarge) {
            styledLabel(configuration.label)
            styledContent(configuration.content)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.vertical, .space.xLarge)
        .safeAreaPadding(.horizontal, .spaceRole.appMargin)
        .background(.theme.background.content)
        .shadow(type: .shadow04)
    }

    @ViewBuilder
    private func styledLabel(_ label: Configuration.Label) -> some View {
        if let labelStyle {
            label
                .textStyle(labelStyle)
                .foregroundStyle(.theme.text.default)
        } else {
            label
                .foregroundStyle(.theme.text.default)
        }
    }

    @ViewBuilder
    private func styledContent(_ content: Configuration.Content) -> some View {
        if let contentStyle {
            content
                .textStyle(contentStyle)
                .foregroundStyle(.theme.text.default)
        } else {
            content
                .foregroundStyle(.theme.text.default)
        }
    }
}

public extension GroupBoxStyle where Self == BoxShadowGroupBoxStyle {
    static var boxShadow: Self { .init() }

    /// Box-shadow section style with optional typography overrides. Pass `nil` for either style to leave that region's typography to its content.
    static func boxShadow(
        labelStyle: TextStyleModifier.Style? = .subtitleLarge,
        contentStyle: TextStyleModifier.Style? = .bodySmall
    ) -> Self {
        .init(labelStyle: labelStyle, contentStyle: contentStyle)
    }
}

#Preview {
    VStack(spacing: 16) {
        GroupBox("Header") {
            Text("Content")
        }
        .groupBoxStyle(.boxShadow)

        GroupBox {
            Text("Content")
        } label: {
            Text("Header with Footer")
        }
        .groupBoxStyle(.boxShadow)

        GroupBox("Top") {
            ListStack {
                ListImageLink(image: Image("Preview/Golf", bundle: .module), title: "Golf") {

                }

                ListLink("Link", leadingIcon: .system(type: .mail)) {

                }

                ListItemSmall("Small Item", leadingIcon: .system(type: .account)) {
                    Text("Some body text")
                } onTap: {

                }
            }
            .listStackStyle(.separatedList)
        }
        .groupBoxStyle(.boxShadow)
    }
}
