//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 3/21/25.
//

import SwiftUI

public struct OwnerDesignation {
    var isHotelOwner: Bool
    var isResidenceOwner: Bool
    var isResidenceClubMember: Bool
}

public struct LoyaltyCardView: View {
    @Environment(\.colorTheme) var colorTheme
    
    var name: String
    var memberRewardsNumber: String
    var tier: String
    var backgroundGradientColors: (Color, Color, Color)
    var ownerDesignation: OwnerDesignation? = nil
    var action: (() -> Void)? = nil
    
    public init(name: String, memberRewardsNumber: String, tier: String, backgroundGradientColors: (Color, Color, Color), ownerDesignation: OwnerDesignation? = nil, action: (() -> Void)? = nil) {
        self.name = name
        self.memberRewardsNumber = memberRewardsNumber
        self.tier = tier
        self.backgroundGradientColors = backgroundGradientColors
        self.ownerDesignation = ownerDesignation
        self.action = action
    }
    
    public var body: some View {
        Button(action: action ?? {}) {
            VStack(spacing: 0) {
                if let ownerDesignation {
                    HStack(alignment: .top, spacing: 0) {
                        VStack(alignment: .leading, space: .spaceMedium) {
                            if ownerDesignation.isHotelOwner {
                                HStack(space: .spaceMedium) {
                                    Image(icon: .system(type: .city))
                                        .resizable()
                                        .frame(width: 16, height: 16)
                                    Text(LocalizedStringResource("hotel_owner", bundle: .atURL(Bundle.module.bundleURL)))
                                        .textStyle(.labelExtraSmall)
                                }
                            }
                            if ownerDesignation.isResidenceOwner {
                                HStack(space: .spaceMedium) {
                                    Image(icon: .system(type: .nav___home))
                                        .resizable()
                                        .frame(width: 16, height: 16)
                                    Text(LocalizedStringResource("residence_owner", bundle: .atURL(Bundle.module.bundleURL)))
                                        .textStyle(.labelExtraSmall)
                                }
                            }
                            if ownerDesignation.isResidenceClubMember {
                                HStack(space: .spaceMedium) {
                                    Image(icon: .loyalty(type: .residence_club_member))
                                        .resizable()
                                        .frame(width: 16, height: 16)
                                    Text(LocalizedStringResource("residence_club_member", bundle: .atURL(Bundle.module.bundleURL)))
                                        .textStyle(.labelExtraSmall)
                                }
                            }
                        }
                        Spacer()
                        Image(icon: .system(type: .information))
                            .resizable()
                            .frame(width: 16, height: 16)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.top, with: .spaceDemiLarge)
                    .padding(.bottom, with: .spaceMedium)
                    .padding([.leading, .trailing], with: .demiXLarge)
                    .background(ColorPaletteToken.Standard.base10.colorValue.opacity(0.3))
                }
                
                VStack(alignment: .trailing, spacing: 2) {
                    Text(name)
                        .textStyle(.subtitleSmall)
                    
                    Text(memberRewardsNumber)
                        .textStyle(.subtitleExtraLarge)
                    
                    Text(tier)
                        .textStyle(.labelSmall)
                }
                .frame(maxWidth: .infinity, alignment: .trailing)
                .padding([.top, .trailing], with: .demiXLarge)
                
                Spacer()
                
                Image("BonvoyLogo", bundle: .module)
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(height: 28)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding([.leading, .bottom], with: .spaceXLarge)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .trailing)
            .foregroundColor(colorTheme.textColor.defaultTextInverse.colorValue)
            .background {
                GradientCardBackground(colors: backgroundGradientColors)
            }
            .clipShape(RoundedRectangle(cornerRadius: 10))
            .shadow(type: .shadow02)
        }
        .disabled(action == nil)
    }
}

#Preview {
    VStack(spacing: 20) {
        LoyaltyCardView(
            name: "Brittany",
            memberRewardsNumber: "1526374859",
            tier: "Member",
            backgroundGradientColors: (
                Color.loyaltyGradient.memberLight,
                Color.loyaltyGradient.memberMiddle,
                Color.loyaltyGradient.memberDark)
        )
        .frame(width: 311, height: 216)
        
        LoyaltyCardView(
            name: "Brittany",
            memberRewardsNumber: "1526374859",
            tier: "Member",
            backgroundGradientColors: (
                Color.loyaltyGradient.memberLight,
                Color.loyaltyGradient.memberMiddle,
                Color.loyaltyGradient.memberDark),
            ownerDesignation: OwnerDesignation(isHotelOwner: true, isResidenceOwner: true, isResidenceClubMember: true),
            action: {}
        )
        .frame(width: 311, height: 216)
    }.previewLocale()
}
