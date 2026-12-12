//
//  TabBarBadge.swift
//  CommonUI
//
//  Created by Tao on 2025/10/14.
//  

import SwiftUI

public extension View {
    @ViewBuilder
    func bonvoyTabBadge(enabled: Bool) -> some View {
        preference(key: BonvoyTabBadge.self, value: enabled)
            .containerValue(\.isBonvoyTabBadgeEnabled, enabled)
    }
}

struct BonvoyTabBadge: PreferenceKey, ContainerValueKey {
    static let defaultValue: Bool = false
    
    static func reduce(value: inout Bool, nextValue: () -> Bool) {
        value = nextValue()
    }
}

extension ContainerValues {
    @Entry var isBonvoyTabBadgeEnabled: Bool? = nil
}

extension EnvironmentValues {
    @Entry var tabItemBadges: [AnyHashable : Bool] = [:]
}
