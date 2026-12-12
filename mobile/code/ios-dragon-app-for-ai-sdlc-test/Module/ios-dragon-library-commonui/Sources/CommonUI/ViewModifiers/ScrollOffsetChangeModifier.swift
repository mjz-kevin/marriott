//
//  ScrollOffsetChangeModifier.swift
//  CommonUI
//
//  Created by Paul Kim on 1/20/25.
//

import SwiftUI

struct ScrollOffsetChangeModifier: ViewModifier {
    
    var action: (CGFloat) -> Void
    
    init(action: @escaping (CGFloat) -> Void) {
        self.action = action
    }
    
    func body(content: Content) -> some View {
        content
            .onScrollGeometryChange(for: CGFloat.self) { geometry in
                geometry.contentOffset.y + geometry.contentInsets.top
            } action: { _, newValue in
                action(newValue)
            }
    }
}

public extension View {

    func onScrollOffsetChange(
        perform action: @escaping (CGFloat) -> Void
    ) -> some View {
        modifier(ScrollOffsetChangeModifier(action: action))
    }
    
}


#Preview {
    
    NavigationStack {
        ScrollView {
            Text("Hello, World!")
        }
        .navigationTitle("Title")
        .onScrollOffsetChange { offset in
            print(offset)
        }
    }
    
}

