//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/7/25.
//

import SwiftUI

public struct VSeparator: View {
    @Environment(\.colorTheme) var colorTheme
    
    var color: Color? = nil
   
    public init(color: Color? = nil) {
        self.color = color
    }
    
    public var body: some View {
        VLine()
            .stroke(style: StrokeStyle(lineWidth: 1, dash: [1, 5]))
            .frame(width: 1)
            .foregroundColor(color ?? colorTheme.uiElementsColor.separator.colorValue)
    }
}

private struct VLine: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()
        path.move(to: CGPoint(x: 0, y: 0))
        path.addLine(to: CGPoint(x: 0, y: rect.height))
        return path
    }
}

#Preview {
    HStack {
        VSeparator()
        VSeparator(color: .red)
    }
    .frame(width: 5, height: 200)
}
