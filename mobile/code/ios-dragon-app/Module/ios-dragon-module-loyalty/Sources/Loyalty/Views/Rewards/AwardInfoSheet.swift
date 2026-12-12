//
//  AwardInfoSheet.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/18/25.
//

import SwiftUI
import CommonUI


struct AwardInfoSheet: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    @Environment(LoyaltyEnvironment.self) var environment
    
    var tier: LoyaltyTier { environment.currentTier ?? .member }
    
    let info: Award
    let ctaAction: () -> Void
    
    let tokenSize: CGFloat = 48.0
    
    var redeemInstructions: LocalizedStringResource {
        info.type == .nightlyUpgrade ? LocalizedStringResource.Rewards.awardInfoRedeemNuaInstructions : LocalizedStringResource.Rewards.awardInfoRedeemFnaInstructions
    }
    
    var additionalTerms: LocalizedStringResource {
        info.type == .nightlyUpgrade ? LocalizedStringResource.Rewards.awardInfoNuaAdditionalTerms : LocalizedStringResource.Rewards.freeNightAwardsTopOffInfoNote
    }
    
    public init(info: Award, action: @escaping () -> Void = {}) {
        self.info = info
        self.ctaAction = action
    }
    
    var body: some View {
        ScrollView {
            VStack(alignment: .center, space: .demiXLarge) {
                dismissButton
                    .padding(.top)
                
                VStack(space: .spaceLarge) {
                    Image(icon: info.icon)
                        .resizable()
                        .frame(width: tokenSize, height: tokenSize)
                        .foregroundStyle(tier.tintColor())
                        .accessibilityIdentifier("awardInfoImage")
                    
                    Text(info.name)
                        .lineLimit(2)
                        .textStyle(.titleSmall)
                        .multilineTextAlignment(.center)
                        .accessibilityIdentifier("awardInfoName")
                    
                    Text(LocalizedStringResource.Rewards.awardInfoExpiresDate(
                        DateFormatter.localizedString(from: info.expires, dateStyle: .short, timeStyle: .none)))
                        .textStyle(.bodyMedium)
                        .multilineTextAlignment(.center)
                        .accessibilityIdentifier("awardInfoExpirationDate")
                }
                
                HorizontalDivider()
                
                // MARK: - How to Redeem
                VStack(alignment: .leading, space: .spaceMedium) {
                    Text(LocalizedStringResource.Rewards.awardInfoHowToRedeemHeader)
                        .textStyle(.subtitleSmall)
                        .accessibilityIdentifier("awardRedeemHeader")
                    Text(redeemInstructions)
                        .textStyle(.bodySmall)
                        .accessibilityIdentifier("awardRedeemInstructions")
                }
                
                HorizontalDivider()
                
                Text(additionalTerms)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("awardAdditionalTerms")
                
            }
        }
        .padding(.horizontal, with: .spaceXLarge)
        .padding(.top, with: .spaceXLarge)
        .safeAreaInset(edge: .bottom) {
            if info.type == .freeNightAward {
                VStack {
                    HorizontalDivider()
                    Button {
                        self.ctaAction()
                        self.dismiss()
                    } label: {
                        Text(LocalizedStringResource.Rewards.awardInfoRedeemNowButtonLabel)
                    }
                    .buttonStyle(.primaryButton)
                    .appMargin()
                    .accessibilityIdentifier("awardInfoCTA")
                }
                .presentationDragIndicator(.visible)
                .presentationCornerRadius(36.0)
            }
        }
    }
    
    // MARK: - Dismiss Button
    var dismissButton: some View {
        HStack {
            Spacer()
            Button {
                dismiss()
            } label: {
                Image(icon: .system(type: .clear))
            }.buttonStyle(.plain)
                .accessibilityIdentifier("awardInfoDismissButton")
        }
        
    }
}

#Preview(traits: .english) {
    NavigationStack {
        AwardInfoSheet(info: .sample)
    }
}
