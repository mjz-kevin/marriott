//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 3/17/25.
//

import SwiftUI

public struct HorizontalDivider: View {
    @Environment(\.colorTheme) var colorTheme: Theme
    
    public init() {}
    
    public var body: some View {
        Rectangle()
            .fill(colorTheme.uiElementsColor.divider.colorValue)
            .frame(height: 1)
            .frame(maxWidth: .infinity)
    }
}

public struct VerticalDivider: View {
    @Environment(\.colorTheme) var colorTheme: Theme
    
    public init() {}
    
    public var body: some View {
        Rectangle()
            .fill(colorTheme.uiElementsColor.divider.colorValue)
            .frame(width: 1)
            .frame(maxHeight: .infinity)
    }
}

#Preview {
    HorizontalDivider()
}
