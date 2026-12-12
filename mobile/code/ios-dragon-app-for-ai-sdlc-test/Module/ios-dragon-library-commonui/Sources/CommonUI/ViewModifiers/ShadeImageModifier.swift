//
//  ShadeImageModifier.swift
//  CommonUI
//
//  Created by Bain Kennedy on 11/19/24.
//

import SwiftUI

public struct ShadeImageModifier: ViewModifier {
    public func body(content: Content) -> some View {
        content
            .overlay {
                LinearGradient(
                stops: [
                    Gradient.Stop(color: .black.opacity(0), location: 0.00),
                    Gradient.Stop(color: .black.opacity(0.55), location: 0.49),
                    Gradient.Stop(color: .black.opacity(0.55), location: 1.00),
                ],
                    startPoint: UnitPoint(x: 0.5, y: 0),
                    endPoint: UnitPoint(x: 0.5, y: 1)
                )
            }
    }
}

public extension View {
    func shadeImageOverlay() -> some View {
        self.modifier(ShadeImageModifier())
    }
}

