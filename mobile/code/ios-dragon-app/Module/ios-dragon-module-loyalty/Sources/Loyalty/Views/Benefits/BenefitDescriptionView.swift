//
//  BenefitDescriptionView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 10/9/24.
//

import SwiftUI
import Common
import CommonUI


struct BenefitDescriptionView: View {
    @Environment(LoyaltyEnvironment.self) var environment
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    
    var benefit: Benefit
    var currentTier: LoyaltyTier?
    var ctaAction: ((String) -> Void)?
    var active: Bool {
        (currentTier ?? environment.currentTier ?? .member) >= benefit.requiredTier
    }
    
    var cardTintColor: Color {
        active ?
        currentTier?.highlightColor() ?? colorTheme.iconColor.iconDisabled.colorValue
        : colorTheme.iconColor.iconDisabled.colorValue
    }
    
    var body: some View {
        VStack(alignment: .center, spacing: .space.large) {
            HStack(spacing: 0) {
                Spacer()
                Button(action: {
                    dismiss()
                }, label: {
                    Image.icon(.system(type: .clear))
                        .resizable()
                        .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                        .foregroundStyle(.theme.icon.default)
                })
            }
            .padding(.top)
            
            benefit.icon.image
                .resizable()
                .frame(width: .spaceRole.iconXLarge, height: .spaceRole.iconXLarge)
                .foregroundStyle(cardTintColor)
                .accessibilityIdentifier("benefitImage")
            
            Text(benefit.name)
                .textStyle(.titleSmall)
                .foregroundStyle(.theme.text.default)
                .padding(.top, .space.medium)
                .accessibilityIdentifier("benefitName")
            
            if (benefit.isPartnerBenefit) {
                Text(.Benefits.benefitPartnerPlusTitle)
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.default)
                    .padding(.horizontal, .space.xLarge)
                    .accessibilityIdentifier("benefitPartnerBenefit")
            }
                        
            Text(benefit.description)
                .textStyle(.bodyMedium)
                .foregroundStyle(.theme.text.default)
                .padding(.horizontal, .space.medium)
                .padding(.top, .space.medium)
                .accessibilityIdentifier("benefitDescription")
            
            if !benefit.chartItems.isEmpty {
                HorizontalDivider()
                    .padding(.top, .space.demiLarge)
                VStack(spacing: .space.large) {
                    ForEach(benefit.chartItems, id: \.tier.hashValue) { chartItem in
                        HStack(alignment: VerticalAlignment.center) {
                            let achieved = environment.currentTier ?? LoyaltyTier.member >= chartItem.tier
                            
                            if achieved {
                                Image.icon(.system(type: .check), size: .small, color: .default)
                                    .accessibilityIdentifier("unlockedImage")
                            }
                            else {
                                Image.icon(.system(type: .lock), size: .small, color: .alternate)
                                    .accessibilityIdentifier("lockedImage")
                            }
                            Text(chartItem.tierLabel?.localizedStringResource ?? chartItem.tier.localizedName)
                                .textStyle(.bodySmall)
                                .foregroundStyle(achieved ? .theme.text.default : .theme.text.alternate)
                                .accessibilityIdentifier("chartTier")
                            Spacer()
                            Text(chartItem.description)
                                .textStyle(.bodySmall)
                                .foregroundStyle(achieved ? .theme.text.default : .theme.text.alternate)
                                .accessibilityIdentifier("chartDescription")
                        }
                        .accessibilityElement(children: .contain)
                        .accessibilityIdentifier("achievementStatus")
                    }
                }
                .accessibilityElement(children: .contain)
                .accessibilityIdentifier("benefitChart")
                .padding(.top, .space.large)
            }
            
            if let toolTip = benefit.toolTip {
                if (!active) {
                    StandardView(type: .type3) {
                        HStack {
                            Image(icon: .system(type: .lock))
                                .resizable()
                                .frame(width: SpaceToken.spaceLarge.size, height: SpaceToken.spaceLarge.size)
                                .foregroundStyle(.theme.icon.alternate)
                                .accessibilityIdentifier("tooltipLockImage")
                            Text(toolTip)
                                .textStyle(.bodySmall)
                                .foregroundStyle(.theme.text.default)
                                .accessibilityIdentifier("tooltip")
                        }
                        .padding(.space.large)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    }
                    .padding(.top, .space.medium)
                }
            }
            
            if let disclaimer = benefit.disclaimer {
                HorizontalDivider()
                    .padding(.top, .space.large)
                HStack {
                    Text(disclaimer)
                        .textStyle(.bodyExtraSmall)
                        .multilineTextAlignment(.leading)
                        .foregroundStyle(.theme.text.alternate)
                        .accessibilityIdentifier("benefitDisclaimer")
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.top, .space.large)
            }
            
            if let ctaLabel = benefit.ctaLabel {
                if let ctaLink = benefit.ctaLink {
                    PrimaryButton(ctaLabel.localized)
                    {
                        ctaAction?(ctaLink)
                    }
                    .padding(.top, .space.large)
                    .accessibilityIdentifier("benefitDescriptionCTA")
                }
            }
        }
        .fixedSize(horizontal: false, vertical: true)
        .multilineTextAlignment(.center)
        .padding([.horizontal, .bottom], with: .spaceXLarge)
        .background(.theme.background.content)
    }
    
    @ViewBuilder
    func availability(forTier tier: LoyaltyTier?) -> some View {
        if let currentTier, let tier {
            if currentTier < tier {
                Text("Not Available")
            }
        }
    }
}


#Preview("Just View", traits: .loyalty, .english, .fixedLayout(width: 400, height: 400)) {
    BenefitDescriptionView(benefit: benefitUnitedMileagePlus)
        .previewLocale()
}

#Preview("With Sheet", traits: .loyalty, .english) {
    @Previewable @State var showBenefit: Benefit? = benefitBonusPointsSilver
    
    let benefitItems = [
        benefitUnitedMileagePlus, benefitWiFi, benefitMobileKey, benefitBonusPointsSilver
    ]
    
    NavigationStack {
        ZStack {
            List {
                ForEach(benefitItems, id: \.self.id) { benefit in
                    Button(action: { showBenefit = benefit }) {
                        Text(benefit.name)
                    }
                }
            }
        }
        .sheetAdaptable(item: $showBenefit) { benefit in
            NavigationStack {
                BenefitDescriptionView(benefit: benefit) { ctaLink in
                    print(ctaLink)
                }
                    .presentationDragIndicator(.visible)
                    .presentationCornerRadius(36.0)
            }
        }
    }
    
}

