//
//  LifetimeStatusScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 12/12/24.
//

import SwiftUI
import CommonUI

struct RewardsLevelType: Sendable {
    var code: String
    var nightsRequired: Int
}

struct LifetimeStatusScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @State var rewardsLevelTypes: [RewardsLevelType]? = nil
    @State var nextTierNightsGoal: Int? = nil
    @State var showShareSheet: Bool = false
    
    var title: String {
        loyaltyEnvironment.hasAchievedLifetimeLevel ? loyaltyEnvironment.eliteLifetimeDescription ?? "" : LocalizedStringResource.Loyalty.lifetimeStatusTitle.toString()
    }
    
    var dateLifetimeThermometerTitle: LocalizedStringResource {
        let rewardAccount = loyaltyEnvironment.guestInformation?.loyaltyInformation.rewards
        if rewardAccount?.isBasicLifeTimeConsumer ?? false || rewardAccount?.isSilverConsumer ?? false {
            return LocalizedStringResource.Loyalty.lifetimeStatusYearsAsSilverOrHigherLabel
        } else if rewardAccount?.isSilverLifeTimeConsumer ?? false || rewardAccount?.isGoldConsumer ?? false {
            return LocalizedStringResource.Loyalty.lifetimeStatusYearsAsGoldenOrHigherLabel
        } else if rewardAccount?.isGoldLifeTimeConsumer ?? false {
            return LocalizedStringResource.Loyalty.lifetimeStatusYearsAsPlatinumOrHigherLabel
            
        } else if rewardAccount?.isPlatinumConsumerOrHigher ?? false {
            return LocalizedStringResource.Loyalty.lifetimeStatusYearsAsPlatinumOrHigherLabel
        }
        
        return LocalizedStringResource(stringLiteral: "")
    }
    
    var body: some View {
        VStack(alignment: .leading, space: .demiXLarge) {
            VStack(alignment: .leading, space: .demiXLarge) {
                if let nextTierLabel = nextTierLabel {
                    Text(LocalizedStringResource.Loyalty.lifetimeStatusNextTierStatus(nextTierLabel.toString()))
                        .textStyle(.bodyMedium)
                        .accessibilityIdentifier("nextTierLabel")
                }
                if let nextTierNightsGoal {
                    LifetimeThermometer(title: LocalizedStringResource.Loyalty.lifetimeStatusNightsStayedLabel,
                                        tier: nextTier.loyaltyTier,
                                        goal: nextTierNightsGoal,
                                        currentValue: lifetimeNights ?? 0)
                }
                LifetimeThermometer(title: dateLifetimeThermometerTitle,
                                    tier: nextTier.loyaltyTier,
                                    goal: nextTierYearsGoal,
                                    currentValue: currentLifeTimeYears)
            }
            .padding(.bottom)
            .background { colorTheme.backgroundColor.contentBackground.colorValue.ignoresSafeArea(.all) }
            
            VStack(space: .demiXLarge) {
                AboutLifetimeAwards()
            
                YourLifetimeStatistics(
                    yearsSilverGoldPlatinum: eliteTenureYears(tier: .SILVER_LIFETIME_MEMBER),
                    yearsGoldPlatinum: eliteTenureYears(tier: .GOLD_LIFETIME_MEMBER),
                    yearsPlatinum: eliteTenureYears(tier: .PLATINUM_LIFETIME_MEMBER)
                )
            }
            .padding(.vertical, SpaceToken.demiXLarge.size)
        }
        .appMargin()
        .background (.theme.background.base )
        .scaffold(largeTitle: title,
                  actions: [
                    .icon(.system(type: .share_ios), action: {
                        showShareSheet = true
                    })
                  ])
        .sheet(isPresented: $showShareSheet) {
            ShareSheetView()
        }
        .safeAreaInset(edge: .bottom, content: {
            VStack {
                HorizontalDivider()
                PrimaryButton(LocalizedStringResource.Loyalty.lifetimeGotItTitle) {
                    loyaltyEnvironment.navigationControl.pop()
                }
                .appMargin()
                .padding(.vertical, .space.large)
                .accessibilityIdentifier("lifetimeGotItTitle")
            }
            .background(.theme.background.content)
            
        })
        .hideBonvoyTabBar()
        .task {
            await loadRewardsLevelType()
        }
    }
    
    var lifetimeNights: Int? {
        loyaltyEnvironment.guestInformation?.loyaltyInformation.rewards.eliteLifetimeNights
    }
    
    var nextTier: LoyaltyTierLevelType {
        let currentLifetimeTier = loyaltyEnvironment.guestInformation?.loyaltyInformation.rewards.eliteLifetimeCode
        var nextLifetimeTier: LoyaltyTierLevelType = LoyaltyTierLevelType.SILVER_LIFETIME_MEMBER

        if currentLifetimeTier == LoyaltyTierLevelType.SILVER_LIFETIME_MEMBER.rawValue {
            nextLifetimeTier = LoyaltyTierLevelType.GOLD_LIFETIME_MEMBER
        } else if currentLifetimeTier == LoyaltyTierLevelType.GOLD_LIFETIME_MEMBER.rawValue {
            nextLifetimeTier = LoyaltyTierLevelType.PLATINUM_LIFETIME_MEMBER
        } else if currentLifetimeTier == LoyaltyTierLevelType.PLATINUM_LIFETIME_MEMBER.rawValue || currentLifetimeTier == LoyaltyTierLevelType.TITANIUM_LIFETIME_ELITE_MEMBER.rawValue {
            nextLifetimeTier = LoyaltyTierLevelType.TITANIUM_LIFETIME_ELITE_MEMBER
        }
        
        return nextLifetimeTier
    }
    
    var nextTierLabel: LocalizedStringResource? {
        nextTier == .TITANIUM_LIFETIME_ELITE_MEMBER ? nil : nextTier.localizedLifetimeName
    }
    
    var nextTierYearsGoal: Int {
        switch nextTier {
        case .GOLD_LIFETIME_MEMBER:
            return 7
        case .PLATINUM_LIFETIME_MEMBER, .TITANIUM_LIFETIME_ELITE_MEMBER:
            return 0
        default:
            return 5
        }
    }
    
    var currentLifeTimeYears: Int {
        eliteTenureYears(tier: nextTier)
    }
    
    func loadRewardsLevelType() async {
        guard rewardsLevelTypes == nil else { return }
        do {
            if let results = try? loyaltyEnvironment.loadRewardsLevelType() {
                for try await result in results {
                    let nextTier = nextTier
                    nextTierNightsGoal = result.first(where: { $0.code == nextTier.rawValue})?.nightsRequired
                    rewardsLevelTypes = result
                }
            }
        } catch {
            print("Error loading RewardsLevelTypes: \(error)")
        }
    }
    
    func eliteTenureYears(tier: LoyaltyTierLevelType) -> Int {
        var eliteTenure: String? = nil
        if tier == .SILVER_LIFETIME_MEMBER {
            eliteTenure = "elite-silver-tenure"
        } else if tier == .GOLD_LIFETIME_MEMBER {
            eliteTenure = "elite-gold-tenure"
        } else if tier == .PLATINUM_LIFETIME_MEMBER || tier == .TITANIUM_LIFETIME_ELITE_MEMBER {
            eliteTenure = "elite-platinum-tenure"
        } else {
            return 0
        }
        
        return loyaltyEnvironment.guestInformation?.loyaltyInformation.rewards.eliteTenure.first(where: {
            $0.code.lowercased() == eliteTenure
        })?.years ?? 0
    }
    
    
}


/// The following designs do not use Spacing Tokens so they're hard coded values.
///  So we're going to match the sizes with the SpaceToken sizes
struct AboutLifetimeAwards: View {
    var body: some View {
        VStack(alignment: .leading, space: .demiXLarge) {
            
            VStack(alignment: .leading, space: .spaceDemiLarge) {
                Text(LocalizedStringResource.Loyalty.lifetimeAwardsAboutSubtitle)
                    .textStyle(.subtitleLarge)
                    .accessibilityIdentifier("aboutLifetimeAwards")
                Text(LocalizedStringResource.Loyalty.lifetimeStatusText)
                    .textStyle(.bodySmall)
                    .accessibilityIdentifier("lifetimeStatusText")
                
            }
            
            Text(LocalizedStringResource.Loyalty.lifetimeAchievingLifetimeStatus)
                .textStyle(.subtitleMedium)
                .accessibilityIdentifier("achievingLifetimeStatus")
            
            VStack(space: .spaceLarge) {
                LifetimeStatusLevelDescription(tier: .silver)
                LifetimeStatusLevelDescription(tier: .gold)
                LifetimeStatusLevelDescription(tier: .platinum)
            }
        }
    }
}

struct LifetimeThermometer: View {
    @Environment(\.colorTheme) var colorTheme
    
    var title: LocalizedStringResource

    var tier: LoyaltyTier = .member
    
    var goal: Int
    var currentValue: Int
    
    func currentPercentageWidth(width: CGFloat) -> CGFloat {
        let currentPercentage: Double = goal > 0
            ? min(Double(currentValue) / Double(goal), 1.0)
            : (currentValue > 0 ? 1.0 : 0.0)
        return width * currentPercentage
    }
    
    var goalText: String {
        goal > 0 ? String(goal) : ""
    }
    
    var body: some View {
        VStack(alignment: .leading, space: .spaceMedium) {
            Text(title)
                .textCase(.uppercase)
                .textStyle(.overline)
                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                .accessibilityIdentifier("thermometerTitle")
                
            
            thermometer
                .accessibilityIdentifier("thermometer")
            
            HStack(alignment: .top) {
                Text("\(currentValue)")
                    .textStyle(.bodyLarge)
                    .accessibilityIdentifier("thermometerCurrentValue")
                Spacer()
                Text(goalText)
                    .textStyle(.bodySmall)
                    .accessibilityIdentifier("thermometerGoal")
            }
        }
    }
    
    var thermometer: some View {
        backgroundElement
            .overlay {
                GeometryReader { proxy in
                    foregroundElement(width: proxy.size.width)
                }
            }
    }
    
    
    func foregroundElement(width: CGFloat) -> some View {
        Rectangle()
            .foregroundColor(.clear)
            .frame(width: currentPercentageWidth(width: width), height: 8)
            .background(
                tier.bannerGradient()
            )
            .cornerRadius(.borderRadius.medium)
        
    }
    
    var backgroundElement: some View {
        Rectangle()
            .foregroundColor(.clear)
            .frame(height: 8)
            .background(colorTheme.uiElementsColor.divider.colorValue)
            .cornerRadius(.borderRadius.medium)
    }
}



struct LifetimeStatusLevelDescription: View {
    var tier: LoyaltyTier
    
    var title: LocalizedStringResource {
        switch tier {
            case .silver: return LocalizedStringResource.Loyalty.lifetimeSilverEliteTitle
        case .gold: return LocalizedStringResource.Loyalty.lifetimeGoldEliteTitle
        case .platinum: return LocalizedStringResource.Loyalty.lifetimePlatinumEliteTitle
        default:
            assertionFailure("Should never happen")
            return ""
        }
    }
    
    var criteria: LocalizedStringResource {
        switch tier {
        case .silver: return LocalizedStringResource.Loyalty.lifetimeSilverEliteCriteria
        case .gold: return LocalizedStringResource.Loyalty.lifetimeGoldEliteCriteria
        case .platinum: return LocalizedStringResource.Loyalty.lifetimePlatinumEliteCriteria
        default:
            assertionFailure("Should never happen")
            return ""
        }
    }
    
    var body: some View {
        Group {
            HStack(alignment: .top, space: .spaceDemiLarge) {
                Image(icon: .loyalty(type: .lifetime))
                    .renderingMode(.template)
                    .foregroundStyle(tier.bannerGradient())
                    .accessibilityIdentifier("\(tier)LifetimeImage")
                VStack(alignment: .leading, space: .spaceSmall) {
                    Text(title)
                        .textStyle(.subtitleMedium)
                        .accessibilityIdentifier("\(tier)LifetimeTitle")
                    Text(criteria)
                        .textStyle(.bodySmall)
                        .fixedSize(horizontal: false, vertical: true)
                        .accessibilityIdentifier("\(tier)LifetimeCriteria")
                        
                }
                Spacer()
            }
            HorizontalDivider()
        }
    }
    
}

struct YourLifetimeStatistics: View {
    @Environment(\.colorTheme) var colorTheme
    
    var yearsSilverGoldPlatinum: Int = 0
    var yearsGoldPlatinum: Int = 0
    var yearsPlatinum: Int = 0
    
    var body: some View {
        VStack(alignment: .leading, space: .demiXLarge) {
            Text(LocalizedStringResource.Loyalty.yourLifetimeStats)
                .textStyle(.subtitleLarge)
                .accessibilityIdentifier("yourLifetimeStatistics")
            
            VStack(space: .spaceDemiLarge) {
                lineItem(LocalizedStringResource.Loyalty.yourLifetimeStatSGP, value: yearsSilverGoldPlatinum)
                    .accessibilityElement(children: .combine)
                    .accessibilityIdentifier("yearsSilverGoldPlatinum")
                lineItem(LocalizedStringResource.Loyalty.yourLifetimeStatGP, value: yearsGoldPlatinum)
                    .accessibilityElement(children: .combine)
                    .accessibilityIdentifier("yearsGoldPlatinum")
                lineItem(LocalizedStringResource.Loyalty.yourLifetimeStatP, value: yearsPlatinum)
                    .accessibilityElement(children: .combine)
                    .accessibilityIdentifier("yearsPlatinum")
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
        
    func lineItem(_ name: LocalizedStringResource, value: Int) -> some View {
        HStack {
            Text(name)
            Spacer()
            Text("\(value)")
        }
        .textStyle(.bodySmall)
        .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
    }
    
}




#Preview("Lifetime Status Screen", traits: .loyalty, .english) {
    NavigationStack {
        LifetimeStatusScreen(rewardsLevelTypes: [])
    }
}
