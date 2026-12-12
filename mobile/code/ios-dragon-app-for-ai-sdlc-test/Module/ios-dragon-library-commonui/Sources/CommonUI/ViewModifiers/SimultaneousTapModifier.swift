//
//  SimultaneousTapModifier.swift
//  CommonUI
//
//  Created by Tao on 2026/8/4.
//  

import SwiftUI

public extension View {
    func onSimultaneousTap(
        perform action: @escaping () -> Void
    ) -> some View {
        modifier(SimultaneousTapModifier(action: action))
    }
}

struct SimultaneousTapModifier: ViewModifier {
    let action: () -> Void

    func body(content: Content) -> some View {
        content.simultaneousGesture(
            TapGesture(count: 1)
                .onEnded {
                    action()
                }
        )
    }
}
