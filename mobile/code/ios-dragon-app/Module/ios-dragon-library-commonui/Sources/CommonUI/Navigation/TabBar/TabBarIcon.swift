//
//  TabBarIcon.swift
//  CommonUI
//
//  Created by Bain Kennedy on 8/6/25.
//

import SwiftUI

/// Represents different types of icons that can be used in the tab bar
public enum TabBarIcon {
    /// An image from the asset catalog
    case asset(name: String)
    
    /// An SF Symbol system image
    case systemImage(name: String)
    
    /// A CommonUI Icon type
    case bonvoyIcon(Icon)
    
    /// A custom SwiftUI Image
    case custom(Image)
}

// MARK: - Image Conversion
public extension TabBarIcon {
    /// Converts the TabBarIcon to a SwiftUI View
    @ViewBuilder
    var image: some View {
        switch self {
        case .asset(let name):
            Image(name)
                .resizable()
                .scaledToFit()
            
        case .systemImage(let name):
            Image(systemName: name)
                .resizable()
                .scaledToFit()
            
        case .bonvoyIcon(let icon):
            Image.icon(icon)
                .resizable()
                .scaledToFit()
            
        case .custom(let image):
            image
                .resizable()
                .scaledToFit()
        }
    }
}

// MARK: - TabBar alternate icon
public extension View {
    func bonvoyTabAlternateIcon(enabled: Bool) -> some View {
        preference(key: BonvoyTabAlternateIcon.self, value: enabled)
    }
}

struct BonvoyTabAlternateIcon: PreferenceKey {
    static let defaultValue: Bool = false
    
    static func reduce(value: inout Bool, nextValue: () -> Bool) {
        value = nextValue()
    }
}

extension EnvironmentValues {
    @Entry var tabAlternateIcons: [AnyHashable: Bool] = [:]
}

struct AnimatedTabBarIconTransition: View {
    let primary: TabBarIcon
    let alternate: TabBarIcon
    let showAlternate: Bool
    
    private let moveDistance: CGFloat = 24
    
    var body: some View {
        ZStack {
            primary.image
                .offset(y: showAlternate ? moveDistance : 0)
                .opacity(showAlternate ? 0 : 1)
            
            alternate.image
                .offset(y: showAlternate ? 0 : -moveDistance)
                .opacity(showAlternate ? 1 : 0)
        }
        .clipped()
        .animation(.linear(duration: 0.25), value: showAlternate)
    }
}
