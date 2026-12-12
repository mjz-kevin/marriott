//
//  ViewModifiers.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/9/25.
//

import SwiftUI

struct OnFirstTaskModifier: ViewModifier {
    @State private var hasExecuted = false
    let action: () async -> Void

    func body(content: Content) -> some View {
        content
            .onAppear {
                guard !hasExecuted else { return }
                hasExecuted = true

                Task {
                    await action()
                }
            }
    }
}

extension View {
    func onFirstTask(perform action: @escaping () async -> Void) -> some View {
        modifier(OnFirstTaskModifier(action: action))
    }
}
