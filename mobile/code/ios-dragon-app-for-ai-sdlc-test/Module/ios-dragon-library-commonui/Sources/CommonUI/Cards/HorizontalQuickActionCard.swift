//
//  HorizontalQuickActionCard.swift
//  CommonUI
//
//  Created by Paul Kim on 2/27/25.
//

import SwiftUI

public struct HorizontalQuickActionCard: View {
    
    var title: LocalizedStringResource
    
    public init(title: LocalizedStringResource) {
        self.title = title
    }
    
    public var body: some View {
        HStack(space: .spaceDemiLarge) {
            Image(icon: .loyalty(type: .more_points_on_stays))
                .constrain(width: 24, height: 24)
                .foregroundStyle(.theme.icon.silver)
            
            Text(title)
                .textStyle(.labelExtraSmall)
                .foregroundStyle(.theme.text.default)
                .frame(maxWidth: .infinity, alignment: .topLeading)
        }
        .padding(.horizontal, with: .spaceLarge)
        .frame(height: 60) // TODO: design shows this component with fixed height
        .overlay(
            RoundedRectangle(cornerRadius: 14) // TODO: radius/borderRadius-card-default
                .inset(by: 0.5)
                .stroke(.theme.border.card, lineWidth: 1)
        )
    }
}

#Preview {
    HorizontalQuickActionCard(title: "You’re Earning 25% Bonus Points as a Silver Elite Member")
        .previewLocale()
}
