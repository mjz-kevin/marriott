//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/7/25.
//

import SwiftUI

public struct PinUnavailable: View {
    @Environment(\.colorTheme) var colorTheme
    
    var size: CGFloat = 12
    
    public init(size: CGFloat = 12) {
        self.size = size
    }
    
    public var body: some View {
        Circle()
            .stroke(colorTheme.borderColor.cardBorderDefault.colorValue, lineWidth: 1)
            .background(Circle().fill(colorTheme.iconColor.iconDefault.colorValue))
            .frame(width: size, height: size)
    }
}

#Preview {
    PinUnavailable()
}
