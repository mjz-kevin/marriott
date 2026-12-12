//
//  ListStack.swift
//  CommonUI
//
//  Created by Paul Kim on 3/26/25.
//

import SwiftUI

/// A container view that can be styled using the ListStackStyle protocol.
public struct ListStack<Content: View>: View {
    
    @Environment(\.listStackStyle) private var style
    let content: Content
    
    public init(@ViewBuilder content: () -> Content) {
        self.content = content()
    }

    public var body: some View {
        Group(subviews: content) { subviewsCollection in
            let configuration = ListStackStyleConfiguration(subviewsCollection: subviewsCollection)
            AnyView(style.makeBody(configuration: configuration))
        }
    }
    
}

/// A type that applies a custom appearance to all ListStacks within a view.
public protocol ListStackStyle: DynamicProperty {
    associatedtype Body: View
    
    typealias Configuration = ListStackStyleConfiguration
    
    @MainActor @ViewBuilder
    func makeBody(configuration: Configuration) -> Body
}


/// The properties of a ListStack.
@MainActor
public struct ListStackStyleConfiguration {

    let subviewsCollection: SubviewsCollection

    init(subviewsCollection: SubviewsCollection) {
        self.subviewsCollection = subviewsCollection
    }
}

/// An environment key for storing the current ListStack style.
struct ListStackStyleKey: @preconcurrency EnvironmentKey {
    @MainActor
    static let defaultValue: any ListStackStyle = SeparatedListStackStyle()
}

public extension EnvironmentValues {
    var listStackStyle: any ListStackStyle {
        get { self[ListStackStyleKey.self] }
        set { self[ListStackStyleKey.self] = newValue }
    }
}

public extension View {
    /// Sets the style for ListStack views within this view.
    ///
    /// - Parameter style: The style to use for ListStack views within this view.
    /// - Returns: A view with the modified ListStack style.
    func listStackStyle(_ style: some ListStackStyle) -> some View {
        environment(\.listStackStyle, style)
    }
}


// MARK: - Container Values

//@available(iOS 18.0, *)
//extension ContainerValues {
//    @Entry var listStackItemTopPadding: CGFloat? = nil
//    @Entry var listStackItemBottomPadding: CGFloat? = nil
//    @Entry var listStackItemLeadingPadding: CGFloat? = nil
//    @Entry var listStackItemTrailingPadding: CGFloat? = nil
//}
//
//public extension View {
//
//    @ViewBuilder
//    func listStackItemPadding(_ insets: EdgeInsets) -> some View {
//        if #available(iOS 18.0, *) {
//            self
//                .containerValue(\.listStackItemTopPadding, insets.top)
//                .containerValue(\.listStackItemBottomPadding, insets.bottom)
//                .containerValue(\.listStackItemLeadingPadding, insets.leading)
//                .containerValue(\.listStackItemTrailingPadding, insets.trailing)
//        } else {
//            self.safeAreaPadding(insets)
//        }
//    }
//
//    @ViewBuilder
//    func listStackItemPadding(_ edges: Edge.Set, _ length: CGFloat?) -> some View {
//        if #available(iOS 18.0, *) {
//            switch edges {
//            case .top:
//                self
//                    .containerValue(\.listStackItemTopPadding, length)
//            case .bottom:
//                self
//                    .containerValue(\.listStackItemBottomPadding, length)
//            case .leading:
//                self
//                    .containerValue(\.listStackItemLeadingPadding, length)
//            case .trailing:
//                self
//                    .containerValue(\.listStackItemTrailingPadding, length)
//            case .horizontal:
//                self
//                    .containerValue(\.listStackItemLeadingPadding, length)
//                    .containerValue(\.listStackItemTrailingPadding, length)
//            case .vertical:
//                self
//                    .containerValue(\.listStackItemTopPadding, length)
//                    .containerValue(\.listStackItemBottomPadding, length)
//            case .all:
//                self
//                    .containerValue(\.listStackItemTopPadding, length)
//                    .containerValue(\.listStackItemBottomPadding, length)
//                    .containerValue(\.listStackItemLeadingPadding, length)
//                    .containerValue(\.listStackItemTrailingPadding, length)
//            default:
//                self
//            }
//        } else {
//            safeAreaPadding(edges, length)
//        }
//    }
//}


#Preview {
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
    .previewLocale()
}

