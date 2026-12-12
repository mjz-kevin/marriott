//
//  TileView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 10/8/24.
//

import SwiftUI




struct BenefitTileView: View {
    @Environment(\.colorTheme) var colorTheme
    
    var benefit: Benefit
    var currentTier: LoyaltyTier = .member
    
    var active: Bool {
        currentTier >= benefit.requiredTier
    }
    
    var cardBackgroundColor: Color {
        active ?
        colorTheme.backgroundColor.cardBackground.colorValue :
        colorTheme.backgroundColor.baseBackground.colorValue
    }
    
    var body: some View {
        VStack(spacing: 8) {
            ZStack {
                benefit.icon.image
                    .padding(0)
                    .frame(width: 76, height: 76, alignment: .center)
                    .background(cardBackgroundColor)
                    .cornerRadius(1000)
                    .shadow(type: active ? .shadow02 : .none)
                    .overlay(
                        RoundedRectangle(cornerRadius: 1000)
                            .inset(by: 0.5)
                            .stroke(colorTheme.borderColor.cardBorderDefault.colorValue, lineWidth: 1)
                    )
                    .accessibilityIdentifier("benefitsImage")
                    .accessibilityElement(children: .contain)
                    .accessibilityIdentifier("tileActive-\(active)")
                
                if benefit.isPartnerBenefit {
                    Image(systemName: "plus")
                        .foregroundStyle(active ? currentTier.highlightColor() : colorTheme.iconColor.iconDisabled.colorValue)
                        .font(.caption2)
                        .padding(0)
                        .frame(width: 24, height: 24)
                        .background(colorTheme.backgroundColor.baseBackground.colorValue)
                        .cornerRadius(1000)
                        .overlay {
                            RoundedRectangle(cornerRadius: 1000)
                                .inset(by: 0.5)
                                .stroke(colorTheme.borderColor.cardBorderDefault.colorValue, lineWidth: 1)
                        }
                        
                        .offset(x: 28, y: -28)
                        .accessibilityIdentifier("benefitsParterImage")
                }
            }
            .tint(active ? currentTier.highlightColor() : colorTheme.iconColor.iconDisabled.colorValue)
            
            Text(benefit.shortName ?? benefit.name)
                .textStyle(.bodyExtraSmall)
                .lineLimit(2, reservesSpace: true)
                .multilineTextAlignment(.center)
                .foregroundStyle(active ? colorTheme.textColor.defaultText.colorValue : colorTheme.textColor.alternateText.colorValue)
                .accessibilityIdentifier("benefitsShortName")
        }
        
    }
    
    struct Constants {
        static let backgroundCardBackground: Color = .white
        static let borderCardBorderDefault: Color = Color(red: 0.93, green: 0.93, blue: 0.93)
        static let colorNeutralNeutral10: Color = Color(red: 0.97, green: 0.97, blue: 0.97)
        static let textAlternateText: Color = Color(red: 0.44, green: 0.44, blue: 0.44)

        
    }
}

struct ConditionalModifier: ViewModifier {
    var modify: Bool = false
    
    var modContent: ((Content) -> AnyView)
    
    func body(content: Content) -> some View {
        if modify {
            modContent(content)
        } else {
            content
        }
    }
}




extension View {
    @ViewBuilder
    func conditionalShadow(isActive: Bool) -> some View {
        if isActive {
            self.shadow(color: .black.opacity(0.07), radius: 10, x: 0, y: 4)
        } else {
            self
        }
        
    }
}


#Preview("Ambassador Chinese", traits: .fixedLayout(width: 120, height: 160)) {
    VStack {
        BenefitTileView(benefit: Benefit(icon: .loyalty(type: .ambassador),
                                         name: String(localized: "benefit_ambassador_name", bundle: .module),
                                         description: String(localized: "benefit_ambassador_description", bundle: .module),
                                         requiredTier: .ambassador), currentTier: .ambassador)
    }    
}


#Preview("Active", traits: .fixedLayout(width: 120, height: 160)) {
    VStack {
        BenefitTileView(benefit: benefitEmiratesSkywards, currentTier: .ambassador)
    }
    .previewLocale()
}

#Preview("Inactive", traits: .fixedLayout(width: 120, height: 160)) {
    VStack {
        BenefitTileView(benefit: benefitEmiratesSkywards, currentTier: .member)
    }
    .previewLocale()    
}


