//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/7/25.
//

import SwiftUI
import Common

public enum LoyaltyBadgeSize {
    case small
    case large
}

public struct LoyaltyBadge: View {
    var status: LoyaltyTier
    var size: LoyaltyBadgeSize
    
    public init(status: LoyaltyTier, size: LoyaltyBadgeSize = .small) {
        self.status = status
        self.size = size
    }
    
    public var body: some View {
        LinearGradient(
            stops: [
                Gradient.Stop(color: colors.0, location: 0.00),
                Gradient.Stop(color: colors.1, location: 0.52),
                Gradient.Stop(color: colors.2, location: 1.00),
            ],
            startPoint: UnitPoint(x: 0.06, y: 0.91),
            endPoint: UnitPoint(x: 0.94, y: 0.08)
        )
        .frame(width: size == .small ? 20 : 48, height: size == .small ? 20 : 48, alignment: .center)
        .cornerRadius(size == .small ? BorderStyleModifier.BorderRadius.borderRadiusSmall.radius : BorderStyleModifier.BorderRadius.borderRadiusLarge.radius)
        .padding(size == .small ? 3 : 8)
        .overlay(
            Image(icon: .loyalty(type: .elite_status))
                .resizable()
                .frame(width: size == .small ? 14 : 32, height: size == .small ? 14 : 32)
                .foregroundStyle(.theme.icon.defaultInverse)
        )
    }
    
    var colors: (Color, Color, Color) {
        switch status {
        case .member:
            (Color.loyaltyGradient.memberDark, Color.loyaltyGradient.memberMiddle, Color.loyaltyGradient.memberLight)
        case .silver:
            (Color.loyaltyGradient.silverDark, Color.loyaltyGradient.silverMiddle, Color.loyaltyGradient.silverLight)
        case .gold:
            (Color.loyaltyGradient.goldDark, Color.loyaltyGradient.goldMiddle, Color.loyaltyGradient.goldLight)
        case .platinum:
            (Color.loyaltyGradient.platinumDark, Color.loyaltyGradient.platinumMiddle, Color.loyaltyGradient.platinumLight)
        case .titanium:
            (Color.loyaltyGradient.titaniumDark, Color.loyaltyGradient.titaniumMiddle, Color.loyaltyGradient.titaniumLight)
        case .ambassador:
            (Color.loyaltyGradient.ambassadorDark, Color.loyaltyGradient.ambassadorMiddle, Color.loyaltyGradient.ambassadorLight)
        }
    }
}

#Preview {
    VStack {
        HStack {
            LoyaltyBadge(status: .member)
            LoyaltyBadge(status: .silver)
            LoyaltyBadge(status: .gold)
            LoyaltyBadge(status: .platinum)
            LoyaltyBadge(status: .titanium)
            LoyaltyBadge(status: .ambassador)
        }
        HStack {
            
            LoyaltyBadge(status: .member, size: .large)
            LoyaltyBadge(status: .silver, size: .large)
            LoyaltyBadge(status: .gold, size: .large)
            LoyaltyBadge(status: .platinum, size: .large)
            LoyaltyBadge(status: .titanium, size: .large)
            LoyaltyBadge(status: .ambassador, size: .large)
        }
    }.previewLocale()
    
    
}
