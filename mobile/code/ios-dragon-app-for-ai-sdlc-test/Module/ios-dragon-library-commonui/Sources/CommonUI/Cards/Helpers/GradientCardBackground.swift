//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 3/21/25.
//

import SwiftUI

public struct GradientCardBackground: View {
    @Environment(\.colorTheme) var colorTheme
    
    var colors: (Color, Color, Color)
    var stops: [Gradient.Stop] {
        return [
            .init(color: colors.0, location: 0.00),
            .init(color: colors.1, location: 0.52),
            .init(color: colors.2, location: 1.00),
        ]
    }
    
    public init(colors: (Color, Color, Color)) {
        self.colors = colors
    }
    
    public var body: some View {
        GeometryReader { geo in
            Rectangle()
                .foregroundColor(.clear)
                .background(
                    LinearGradient(
                        stops: stops,
                        startPoint: .bottomLeading,
                        endPoint: .topTrailing
                    )
                    
                )
                .overlay {
                    Path { path in
                        path.move(to: CGPoint(x: 0.2217 * geo.size.width, y: 0))
                        path.addLine(to: CGPoint(x: 0.6238 * geo.size.width, y: geo.size.height))
                        path.addLine(to: CGPoint(x: geo.size.width, y: geo.size.height))
                        path.addLine(to: CGPoint(x: geo.size.width, y: 0.2963 * geo.size.height))
                        path.addLine(to: CGPoint(x: 0.762 * geo.size.width, y: 0))
                    }
                    .fill(colorTheme.backgroundColor.baseBackground.colorValue.opacity(0.05))
                }
                .clipShape(RoundedRectangle(cornerRadius: 10))
        }
    }
}

#Preview {
    @Previewable @Environment(\.colorTheme) var colorTheme
    VStack {
        GradientCardBackground(colors: (Color.loyaltyGradient.memberLight,
                                        Color.loyaltyGradient.memberMiddle,
                                        Color.loyaltyGradient.memberDark))
        .frame(width: 400, height: 200)
        
        GradientCardBackground(colors: (Color.loyaltyGradient.memberLight,
                                        Color.loyaltyGradient.memberMiddle,
                                        Color.loyaltyGradient.memberDark))
        .frame(width: 300, height: 200)
        
        GradientCardBackground(colors: (Color.loyaltyGradient.memberLight,
                                        Color.loyaltyGradient.memberMiddle,
                                        Color.loyaltyGradient.memberDark))
        .frame(width: 200, height: 100)
    }
}
