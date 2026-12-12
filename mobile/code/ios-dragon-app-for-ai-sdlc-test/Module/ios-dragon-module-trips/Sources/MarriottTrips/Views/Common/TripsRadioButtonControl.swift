//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Nobel on 2025/4/21.
//

import SwiftUI
import CommonUI

public struct TripsRadioButtonControl: View {
    @Environment(\.isEnabled) var isEnabled
    @Environment(\.colorTheme) var theme: Theme
    
    @Binding var isSelected: Bool
    
    private var lineColor: Color {
        (isEnabled ? theme.backgroundColor.actionBackground : theme.backgroundColor.actionDisabled).colorValue
    }
    
    private var lineWidth: Double {
        isSelected ? 7 : 1
    }
    
    /// Creates a radio button control.
    /// - Parameter isSelected: A binding to a property that determines the selected state.
    public init(isSelected: Binding<Bool>) {
        self._isSelected = isSelected
    }
    
    public var body: some View {
        Circle()
            .strokeBorder(lineColor, lineWidth: lineWidth)
            .frame(width: 20, height: 20)
            .frame(width: 24, height: 24)
    }
}

#Preview(traits: .sizeThatFitsLayout) {
    VStack(spacing: 16) {
        TripsRadioButtonControl(isSelected: .constant(true))
        TripsRadioButtonControl(isSelected: .constant(false))
        Group {
            TripsRadioButtonControl(isSelected: .constant(true))
            TripsRadioButtonControl(isSelected: .constant(false))
        }
        .disabled(true)
    }
    .padding(16)
}
