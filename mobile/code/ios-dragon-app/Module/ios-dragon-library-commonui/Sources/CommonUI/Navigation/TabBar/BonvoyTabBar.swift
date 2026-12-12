//
//  BonvoyTabBar.swift
//  CommonUI
//
//  Created by Bain Kennedy on 8/6/25.
//

import SwiftUI

/// Generic tab bar component that works with any TabBarItem conforming type
public struct BonvoyTabBar<Item: TabBarItem>: View where Item.AllCases: RandomAccessCollection {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.tabItemBadges) var tabItemBadges
    @Environment(\.tabAlternateIcons) var tabAlternateIcons
    
    @Binding public var selection: Item
    @Namespace private var namespace
    private var onReselect: (Item) -> Void
    
    public init(selection: Binding<Item>, onReselect: @escaping (Item) -> Void) {
        self._selection = selection
        self.onReselect = onReselect
    }
    
    public var body: some View {
        Grid {
            GridRow {
                ForEach(Item.allCases, id: \.self) { item in
                    tabButton(for: item)
                }
            }
        }
        .padding(.horizontal, .space.demiXLarge)
        .background(.theme.background.content)
        .preference(key: BonvoyTabBarVisibilityPreferenceKey.self, value: true)
    }
    
    @ViewBuilder
    private func tabButton(for item: Item) -> some View {
        VStack(spacing: 4) {
            Group {
                if let alternateIcon = item.alternateIcon {
                    let alternateEnabled = tabAlternateIcons[item] ?? false
                    let showAlternate = alternateEnabled && selection == item
                    AnimatedTabBarIconTransition(
                        primary: selection == item ? item.selectedIcon : item.icon,
                        alternate: alternateIcon,
                        showAlternate: showAlternate
                    )
                } else if selection == item {
                    item.selectedIcon.image
                } else {
                    item.icon.image
                }
            }
            .overlay(alignment: .topTrailing) {
                if tabItemBadges[item] ?? false {
                    Circle()
                        .foregroundStyle(.theme.uiElement.badgeIndicator)
                        .frame(width: 12, height: 12)
                        .offset(x: 6)
                }
            }
            .frame(width: 24, height: 24)
            .scaleEffect(selection == item ? 1.1 : 1.0)
            .animation(.spring(response: 0.3, dampingFraction: 0.7), value: selection)
                
            Text(item.title)
                .textStyle(.buttonNavBar)
        }
        .accessibilityIdentifier("\(item)TabButton")
        .foregroundStyle(selection == item ? .theme.text.default : .theme.text.navDisabled)
        .padding(.top, .space.medium)
        .frame(maxWidth: .infinity)
        .overlay(alignment: .top) {
            if selection == item {
                Capsule()
                    .fill(.theme.icon.decorative)
                    .frame(height: 8)
                    .offset(y: -4)
                    .clipped()
                    .padding(.horizontal, .space.small)
                    .matchedGeometryEffect(id: "indicator", in: namespace)
            }
        }
        .contentShape(Rectangle())
        .onTapGesture {
            withAnimation(.spring(response: 0.3, dampingFraction: 0.7)) {
                if selection == item {
                    onReselect(item)
                }
                selection = item
            }
        }
    }
}
