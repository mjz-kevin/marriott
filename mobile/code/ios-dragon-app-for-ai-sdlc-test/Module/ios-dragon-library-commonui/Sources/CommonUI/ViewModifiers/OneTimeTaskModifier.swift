//
//  OneTimeTaskModifier.swift
//  CommonUI
//
//  Created by iwang632 on 2025/12/22.
//


import SwiftUI

public struct OneTimeTaskModifier: ViewModifier {
    @State private var activated = false
    let action: () async -> Void

    public func body(content: Content) -> some View {
        content
            .task {
                guard !activated else { return }
                activated = true
                await action()
            }
    }
}

extension View {
    public func oneTimeTask(perform action: @escaping () async -> Void) -> some View {
        modifier(OneTimeTaskModifier(action: action))
    }
}
