//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/7/25.
//

import SwiftUI

public struct HSeparator: View {
    @Environment(\.colorTheme) var colorTheme
    
    var color: Color? = nil
    
    public init(color: Color? = nil) {
        self.color = color
    }
    
    public var body: some View {
        HLine()
            .stroke(style: StrokeStyle(lineWidth: 1, dash: [1, 5]))
            .frame(height: 1)
            .foregroundColor(color ?? colorTheme.uiElementsColor.separator.colorValue)
    }
}

private struct HLine: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()
        path.move(to: CGPoint(x: 0, y: 0))
        path.addLine(to: CGPoint(x: rect.width, y: 0))
        return path
    }
}

#Preview {
    VStack {
        HSeparator()
        HSeparator(color: .red)
    }
    .frame(width: 200, height: 5)
}
