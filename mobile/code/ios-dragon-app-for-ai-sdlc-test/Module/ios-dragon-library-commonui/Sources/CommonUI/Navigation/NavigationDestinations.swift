//
//  NavigationDestinations.swift
//  Common
//
//  Created by Bain Kennedy on 1/17/25.
//

import SwiftUI

/// Usable for Enumeration to be used with NavigationStack
/// Simplifies the navigationDestination Modifier so that you can define the Views that could be created with that type in the extension.
/// Make sure all types usable are hashable
public protocol NavigationDestination: Hashable, Equatable, Identifiable {
    associatedtype Content: View
    @MainActor @ViewBuilder var view: Self.Content { get }
}

/// Default conformance
public extension NavigationDestination {
    var id: Int {
        self.hashValue
    }
    
    static func == (lhs: Self, rhs: Self) -> Bool {
        lhs.id == rhs.id
    }
    
    @MainActor func callAsFunction() -> some View {
        view
    }
    
    @MainActor func asAnyView() -> AnyView {
        AnyView(view)
    }
}


public extension View {
    /// Replacement for navigationDestination(for:) no closure required as it's handled with the protocol conformance.
    func navigationDestination<D: NavigationDestination>(_ destinations: D.Type) -> some View {
        self.navigationDestination(for: D.self) { destination in
            destination()
        }
    }
}

