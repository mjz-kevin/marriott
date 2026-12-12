//
//  BonvoyNavigationStack.swift
//  CommonUI
//
//  Created by Bain Kennedy on 8/21/25.
//

import SwiftUI

@Observable
public final class BonvoyNavigationControl {
    
    public typealias NavigationPathTag = AnyHashable
    
    var path: NavigationPath
    var subpaths: [NavigationPathTag: NavigationPath] = [:]
    
    public init(path: NavigationPath = NavigationPath()) {
        self.path = path
    }
    
    public var pathCount: Int {
        path.count
    }
    
    /// Save the state of the current navigation path with a tag.  Can be used to restore the path to this state; used in conjunction with popToSubpath(tag:)
    /// - Parameter tag: Hashable tag to associate with the current path state
    public func startSubpath(tag: NavigationPathTag) {
        subpaths[tag] = path
    }
    
    /// Pushes a destination on to the navigation path
    /// - Parameter destination: Hashble navigation destination
    public func push<Destination: Hashable>(_ destination: Destination) {
        path.append(destination)
    }
    
    /// Pops a destination off the navigation path
    /// - Parameter depth: Amount of destinations to remove from the navigation path.  Defaults to 1 (standard behavior)
    public func pop(depth: Int = 1) {
        guard path.count >= depth else { return }
        path.removeLast(depth)
    }
    
    /// Removes all the destinations from the navigation path, returns to the root view
    public func popToRoot() {
        path = NavigationPath()
    }
    
    /// Restores the navigation path to the state when it was marked.  Useful for removing a subpath flow within the same path; used in conjunction with startSubpath(tag:)
    /// - Parameter tag: Hashable tag that was associated with the start of the subpath
    public func popToSubpath(tag: NavigationPathTag) {
        if let subpath = subpaths[tag] {
            path = subpath
            subpaths.removeValue(forKey: tag)
        }
    }
    
    public var canPop: Bool {
        !path.isEmpty
    }
}

public struct BonvoyNavigationStack<Content: View>: View {
    
    @Binding var navigationControl: BonvoyNavigationControl
    
    var content: () -> Content
    
    public init(
        navigationControl: Binding<BonvoyNavigationControl> = .constant(
            .init()
        ),
        content: @escaping () -> Content
    ) {
        self._navigationControl = navigationControl
        self.content = content
    }
    
    public var body: some View {
        NavigationStack(path: $navigationControl.path) {
            content()
        }
        .environment(\.navControl, navigationControl)
    }
}

public extension EnvironmentValues {
    @Entry var navControl: BonvoyNavigationControl = .init()
}

#Preview("internal navigation control") {
    struct ContentView: View {
        @Environment(\.navControl) var navControl
        
        var body: some View {
            Button("navigate to destination") {
                navControl.push("destination screen")
            }
        }
    }
    
    return BonvoyNavigationStack {
        ContentView()
            .navigationDestination(for: String.self) { destination in
                Text(destination)
            }
    }
}

#Preview("external navigation control") {
    @Previewable @State var navControl: BonvoyNavigationControl = .init()
 
    BonvoyNavigationStack(navigationControl: $navControl) {
        Button("navigate to destination") {
            navControl.push("destination screen")
        }
        .navigationDestination(for: String.self) { destination in
            Text(destination)
        }
    }
}
