//
//  TabBarItem.swift
//  CommonUI
//
//  Created by Bain Kennedy on 8/6/25.
//

import SwiftUI

/// Protocol for tab bar items that can be used with BonvoyTabBar
/// Conforming types should provide icons and localized titles
public protocol TabBarItem: Hashable, Equatable, CaseIterable {
    /// The icon to display when not selected
    var icon: TabBarIcon { get }
    
    /// The icon to display when selected
    var selectedIcon: TabBarIcon { get }
    
    /// Optional icon when alternate state is enabled (e.g. scroll-to-top).
    var alternateIcon: TabBarIcon? { get }
    
    /// The localized title to display under the icon
    var title: LocalizedStringResource { get }
}

public extension TabBarItem {
    var alternateIcon: TabBarIcon? { nil }
}
