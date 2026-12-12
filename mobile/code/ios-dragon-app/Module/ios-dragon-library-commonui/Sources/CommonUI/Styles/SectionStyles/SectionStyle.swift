//
//  SectionStyle.swift
//  CommonUI
//
//  Created by Paul Kim on 4/7/25.
//

import SwiftUI

/// A protocol that defines how a Section should be styled.
///
/// Similar to SwiftUI's built-in style protocols like ButtonStyle or PickerStyle,
/// this protocol allows for customizing the appearance and behavior of a Section.
public protocol SectionStyle: DynamicProperty {
    associatedtype Body: View
    
    typealias Configuration = SectionStyleConfiguration
    
    @MainActor @ViewBuilder
    func makeBody(configuration: Configuration) -> Body
}

/// The properties of a Section.
@MainActor
public struct SectionStyleConfiguration {

    private let _section: Any?
    
    public var section: SectionCollection.Element {
        return _section as! SectionCollection.Element
    }
    
    init(section: SectionCollection.Element) {
        self._section = section
    }
    
}

/// An environment key for storing the current Section style.
struct SectionStyleKey: @preconcurrency EnvironmentKey {
    /// The default style to use when no specific style is provided.
    @MainActor
    static let defaultValue: any SectionStyle = DefaultSectionStyle()
}

public extension EnvironmentValues {
    /// The current Section style from the environment.
    var sectionStyle: any SectionStyle {
        get { self[SectionStyleKey.self] }
        set { self[SectionStyleKey.self] = newValue }
    }
}

/// A view modifier that applies a section style to a view.
struct SectionStyleModifier: ViewModifier {
    @Environment(\.sectionStyle) private var style

    func body(content: Content) -> some View {
        Group(sections: content) { sections in
            ForEach(sections) { section in
                let configuration = SectionStyleConfiguration(section: section)
                AnyView(style.makeBody(configuration: configuration))
                    .safeAreaPadding(
                        EdgeInsets(
                            top: configuration.section.containerValues.sectionTopPadding ?? 24,
                            leading: configuration.section.containerValues.sectionLeadingPadding ?? 32,
                            bottom: configuration.section.containerValues.sectionBottomPadding ?? 24,
                            trailing: configuration.section.containerValues.sectionTrailingPadding ?? 32
                        )
                    )
            }
        }
    }
}

public extension View {
    /// Sets the style for sections within this view.
    ///
    /// - Parameter style: The style to use for sections within this view.
    /// - Returns: A view with the modified section style.
    func sectionStyle(_ style: some SectionStyle) -> some View {
        self.modifier(SectionStyleModifier())
            .environment(\.sectionStyle, style)
    }
    
}

struct DefaultSectionStyle: SectionStyle {

    func makeBody(configuration: Configuration) -> some View {
        VStack(alignment: .leading, spacing: 16) {
            configuration.section.header
                .textStyle(.subtitleLarge)
                .foregroundStyle(.theme.text.default)
            configuration.section.content
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
            configuration.section.footer
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
        }
//        .padding(
//            EdgeInsets(
//                top: 24,
//                leading: 32,
//                bottom: 24,
//                trailing: 32
//            )
//        )
    }

}

extension ContainerValues {
    @Entry var sectionTopPadding: CGFloat? = nil
    @Entry var sectionBottomPadding: CGFloat? = nil
    @Entry var sectionLeadingPadding: CGFloat? = nil
    @Entry var sectionTrailingPadding: CGFloat? = nil
}

public extension View {
    
//    @ViewBuilder
//    func sectionBackground(_ style: ShapeStyle) -> some View {
//        if #available(iOS 18.0, *) {
//            containerValue(\.sectionBackground, style)
//        } else {
//            self
//        }
//    }
    
    @ViewBuilder
    func sectionPadding(_ insets: EdgeInsets) -> some View {
        self
            .containerValue(\.sectionTopPadding, insets.top)
            .containerValue(\.sectionBottomPadding, insets.bottom)
            .containerValue(\.sectionLeadingPadding, insets.leading)
            .containerValue(\.sectionTrailingPadding, insets.trailing)
    }
    
    @ViewBuilder
    func sectionPadding(_ edges: Edge.Set, _ length: CGFloat?) -> some View {
        switch edges {
        case .top:
            self
                .containerValue(\.sectionTopPadding, length)
        case .bottom:
            self
                .containerValue(\.sectionBottomPadding, length)
        case .leading:
            self
                .containerValue(\.sectionLeadingPadding, length)
        case .trailing:
            self
                .containerValue(\.sectionTrailingPadding, length)
        case .horizontal:
            self
                .containerValue(\.sectionLeadingPadding, length)
                .containerValue(\.sectionTrailingPadding, length)
        case .vertical:
            self
                .containerValue(\.sectionTopPadding, length)
                .containerValue(\.sectionBottomPadding, length)
        case .all:
            self
                .containerValue(\.sectionTopPadding, length)
                .containerValue(\.sectionBottomPadding, length)
                .containerValue(\.sectionLeadingPadding, length)
                .containerValue(\.sectionTrailingPadding, length)
        default:
            self
        }
    }
    
//    @ViewBuilder
//    func sectionPadding(_ edges: Edge.Set, _ spaceToken: SpaceToken?) -> some View {
//        sectionPadding(edges, spaceToken?.size)
//    }
    
}

#Preview {
    
    Section {
        Text("Content")
    } header: {
        Text("Header")
    } footer: {
        Text("Footer")
    }
//    .sectionStyle(DefaultSectionStyle())
    
}
