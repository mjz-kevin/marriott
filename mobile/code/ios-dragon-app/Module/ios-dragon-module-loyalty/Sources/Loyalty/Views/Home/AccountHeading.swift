//
//  AccountHeading.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 3/7/25.
//
import SwiftUI
import CommonUI
import CommonData

enum AnimationSources: Hashable {
    case loyaltyCard
}

struct TopAccountHeading: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.analytics) var analytics
    
    var guestInformation: GuestInformation
    var scale: CGFloat = 1
    var name: String {
        return guestInformation.displayName.capitalized
    }
    
    @Binding var showProfile: Bool
    @Binding var showLoyaltyCard: Bool
    
    @Namespace private var namespace
    
    var body: some View {
        HStack {
            Text(name)
                .scaleEffect(scale, anchor: .topLeading)
                .accessibilityIdentifier("accountName")

            Spacer()
            
            HStack(spacing: .space.large) {
                Button {
                    withAnimation { showProfile.toggle() }
                } label: {
                    Image(icon: .system(type: .account))
                        .renderingMode(.template)
                        .resizable()
                        .scaledToFit()
                        .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                        .foregroundStyle(.theme.icon.defaultInverse)
                }
                .buttonStyle(.plain)
                .scaleEffect(scale, anchor: .topTrailing)
                .trackInteractionAnalytics(for: .onTap, {
                    LoyaltyAnalytics.AccountLanding.profileCTA
                })
                .accessibilityIdentifier("profileButton")
                
                Button {
                    showLoyaltyCard = true
                    analytics.track(event: LoyaltyAnalytics.AccountLanding.qrCodeCTA)
                } label: {
                    Image(icon: .system(type: .scan))
                        .frame(width: .spaceRole.iconSmall, height: .spaceRole.iconSmall)
                        .foregroundStyle(.theme.icon.defaultInverse)
                }
                .buttonStyle(.plain)
                .scaleEffect(scale, anchor: .topTrailing)
                .matchedTransitionSource(id: AnimationSources.loyaltyCard, in: namespace)
                .accessibilityIdentifier("loyaltyCardButton")
            }
        }
        .buttonStyle(.navStyle)
        .textStyle(.subtitleLarge)
        .safeAreaPadding(.horizontal, SpaceToken.spaceXLarge.size)
        .foregroundStyle(colorTheme.textColor.defaultTextInverse.colorValue)
        .padding(.bottom, .space.medium)
        .contentShape(Rectangle())
        .onTapGesture {
            withAnimation { showProfile.toggle() }
            analytics.track(event: LoyaltyAnalytics.AccountLanding.profileCTA)
        }
    }
}

struct BottomAccountHeading: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.analytics) var analytics
    @Environment(\.featureFlags) var featureFlags
    
    var loyaltyTier: LoyaltyTierLevelType
    var isCardMember: Bool = false
    var programAssociations: [ProgramAssociation]
    var userRelationshipInfo: UserRelationshipInformation?
    var memberSince: Date? = nil
    
    private static let numCollapsedDesignations = 2
    private var isQrvFeatureEnabled: Bool { featureFlags.mRTLoyaltyQualifiedRateValidation }
    
    var qrvDesignations: [HeaderDesignations] {
        let designations = HeaderDesignationResolver(
            userRelationshipInfo: userRelationshipInfo,
            canShowLifetimeMember: loyaltyEnvironment.hasAchievedLifetimeLevel,
            isCardMember: isCardMember,
            programAssociations: programAssociations,
            isQrvFeatureEnabled: isQrvFeatureEnabled
        ).totalDesignations
        return Array(designations.prefix(Self.numCollapsedDesignations))
    }
    
    var legacyDesignations: [HeaderDesignations] {
        var values: [HeaderDesignations] = []
        if loyaltyEnvironment.hasAchievedLifetimeLevel {
            values.append(.lifetimeMember)
        }
        if isCardMember {
            values.append(.cardMember)
        }
        if programAssociations.contains(.franchiseOwner) {
            values.append(.hotelOwner)
        }
        if programAssociations.contains(.residenceOwner) {
            values.append(.residenceOwner)
        }
        if programAssociations.contains(.residencesClubMember) {
            values.append(.residenceClubMember)
        }
        return Array(values.prefix(2))
    }
    
    var displayedDesignations: [HeaderDesignations] {
        if isQrvFeatureEnabled {
            qrvDesignations
        } else {
            legacyDesignations
        }
    }
    
    var body: some View {
        VStack(alignment: .leading, space: .spaceSmall) {
            if !displayedDesignations.isEmpty {
                HStack(alignment: .center, spacing: 2) {
                    ForEach(Array(displayedDesignations.enumerated()), id: \.offset) { index, item in
                        Image(icon: item.icon)
                            .resizable()
                            .frame(width: 12, height: 12)
                        Text(displayLabel(for: item))
                        if index != displayedDesignations.count - 1 {
                            Rectangle()
                                .frame(width: 1, height: 10)
                                .padding(.horizontal, 6)
                        }
                    }
                    Spacer()
                }
            }

            if let memberSinceDateString {
                HStack {
                    Text(memberSinceDateString)
                        .accessibilityIdentifier("memberSinceDate")
                    Spacer()
                }
            }
        }
        .frame(maxWidth: .infinity)
        .textStyle(.bodyExtraSmall)
        .safeAreaPadding(.horizontal, SpaceToken.spaceXLarge.size)
        .foregroundStyle(colorTheme.textColor.defaultTextInverse.colorValue)
        .contentShape(Rectangle())
        .onTapGesture {
            var transaction = Transaction(animation: .easeInOut(duration: 0.35))
            transaction.disablesAnimations = true
            withTransaction(transaction) {
                loyaltyEnvironment.navigateToProfile()
            }
            analytics.track(event: LoyaltyAnalytics.AccountLanding.profileCTA)
        }
    }
    
    
    // I want to return a Localized String Resource that says Member Since Date
    var memberSinceDateString: LocalizedStringResource? {
        guard let memberSince else { return nil }
        // example "会籍始于2022年1月"
        return LocalizedStringResource.Loyalty.loyaltyMemberSinceDate(
            DateFormatter.stringFromLocalizedTemplate(date: memberSince, format: .custom("yyyyMM"))
        )
    }
    
    private func displayLabel(for designation: HeaderDesignations) -> LocalizedStringResource {
        guard case .lifetimeMember = designation else { return designation.label }
        
        if loyaltyEnvironment.hasAchievedLifetimeLevel {
            return loyaltyEnvironment.eliteLifetimeDescription?.localizedStringResource ?? designation.label
        }
        
        return LocalizedStringResource.Loyalty.loyaltyLifetimeProgress
    }
}
