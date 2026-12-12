//
//  MarriottPicker.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/10.
//  

import SwiftUI

public extension ContainerValues {
    @Entry var pick: () -> Void = { }
    @Entry var isPicked: Bool = false
}

public struct MarriottPickerView<Selection: Hashable, Content: View>: View {
    @Binding var selection: Selection
    let content: Content
    
    public init(selection: Binding<Selection>, @ViewBuilder content: () -> Content) {
        self._selection = selection
        self.content = content()
    }
    
    public var body: some View {
        StyleContentView {
            ForEach(subviews: content) { subview in
                let tag = subview.containerValues.tag(for: Selection.self)
                subview
                    .containerValue(\.isPicked, tag == selection)
                    .containerValue(\.pick, {
                        if let tag {
                            selection = tag
                        }
                    })
            }
        }
    }
}

public protocol MarriottPickerStyle: ContentStyle { }

extension View {
    @ViewBuilder
    public func marriottPickerStyle<S: MarriottPickerStyle>(_ style: S) -> some View {
        contentStyle(style)
    }
}

public struct NamespaceView<Content: View>: View {
    @Namespace var namespace
    let content: (Namespace.ID) -> Content
    
    init(@ViewBuilder content: @escaping (Namespace.ID) -> Content) {
        self.content = content
    }
    
    public var body: some View {
        content(namespace)
    }
}

public extension MarriottPickerStyle where Self == SegmentedPickerStyle {
    @MainActor static func segmented(_ theme: ThemeStyle = .theme.icon.decorative) -> SegmentedPickerStyle {
        SegmentedPickerStyle(style: AnyShapeStyle(theme))
    }
    
    @MainActor static func segmented(_ color: Color) -> SegmentedPickerStyle {
        SegmentedPickerStyle(style: AnyShapeStyle(color))
    }
}

@MainActor
public struct SegmentedPickerStyle: MarriottPickerStyle {
    let style: AnyShapeStyle

    @ViewBuilder
    public func makeBody(_ configuration: StyledContentConfiguration) -> some View {
        NamespaceView { namespace in
            HStack(space: .demiXLarge) {
                ForEach(subviews: configuration.content) { subview in
                    let pick = subview.containerValues[keyPath: \.pick]
                    let isPicked = subview.containerValues[keyPath: \.isPicked]

                    subview
                        .fixedSize(horizontal: true, vertical: false)
                        .overlay(alignment: .bottom) {
                            if isPicked {
                                UnevenRoundedRectangle(
                                    topLeadingRadius: 100,
                                    topTrailingRadius: 100
                                )
                                .foregroundStyle(style)
                                .frame(height: 3)
                                .matchedGeometryEffect(id: "underline", in: namespace)
                            }
                        }
                        .onTapGesture {
                            pick()
                        }
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
}

