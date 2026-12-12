//
//  QuickActionCardButton.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/7/8.
//

import SwiftUI
import CommonUI

struct QuickActionCardButton: View {
    var title: String
    var icon: Icon
    var action: () -> Void
    
    var body: some View {
        Button(action: action) {
            
            VStack(spacing: 2) {
                Image(icon: icon)
                    .foregroundStyle(.brand.icon)
                ZStack {
                    /// Trick: Vertical center align the reserved space label
                    /// Empty 2 lines at back
                    /// Dynamic 1 or 2 lines at front
                    /// Makes front label position center vertically
                    Text(verbatim: " ")
                        .lineLimit(2, reservesSpace: true)
                    Text(title)
                        .textStyle(.buttonSmall)
                        .foregroundStyle(.theme.text.default)
                        .multilineTextAlignment(.center)
                        .lineLimit(2)
                        .frame(maxWidth: .infinity)
                }
            }
            .padding(.top, 20)
            .padding(.bottom, 6)
            .padding(.horizontal, .space.medium)
            .background {
                RoundedRectangle(cornerRadius: .borderRadius.medium)
                    .fill(.theme.background.card)
                    .stroke(.theme.border.card, lineWidth: 1)
                    .shadow(type: .shadow02)
            }
        }
        .buttonStyle(.plain)
    }
}

#Preview {
    QuickActionCardButton(title: "Button", icon: .system(type: .add)) {
        
    }
}
