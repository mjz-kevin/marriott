//
//  LoyaltyTierBannerView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 10/9/24.
//
import SwiftUI
import CommonUI

struct Constants {
    static let spaceLarge: CGFloat = 16
    static let fullWidth: CGFloat = 311
    static let spaceDemiXLarge: CGFloat = 24
}



struct LoyaltyTierBannerView: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    
    var tier: LoyaltyTier = .member
    
    var currentTier: LoyaltyTier?
    var enrollmentDate: Date?
    
    private var achievedIcon: Icon {
        if let currentTier, tier <= currentTier {
            return .loyalty(type: .elite_status)
        } else {
            return .system(type: .lock)
        }
    }
    
    var body: some View {
        HStack(alignment: .center, spacing: Constants.spaceLarge) {
            VStack(alignment: .leading) {
                Text(tier.localizedName)
                    .textStyle(.subtitleSmall)
                    .accessibilityIdentifier("tierName")
                Text(message)
                    .textStyle(.bodyExtraSmall)
                    .accessibilityIdentifier("tierMessage")
            }
            Spacer()
            Image(icon: achievedIcon)
                .accessibilityIdentifier("achievedIcon")
        }
        .foregroundStyle(.white)
        .padding([.horizontal, .bottom], Constants.spaceDemiXLarge)
        .padding(.top, 20)
        .background(tier.bannerGradient())
        .cornerRadius(14)
    }
    
    var message: LocalizedStringResource {
        if tier == .member {
            guard loyaltyEnvironment.altCustomerId?.nilIfBlank() != nil else { return .LoggedOut.loggedoutBenefitMemeberSubtitleMessage }
            guard let enrollmentDate = enrollmentDate else { return tier.unlockRequirement }
            
            let year: Int = Calendar.current.component(.year, from: enrollmentDate)
            let month: Int = Calendar.current.component(.month, from: enrollmentDate)
            
            return .Benefits.tierBannerMessageEnrolledSince(String(year), month)
        } else if let currentTier, tier < currentTier {
            return .Benefits.tierBannerMessageAchieved
        } else if tier == currentTier {
            return .Benefits.tierBannerMessageCurrentLevel
        } else {
            return tier.unlockRequirement
        }
    }
}

#Preview {
    @Previewable @State var currentTier: LoyaltyTier = .member
    let tiers: [LoyaltyTier]  = [.member, .silver, .gold, .platinum, .titanium, .ambassador]
    
    VStack {
        Picker("Tier", selection: $currentTier.animation()) {
            ForEach(tiers, id: \.rawValue) { tier in
                Text(String(tier.name.first!.uppercased()))
                    .tag(tier)
            }
        }
        .pickerStyle(.segmented)
        
        ForEach(LoyaltyTier.allCases, id: \.rawValue) { tier in
            LoyaltyTierBannerView(tier: tier, currentTier: currentTier, enrollmentDate: Date())
                .appMargin()
        }
    }
}
