//
//  ScaleButtonStyle.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/24/25.
//

import SwiftUI

struct ScaleButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .contentShape(Rectangle())
            .scaleEffect(configuration.isPressed ? 0.98 : 1.0)
            .opacity(configuration.isPressed ? 0.8 : 1.0)
            .animation(.easeInOut(duration: 0.1), value: configuration.isPressed)
    }
    
}

extension ButtonStyle where Self == ScaleButtonStyle {
    static var scale: Self { .init() }
}
