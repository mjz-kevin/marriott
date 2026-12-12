//
//  BonvoyTabBarVisibilityPreferenceKey.swift
//  CommonUI
//
//  Created by Bain Kennedy on 8/6/25.
//

import SwiftUI

// MARK: - Bonvoy Tab Bar Visibility Preference Key
public struct BonvoyTabBarVisibilityPreferenceKey: PreferenceKey {
    public static let defaultValue: Bool = true
    
    public static func reduce(value: inout Bool, nextValue: () -> Bool) {
        // Takes the most recent value set by child views
        value = nextValue()
    }
}

// MARK: - Bonvoy Tab Bar Hidden Preference Key
public struct BonvoyTabBarHiddenPreferenceKey: PreferenceKey {
    public static let defaultValue: Bool = false
    
    public static func reduce(value: inout Bool, nextValue: () -> Bool) {
        // If any view in the hierarchy wants to hide the tab bar, hide it
        value = value || nextValue()
    }
}

// MARK: - View Extensions for Bonvoy Tab Bar Visibility
public extension View {
    /// Hides the Bonvoy tab bar when this view is visible
    func hideBonvoyTabBar() -> some View {
        self
            .preference(key: BonvoyTabBarHiddenPreferenceKey.self, value: true)
            .toolbar(.hidden, for: .tabBar)
    }
    
    /// Shows the Bonvoy tab bar when this view is visible
    func showBonvoyTabBar() -> some View {
        preference(key: BonvoyTabBarHiddenPreferenceKey.self, value: false)
    }
    
    /// Sets the Bonvoy tab bar visibility explicitly
    func bonvoyTabBarVisibility(_ isVisible: Bool) -> some View {
        preference(key: BonvoyTabBarVisibilityPreferenceKey.self, value: isVisible)
    }
    
    /// Observes Bonvoy tab bar visibility changes
    func onBonvoyTabBarVisibilityChange(_ action: @escaping (Bool) -> Void) -> some View {
        onPreferenceChange(BonvoyTabBarVisibilityPreferenceKey.self, perform: action)
    }
    
    /// Observes Bonvoy tab bar hidden state changes
    func onBonvoyTabBarHiddenChange(_ action: @escaping (Bool) -> Void) -> some View {
        onPreferenceChange(BonvoyTabBarHiddenPreferenceKey.self, perform: action)
    }
}

// MARK: - Environment Value for Bonvoy Tab Bar Visibility
private struct BonvoyTabBarVisibilityEnvironmentKey: EnvironmentKey {
    static let defaultValue: Bool = true
}

public extension EnvironmentValues {
    var isBonvoyTabBarVisible: Bool {
        get { self[BonvoyTabBarVisibilityEnvironmentKey.self] }
        set { self[BonvoyTabBarVisibilityEnvironmentKey.self] = newValue }
    }
}
