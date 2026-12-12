//
//  ProfileAchievementsView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/20/24.
//
import SwiftUI
import CommonUI
import Common
import CommonData

struct ProfileAchievementsView: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.featureFlags) var featureFlags

    var tier: LoyaltyTier
    var nights: Int
    var programPartners: ProgramPartnerInformation?

    @State private var isDesignationsExpanded: Bool = false
    private static let numCollapsedDesignations: Int = 2
    private var isQrvFeatureEnabled: Bool {
        featureFlags.mRTLoyaltyQualifiedRateValidation
    }

    private var totalDesignations: [HeaderDesignations] {
        HeaderDesignationResolver(
            userRelationshipInfo: loyaltyEnvironment.userRelationshipInfo,
            canShowLifetimeMember:  false,
            isCardMember: cardMember,
            programAssociations: programPartners?.associations ?? [],
            isQrvFeatureEnabled: isQrvFeatureEnabled
        ).totalDesignations
    }

    private var displayedDesignations: [HeaderDesignations] {
        if isQrvFeatureEnabled && isDesignationsExpanded {
            return totalDesignations
        }
        return Array(totalDesignations.prefix(Self.numCollapsedDesignations))
    }

    private var shouldShowViewAllOrLessBtn: Bool {
        isQrvFeatureEnabled && totalDesignations.count > Self.numCollapsedDesignations
    }

    private var lifetimeTitle: String {
        loyaltyEnvironment.hasAchievedLifetimeLevel
            ? (loyaltyEnvironment.eliteLifetimeDescription ?? LocalizedStringResource.Loyalty.loyaltyLifetimeProgress.toString())
            : LocalizedStringResource.Loyalty.loyaltyLifetimeProgress.toString()
    }

    var body: some View {
        VStack(spacing: 0) {
            NavigationLink(value: ProfileNavigation.lifetimeStatus) {
                AchievementItem(
                    icon: .loyalty(type: .lifetime),
                    title: Text(lifetimeTitle),
                    subtitleText: Text(LocalizedStringResource("\(nights) Nights", bundle: .atURL(Bundle.module.bundleURL))),
                    showNavIcon: true
                )
            }
            .buttonStyle(.plain)
            if isQrvFeatureEnabled {
                qrvDesignationsContent
            } else {
                legacyDesignationsContent
            }
        }
        .scrollContentBackground(.hidden)
        .clipShape(RoundedRectangle(cornerSize: CGSize(width: 14, height: 14)))
        .textStyle(.buttonSmall)
    }

    private var legacyDesignationsContent: some View {
        Group {
            if cardMember {
                Color.clear
                    .frame(height: 1)
                AchievementItem(
                    icon: .system(type: .key_station),
                    title: Text(LocalizedStringResource.Loyalty.loyaltyRewardsCardmemberTitle))
            }
            if hotelOwner {
                Color.clear
                    .frame(height: 1)
                AchievementItem(
                    icon: .system(type: .city),
                    title: Text(LocalizedStringResource.Loyalty.loyaltyHotelOwnerTitle))
            }
            if residenceOwner {
                Color.clear
                    .frame(height: 1)
                AchievementItem(
                    icon: .system(type: .nav___home),
                    title: Text(LocalizedStringResource.Loyalty.loyaltyResidenceOwnerTitle))
            }
            if residencesClubMember {
                Color.clear
                    .frame(height: 1)
                AchievementItem(
                    icon: .loyalty(type: .residence_club_member),
                    title: Text(LocalizedStringResource.Loyalty.loyaltyResidenceClubMemberTitle))
            }
        }
    }

    private var qrvDesignationsContent: some View {
        Group {
            if displayedDesignations.count > 0 {
                Color.clear
                    .frame(height: 1)
            }
            ForEach(Array(displayedDesignations.enumerated()), id: \.offset) { index, designation in
                if index > 0 {
                    Color.clear
                        .frame(height: 1)
                }
                AchievementItem(
                    icon: designation.icon,
                    title: Text(designation.label)
                )
            }

            if shouldShowViewAllOrLessBtn {
                Color.clear
                    .frame(height: 1)
                Button {
                    withAnimation {
                        isDesignationsExpanded.toggle()
                    }
                } label: {
                    HStack(spacing: 6) {
                        Spacer()
                        Text(isDesignationsExpanded ? LocalizedStringResource.Loyalty.loyaltyProfileDesignationsViewLess : LocalizedStringResource.Loyalty.loyaltyProfileDesignationsViewAll)
                        Image(systemName: isDesignationsExpanded ? "chevron.up" : "chevron.down")
                            .font(.system(size: 12))
                        Spacer()
                    }
                }
                .accessibilityIdentifier("profileDesignationsExpandToggle")
                .padding(with: .spaceLarge)
                .background {
                    Color.black.opacity(0.2)
                }
            }
        }
    }

    private var cardMember: Bool {
        programPartners?.coBrands.isEmpty == false
    }

    private var hotelOwner: Bool {
        programPartners?.associations.contains(where: { $0 == .franchiseOwner }) ?? false
    }

    private var residenceOwner: Bool {
        programPartners?.associations.contains(where: { $0 == .residenceOwner }) ?? false
    }

    private var residencesClubMember: Bool {
        programPartners?.associations.contains(where: { $0 == .residencesClubMember }) ?? false
    }

}

#Preview(traits: .english, .loyalty) {
    NavigationStack {
        ProfileAchievementsView(
            tier: .silver,
            nights: 24,
            programPartners: ProgramPartnerInformation(
                    coBrands: [CoBrand(code: "12345", description: "Test CoBrand")],
                associations: [
                    ProgramAssociation.franchiseOwner,
                    ProgramAssociation.residenceOwner,
                    ProgramAssociation.residencesClubMember
                ]
            )
        )
        .safeAreaPadding()
    }
    
    
}
