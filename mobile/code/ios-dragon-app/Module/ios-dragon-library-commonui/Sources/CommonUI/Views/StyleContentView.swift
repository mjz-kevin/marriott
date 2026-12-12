//
//  StyleContentView.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/10.
//  

import SwiftUI

struct StyleContentView<Content: View>: View {
    let content: () -> Content
    
    init(@ViewBuilder content: @escaping () -> Content) {
        self.content = content
    }
    
    public var body: some View {
        GroupBox(label: EmptyView(), content: content)
    }
}

public protocol ContentStyle {
    associatedtype Body : View
    
    @ViewBuilder @MainActor func makeBody(_ configuration: StyledContentConfiguration) -> Self.Body
}

public struct StyledContentConfiguration {
    public struct Content: View {
        let content: GroupBoxStyleConfiguration.Content
        public var body: some View {
            content
        }
    }
    let content: Content
}

struct ContainerGroupBoxStyle<Style: ContentStyle>: GroupBoxStyle {
    let style: Style
    
    func makeBody(configuration: Configuration) -> some View {
        style.makeBody(
            StyledContentConfiguration(
                content: StyledContentConfiguration.Content(
                    content: configuration.content
                )
            )
        )
    }
}

extension View {
    @ViewBuilder
    func contentStyle<S: ContentStyle>(_ style: S) -> some View {
        groupBoxStyle(ContainerGroupBoxStyle(style: style))
    }
}
