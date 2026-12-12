//
//  AccountSummaryView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/13/24.
//
import SwiftUI
import CommonUI

struct AccountSummaryView: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    var tier: LoyaltyTier
    
    @State private var showAnnualQualifiedSpendMessage: Bool = false
    @State private var showMemberTierExpirationMessage: Bool = false
    
    var body: some View {
        StandardCard(cardType: .type3) {
            VStack(space: .spaceLarge) {
                LevelBadge(tier: tier)
                    .padding(.top, with: .demiXLarge)
                    .appMargin()
                Divider()
                    .appMargin()
                MilestoneGauge(
                    loyaltyTier: tier,
                    nightsStayed: nightsThisYear,
                    totalRevenue: rewards?.totalRevenue ?? 0,
                    eliteNightsToRenewCurrent: rewards?.eliteNightsToRenewCurrent ?? 0,
                    eliteNightsToAchieveNext: rewards?.eliteNightsToAchieve ?? 0,
                    memberTierMessageAlreadyDisplayed: Binding(
                        get: {
                            loyaltyEnvironment.memberTierMessageAlreadyDisplayed
                        }, set: {
                            if case .loggedIn = loyaltyEnvironment.loginState {
                                loyaltyEnvironment.memberTierMessageAlreadyDisplayed = $0
                            }
                        })
                )
                .padding(.bottom, with: .spaceMedium)
                
                if showMemberTierExpirationMessage {
                    memberTierExpirationWarning()
                        .appMargin()
                }
                
                if rewards?.totalRevenue ?? 0 > 0 && tier.rawValue > LoyaltyTier.platinum.rawValue {
                    HStack {
                        ToolTipButton(LocalizedStringResource("Annual Qualifying Spend", bundle: .atURL(Bundle.module.bundleURL))) {
                            showAnnualQualifiedSpendMessage.toggle()
                        }
                        .tint(colorTheme.textColor.alternateText.colorValue)
                        .accessibilityIdentifier("annualTooltipButton")
                        .sheet(isPresented: $showAnnualQualifiedSpendMessage, onDismiss: { showAnnualQualifiedSpendMessage = false }) {
                            NavigationStack {
                                AnnualQualifiedSpendMessageView()
                            }
                        }
                        
                        Spacer()
                        Text(formattedTotalRevenue)
                            .textStyle(.subtitleSmall)
                            .accessibilityIdentifier("annualValue")
                    }
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                    .padding(.trailing, .space.large)
                    .background(
                        RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusMedium.radius)
                            .fill(colorTheme.backgroundColor.baseBackground.colorValue)
                            .border(color: colorTheme.backgroundColor.baseBackground.colorValue, borderStyle: .borderStyleSolid, borderWidth: .borderWidthThin, borderRadius: .borderRadiusMedium)
                        
                    )
                    .appMargin()
                    .padding(.bottom, with: .demiXLarge)
                }
                
            }
        }
        .tint(tier.highlightColor())
        .background {
            colorTheme.backgroundColor.contentBackground.colorValue
        }
        .onAppear() {
            if !loyaltyEnvironment.memberTierExpirationMessageAlreadyDisplayed && loyaltyEnvironment.isAccountExpiring(type: .yearEnd) {
                showMemberTierExpirationMessage = true
                loyaltyEnvironment.memberTierExpirationMessageAlreadyDisplayed = true
            }
        }
    }
    
    var rewards: GuestRewards? {
        loyaltyEnvironment.guestInformation?.loyaltyInformation.rewards
    }

    var nightsThisYear: Int {
        loyaltyEnvironment.guestInformation?.totalNightsStayed ?? 0
    }
    
    var formattedTotalRevenue: String {
        let totalRevenue: Int = rewards?.totalRevenue ?? 0
        let locale: Locale = Locale(identifier: "en_US")
        return totalRevenue.formatted(
                .currency(
                    code: locale.currency?.identifier ?? "USD",
                    locale: locale,
                    presentation: CurrencyFormatStyleConfiguration.Presentation.narrow,
                    roundingIncrement: 0
                ))
        .replacingOccurrences(of: ".00", with: " USD")
    }
    
    @ViewBuilder
    func memberTierExpirationWarning() -> some View {
        HStack(alignment: .center, space: .spaceMedium) {
            Text(LocalizedStringResource("You haven't achieved the necessary nights to keep your membership level this year.", bundle: .atURL(Bundle.module.bundleURL)))
                .textStyle(.bodyExtraSmall)
            Spacer()
            Image.icon(.system(type: .clear))
                .frame(width: 14, height: 14)
                .onTapGesture {
                    withAnimation {
                        showMemberTierExpirationMessage.toggle()
                    }
                }
        }
        .foregroundStyle(.theme.text.defaultInverse)
        .padding(.horizontal, with: .spaceLarge)
        .padding(.vertical, with: .spaceDemiLarge)
        .background {
            tier.bannerGradient()
        }
        .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusMedium.radius))
    }
}

private struct AnnualQualifiedSpendMessageView: View {
    @Environment(\.dismiss) var dismiss
    
    var body: some View {
        VStack {
            ScrollView {
                VStack(alignment: .leading, space: .spaceLarge) {
                    HorizontalDivider()
                    Text(Localizable.body(nights: LoyaltyTier.ambassador.nightsRequired, spend: LoyaltyTier.ambassador.requiredRevenue ?? 0))
                        .textStyle(.bodySmall)
                        .accessibilityIdentifier("annualQualifiedBody")
                }
            }
            .appMargin()
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button {
                        dismiss()
                    } label: {
                        Image.systemIcon(type: .clear)
                    }
                    .accessibilityIdentifier("dismissButton")
                }
                
                ToolbarItem(placement: .principal) {
                    Text(Localizable.title)
                        .textStyle(.subtitleSmall)
                        .accessibilityIdentifier("annualQualifiedTitle")
                }
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .presentationDetents([.medium, .large])
        .presentationDragIndicator(.visible)
    }
    
    struct Localizable {
        static var title: LocalizedStringResource {
            .init("account_rewards_arc_view_qualifying_spend_title",
                  defaultValue: "Annual Qualifying Spend",
                  table: "Loyalty",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "Account Summary View - AQS Tooltip Title"
            )
        }
        
        static func body(nights: Int, spend: Int) -> LocalizedStringResource {
            .init("account_rewards_arc_view_qualifying_spend",
                  defaultValue: "Marriott Bonvoy\u{00AE} Ambassador Elite Status is earned when a Member has both \(nights)+ Qualifying Nights annually and at least $\(spend) USD in Annual Qualified Spend.\n\nAnnual Qualifying Spend is based on Qualifying Charges earned in the calendar year on completed Stays at Participating Properties, as well as completed Voyages at The Ritz-Carlton Yacht Collection. Annual Qualifying Spend does not include Qualifying Charges made in advance for Stays in the year(s) following the Qualifying Period such as for pre-paid stays. Please visit the Marriott Bonvoy Program Rules for full details.",
                  table: "Loyalty",
                  bundle: .atURL(Bundle.module.bundleURL),
                  comment: "Account Summary View - AQS Tooltip"
            )
        }
    }
}





#Preview(traits: .english, .loyalty) {
    NavigationStack {
        AccountSummaryView(tier: .member)
    }
}

#Preview("Account Summary View - ZH", traits: .chinese, .loyalty) {
    NavigationStack {
        AccountSummaryView(tier: .platinum)
    }
}

//
///* Annual qualifying spend modal context */
//"ACCOUNT_REWARDS_ARC_VIEW_QUALIFYING_SPEND_FIRST_BODY" = "Marriott Bonvoy® %@ Status is earned when a Member has both %@+ Qualifying Nights annually and at least $%@ USD in Annual Qualified Spend.";
//
///* Annual qualifying spend modal context */
//"ACCOUNT_REWARDS_ARC_VIEW_QUALIFYING_SPEND_SECOND_BODY" = "Annual Qualifying Spend is based on Qualifying Charges earned in the calendar year on completed Stays at Participating Properties, as well as completed Voyages at The Ritz-Carlton Yacht Collection. Annual Qualifying Spend does not include Qualifying Charges made in advance for Stays in the year(s) following the Qualifying Period such as for pre-paid stays. Please visit the Marriott Bonvoy Program Rules for full details.";
//
///* Annual qualifying spend text title */
//"ACCOUNT_REWARDS_ARC_VIEW_QUALIFYING_SPEND_TITLE" = "Annual Qualifying Spend";
