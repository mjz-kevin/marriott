//
//  Scaffold.swift
//  UXL
//
//  Created by Nobel on 2025/8/14.
//

import SwiftUI
import UIKit

struct Scaffold<Content: View>: View {
    let appBarMode: AppBar.Mode
    let title: String
    let subtitle: String?
    let icon: Icon?
    let leading: ActionItem?
    let actions: [ActionItem]
    let bottom: AnyView?
    let accessory: AnyView?
    var content: Content
    var needDismiss: Bool = true
    var scrollPosition: Binding<ScrollPosition>?
    var scrollOffset: Binding<CGFloat>?
    var showsDivider: Bool = true
    
    @Environment(\.dismiss) private var dismiss
    @Environment(\.isPresented) private var isPresented
    @Environment(\.navControl) private var navControl
    @Environment(\.refresh) private var refresh
    
    let appBarDefaultHeight = 64.0
    
    @State private var scrollOffsetY: Double = 0.0
    @State private var isScrolled: Bool = false
    @State private var largeTitleHeight = 0.0
    @State private var appBarHeight = 0.0
    
    @State private var isAppeared = false
    @State private var canPop = false
    
    /// Inline style scaffold
    init(
        title: String,
        leading: ActionItem? = nil,
        actions: [ActionItem] = [],
        bottom: AnyView? = nil,
        needDismiss: Bool = true,
        scrollPosition: Binding<ScrollPosition>? = nil,
        scrollOffset: Binding<CGFloat>? = nil,
        showsDivider: Bool = true,
        @ViewBuilder content: () -> Content,
    ) {
        self.appBarMode = .inline
        self.title = title
        self.subtitle = nil
        self.icon = nil
        self.leading = leading
        self.actions = actions
        self.bottom = bottom
        self.accessory = nil
        self.needDismiss = needDismiss
        self.scrollPosition = scrollPosition
        self.scrollOffset = scrollOffset
        self.showsDivider = showsDivider
        self.content = content()
    }
    
    /// Large title style scaffold, with subtitle and accessory support
    init(
        largeTitle: String,
        subtitle: String? = nil,
        icon: Icon? = nil,
        leading: ActionItem? = nil,
        actions: [ActionItem] = [],
        bottom: AnyView? = nil,
        accessory: AnyView? = nil,
        needDismiss: Bool = true,
        scrollPosition: Binding<ScrollPosition>? = nil,
        scrollOffset: Binding<CGFloat>? = nil,
        showsDivider: Bool = true,
        @ViewBuilder content: () -> Content,
    ) {
        self.appBarMode = .largeTitle
        self.title = largeTitle
        self.subtitle = subtitle
        self.icon = icon
        self.leading = leading
        self.actions = actions
        self.bottom = bottom
        self.accessory = accessory
        self.needDismiss = needDismiss
        self.scrollPosition = scrollPosition
        self.scrollOffset = scrollOffset
        self.showsDivider = showsDivider
        self.content = content()
    }
    
    public var body: some View {
        GeometryReader { geometry in
            ScrollViewReader { _ in
                ScrollView {
                    VStack(spacing: 0) {
                        if appBarMode == .largeTitle {
                            LargeTitle(
                                title: title,
                                subtitle: subtitle,
                                icon: icon,
                                bottom: bottom,
                                accessory: accessory
                            )
                            .onGeometryChange(for: Double.self) { geometry in
                                geometry.size.height
                            } action: { _, newValue in
                                largeTitleHeight = newValue
                            }
                            .offset(y: refresh == nil ? min(0, scrollOffsetY) : 0)
                        }
                        content
                    }
                    .optionalScrollTargetLayout(scrollPosition != nil)
                }
                .optionalScrollPosition(scrollPosition)
                .onScrollGeometryChange(for: Double.self) { geometry in
                    geometry.contentOffset.y
                } action: { _, newValue in
                    scrollOffsetY = newValue + geometry.safeAreaInsets.top + appBarHeight
                    withAnimation(.easeInOut(duration: 0.15)) {
                        isScrolled = scrollOffsetY > largeTitleHeight
                    }
                }
                .onScrollGeometryChange(for: CGFloat.self) { geometry in
                    geometry.contentOffset.y + geometry.contentInsets.top
                } action: { _, newValue in
                    scrollOffset?.wrappedValue = newValue
                }
                .safeAreaInset(edge: .top, spacing: 0) {
                    AppBar(
                        height: appBarDefaultHeight,
                        mode: appBarDisplayMode,
                        title: title,
                        subtitle: subtitle,
                        leading: leadingItem,
                        actions: actionItems,
                        bottom: bottom,
                        isShowDivider: isShowDivider
                    )
                    .onGeometryChange(for: Double.self) { proxy in
                        proxy.size.height
                    } action: { newValue in
                        appBarHeight = newValue
                    }
                }
            }
        }
        .toolbarVisibility(.hidden, for: .navigationBar)
        .task {
            if !isAppeared {
                // Only read once when initializing
                if !needDismiss {
                    canPop = !needDismiss
                } else {
                    canPop = navControl.canPop
                }
                isAppeared = true
            }
        }
    }
    
    var appBarDisplayMode: AppBar.Mode {
        appBarMode == .largeTitle ? (isScrolled ? .inline : .largeTitle) : appBarMode
    }
    
    var leadingItem: ActionItem? {
        if let accessory, appBarMode == .largeTitle, isScrolled {
            .custom(accessory)
        } else {
            leading ?? (canPop ? .back(action: dismiss.callAsFunction) : nil)
        }
    }
    
    var actionItems: [ActionItem] {
        if isPresented && !canPop {
            return actions + [.dismiss(action: dismiss.callAsFunction)]
        }
        return actions
    }
    
    var isShowDivider: Bool {
        guard showsDivider else { return false }

        return switch appBarMode {
        case .inline:
            scrollOffsetY > 0
        case .largeTitle:
            scrollOffsetY > largeTitleHeight
        }
    }
}

#Preview("Large Title") {
    Scaffold(
        largeTitle: "Title",
        subtitle: "Subtitle",
        icon: .system(type: .add),
        accessory: AnyView(TertiaryButton("Action", action: { print("Button Tapped")}))
    ) {
        DemoListView()
    }
    .background(.theme.background.base)
}

#Preview("Inline") {
    Scaffold(
        title: "Title",
        leading: .back(action: {})
    ) {
        DemoListView()
    }
    .background(.theme.background.base)
    .environment(\.colorScheme, .dark)
}

#Preview("Large Title + Refresh") {
    Scaffold(
        largeTitle: "Title",
        subtitle: "Subtitle",
        icon: .system(type: .add),
        accessory: AnyView(TertiaryButton("Action", action: { print("Button Tapped")}))
    ) {
        DemoListView()
    }
    .background(.theme.background.base)
    .environment(\.colorScheme, .dark)
    .refreshable {
        print(Date())
    }
}

#Preview("Inline + Refresh") {
    Scaffold(
        title: "Title",
        leading: .back(action: {})
    ) {
        DemoListView()
    }
    .background(.theme.background.base)
    .refreshable {
        print(Date())
    }
}

public extension View {
    func scaffold(
        title: String,
        leading: ActionItem? = nil,
        actions: [ActionItem] = [],
        bottom: AnyView? = nil,
        needDismiss: Bool = true,
        scrollPosition: Binding<ScrollPosition>? = nil,
        scrollOffset: Binding<CGFloat>? = nil,
        showsDivider: Bool = true
    ) -> some View {
        Scaffold(
            title: title,
            leading: leading,
            actions: actions,
            bottom: bottom,
            needDismiss: needDismiss,
            scrollPosition: scrollPosition,
            scrollOffset: scrollOffset,
            showsDivider: showsDivider
        ) {
            self
        }
    }
    
    func scaffold(
        largeTitle: String,
        subtitle: String? = nil,
        icon: Icon? = nil,
        leading: ActionItem? = nil,
        actions: [ActionItem] = [],
        bottom: AnyView? = nil,
        accessory: AnyView? = nil,
        needDismiss: Bool = true,
        scrollPosition: Binding<ScrollPosition>? = nil,
        scrollOffset: Binding<CGFloat>? = nil,
        showsDivider: Bool = true
    ) -> some View {
        Scaffold(
            largeTitle: largeTitle,
            subtitle: subtitle,
            icon: icon,
            leading: leading,
            actions: actions,
            bottom: bottom,
            accessory: accessory,
            needDismiss: needDismiss,
            scrollPosition: scrollPosition,
            scrollOffset: scrollOffset,
            showsDivider: showsDivider
        ) {
            self
        }
    }
}

private extension View {
    @ViewBuilder
    func optionalScrollPosition(_ position: Binding<ScrollPosition>?) -> some View {
        if let position {
            self.scrollPosition(position, anchor: .top)
        } else {
            self
        }
    }
    
    @ViewBuilder
    func optionalScrollTargetLayout(_ isEnabled: Bool) -> some View {
        if isEnabled {
            self.scrollTargetLayout()
        } else {
            self
        }
    }
}

extension UINavigationController: @retroactive UIGestureRecognizerDelegate {
    override open func viewDidLoad() {
        super.viewDidLoad()
        interactivePopGestureRecognizer?.delegate = self
    }
    
    public func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        return viewControllers.count > 1
    }
    
    public func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldRecognizeSimultaneouslyWith otherGestureRecognizer: UIGestureRecognizer) -> Bool {
        true
    }
}

fileprivate struct DemoListView: View {
    var body: some View {
        VStack(spacing: 0) {
            VStack(spacing: 0) {
                LinkListItem(type: .large, headline: "List Item")
                LinkListItem(type: .large, headline: "List Item")
                LinkListItem(type: .large, headline: "List Item")
                LinkListItem(type: .large, headline: "List Item", noDivider: true)
            }
            .padding(.horizontal, .spaceRole.appMargin)
            .background(.theme.background.content)
            VStack(spacing: 0) {
                LinkListItem(type: .large, headline: "List Item")
                LinkListItem(type: .large, headline: "List Item")
                LinkListItem(type: .large, headline: "List Item")
                LinkListItem(type: .large, headline: "List Item")
            }
            .padding(.horizontal, .spaceRole.appMargin)
        }
    }
}
