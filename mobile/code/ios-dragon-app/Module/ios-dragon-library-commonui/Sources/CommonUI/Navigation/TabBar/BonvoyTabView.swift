//
//  BonvoyTabView.swift
//  CommonUI
//
//  Created by Bain Kennedy on 8/6/25.
//

import Combine
import SwiftUI

/// Container view that combines TabView with BonvoyTabBar and handles visibility management
public struct BonvoyTabView<Item: TabBarItem, Content: View>: View where Item.AllCases: RandomAccessCollection {
    @Binding public var selection: Item
    @State private var isBonvoyTabBarVisible = true
    @State var tabItemBadges: [Item: Bool] = [:]
    @State var tabAlternateIcons: [Item: Bool] = [:]
    @ViewBuilder public let content: Content
    @State private var tabReselectionSubjects: [Item: PassthroughSubject<Void, Never>] = [:]
    
    public init(selection: Binding<Item>, @ViewBuilder content: () -> Content) {
        self._selection = selection
        self.content = content()
    }
    
    public var body: some View {
        TabView(selection: $selection) {
            ForEach(subviews: content) { subview in
                let tag = subview.containerValues.tag(for: Item.self)
                let isEnabled = subview.containerValues.isBonvoyTabBadgeEnabled
                let _ = DispatchQueue.main.async {
                    guard let tag, let isEnabled else { return }
                    tabItemBadges[tag] = isEnabled
                }
                subview
                    .transformPreference(BonvoyTabBarHiddenPreferenceKey.self, { value in
                        if self.selection != tag {
                            /// To disable the value sent from unselected tab
                            /// This works since BonvoyTabBarHiddenPreferenceKey's `reduce` method uses `OR` to combine the next value
                            value = BonvoyTabBarHiddenPreferenceKey.defaultValue
                        }
                    })
                    .onPreferenceChange(BonvoyTabBadge.self) { badgeEnabled in
                        guard let tag else { return }
                        tabItemBadges[tag] = badgeEnabled
                    }
                    .onPreferenceChange(BonvoyTabAlternateIcon.self) { alternateEnabled in
                        guard let tag else { return }
                        tabAlternateIcons[tag] = alternateEnabled
                    }
                    .environment(\.tabReselectionPublisher, publisher(for: tag))
            }
        }
        .accessibilityIdentifier("\(selection)TabBarButton")
        .toolbar(.hidden, for: .tabBar)
        .ignoresSafeArea(edges: .bottom)
        .safeAreaInset(edge: .bottom, spacing: isBonvoyTabBarVisible ? nil : 0) {
            if isBonvoyTabBarVisible {
                BonvoyTabBar(selection: $selection) { item in
                    tabReselectionSubjects[item]?.send()
                }
                .transition(.move(edge: .bottom).combined(with: .opacity))
                .environment(\.tabItemBadges, tabItemBadges)
                .environment(\.tabAlternateIcons, tabAlternateIcons)
            } else {
                EmptyView()
            }
        }
        .onAppear {
            for item in Item.allCases {
                if tabReselectionSubjects[item] == nil {
                    tabReselectionSubjects[item] = PassthroughSubject()
                }
            }
        }
        .onBonvoyTabBarHiddenChange { isHidden in
            isBonvoyTabBarVisible = !isHidden
        }
        .environment(\.isBonvoyTabBarVisible, isBonvoyTabBarVisible)
    }
    
    private func publisher(for item: Item?) -> AnyPublisher<Void, Never> {
        if let item, let subject = tabReselectionSubjects[item]  {
            subject.eraseToAnyPublisher()
        } else {
            Empty().eraseToAnyPublisher()
        }
    }
}

public extension EnvironmentValues {
    @Entry var tabReselectionPublisher: AnyPublisher<Void, Never> = Empty().eraseToAnyPublisher()
}
