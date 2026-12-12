//
//  ViewVisibilityModifier.swift
//  CommonUI
//
//  Created by Tao on 2026/8/4.
//  

import SwiftUI


public enum ViewVisibility: Sendable {
    case visible(at: Date)
    case invisible(appearedAt: Date, disappearedAt: Date)
}

public extension View {
    func onViewVisibilityChange(
        threshold: Double = 0.5,
        perform action: @escaping (ViewVisibility) -> Void
    ) -> some View {
        modifier(ViewVisibilityModifier(threshold: threshold, action: action))
    }
}

struct ViewVisibilityModifier: ViewModifier {
    @State private var appearedAt: Date?

    let threshold: Double
    let action: (ViewVisibility) -> Void

    func body(content: Content) -> some View {
        content
            .onScrollVisibilityChange(threshold: threshold) { isVisible in
                if isVisible {
                    recordVisible()
                } else {
                    recordInvisible()
                }
            }
            .onDisappear {
                recordInvisible()
            }
    }

    private func recordVisible() {
        guard appearedAt == nil else { return }

        let timestamp = Date.now
        appearedAt = timestamp
        action(.visible(at: timestamp))
    }

    private func recordInvisible() {
        guard let appearedAt else { return }

        let disappearedAt = Date.now
        self.appearedAt = nil
        action(.invisible(appearedAt: appearedAt, disappearedAt: disappearedAt))
    }
}
