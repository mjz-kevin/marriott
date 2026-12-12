//
//  VerticalDivider.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/6/30.
//

import SwiftUI
import CommonUI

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
    VerticalDivider()
}
