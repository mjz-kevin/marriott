//
//  LoyaltyInfoView.swift
//  MarriottBooking
//
//  Created by mai092 on 2026/1/14.
//

import SwiftUI
import Common
import CommonUI
import CommonData

struct LoyaltyInfoView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state
    @Environment(\.hotelBrand) private var brandColor
    @Environment(\.navControl) private var navControl
    @State var showFreeNightAwardsModal: Bool = false

    private let searchCriteria: SearchCriteria
    
    init(searchCriteria: SearchCriteria) {
        self.searchCriteria = searchCriteria
    }

    var body: some View {
        VStack(alignment: .center, spacing: .space.demiXLarge) {
            if dataStore.cart == nil {
                skeletonView
            } else {
                switch (hasFNA, hasEnoughPoints, hasEligibleFNA, hasEnoughEligibleFNAs) {
                case (false, true, _, _):
                    FNANotEligiblePointsEnoughView
                case (false, false, _, _):
                    FNANotEligiblePointsNotEnoughView
                case (true, true, true, _):
                    FNAPointsEligibleView
                case (true, true, false, _):
                    FNANotEligiblePointsEnoughView
                case (true, false, _, true):
                    FNAEligiblePointsNotEnoughView
                case (true, false, _, false):
                    FNANotEligiblePointsNotEnoughView
                default: EmptyView()
                }
                
                if !state.redeemedFNAs.isEmpty {
                    modifyRedeemView
                } else if shouldShowRedeemCTA {
                    redeemView
                }
            }
        }
        .sheetAdaptable(isPresented: $showFreeNightAwardsModal) {
            if let delegate = dataStore.configuration?.delegate {
                AnyView(delegate.requestFreeNightAwardListView(awards: eligibleFNAs))
                    .presentationCornerRadius(30)
            } else {
                EmptyView()
            }
        }
    }

    private var hasEnoughPoints: Bool {
        guard let userPoints = dataStore.loyaltyInfo?.currentPointsBalance else { return false }
        let pointsToRedeem = dataStore.cart?.totalAmount.totalPointsUsed?.toInt() ?? 0

        return userPoints >= pointsToRedeem
    }

    private var eligibleFNAs: [FreeNightAwardDetail] {
        guard let FNAs = dataStore.cart?.eligibleFNAs else { return [] }
        return FNAs
    }

    private var hasEligibleFNA: Bool {
        !eligibleFNAs.isEmpty && canUseFNAs
    }
    
    // current guest's points balance
    private var pointsBalance: Int {
        dataStore.loyaltyInfo?.currentPointsBalance ?? 0
    }
    
    // current guest's FNAs
    private var numberOfTotalFNAs: Int {
        dataStore.loyaltyInfo?.freeNightAwardsCount ?? 0
    }
    
    private var canUseFNAs: Bool {
        let isMultiRoom = searchCriteria.roomsAndGuests.roomsCount > 1
        return !isMultiRoom && !(state.currentRate?.isPointsWithUpgradeRate ?? false)
    }
    
    private var hasFNA: Bool {
        numberOfTotalFNAs > 0 && canUseFNAs
    }
    
    private var hasEnoughEligibleFNAs: Bool {
        let totalPointsCostWithCerts = dataStore.cart?.pointsRequiredToRedeem ?? Int.max
        return pointsBalance >= totalPointsCostWithCerts
    }
    
    private var shouldShowRedeemCTA: Bool {
        (hasFNA && hasEnoughEligibleFNAs) || (hasFNA && hasEnoughPoints && hasEligibleFNA)
    }

    @ViewBuilder private var FNAPointsEligibleView: some View {
        StandardCard(cardType: .type9) {
            HStack {
                VStack(alignment: .leading, spacing: .space.large) {
                    pointsSummaryView
                    FNASummaryView
                }
                Spacer()
            }

            .padding(.space.large)
            .frame(maxWidth: .infinity)
        }
    }

    @ViewBuilder private var FNAEligiblePointsNotEnoughView: some View {
        VStack(spacing: .space.medium) {
            StandardCard(cardType: .type9) {
                HStack {
                    pointsInsufficientView
                    Spacer()
                }

                .padding(.space.large)
                .frame(maxWidth: .infinity)
            }
            StandardCard(cardType: .type9) {
                HStack {
                    FNASummaryView
                    Spacer()
                }

                .padding(.space.large)
                .frame(maxWidth: .infinity)
            }
        }
    }

    @ViewBuilder private var FNANotEligiblePointsEnoughView: some View {
        StandardCard(cardType: .type9) {
            HStack {
                VStack(alignment: .leading, spacing: .space.large) {
                    pointsSummaryView
                    if hasFNA {
                        FNANotEligibleView
                    }
                }
                Spacer()
            }

            .padding(.space.large)
            .frame(maxWidth: .infinity)
        }
    }

    @ViewBuilder private var FNANotEligiblePointsNotEnoughView: some View {
        StandardCard(cardType: .type9) {
            HStack {
                VStack(alignment: .leading, spacing: .space.large) {
                    pointsInsufficientView
                    if hasFNA {
                        FNANotEligibleView
                    }
                }
                Spacer()
            }

            .padding(.space.large)
            .frame(maxWidth: .infinity)
        }
    }

    @ViewBuilder private var FNASummaryView: some View {
        if let loyaltyInfo = dataStore.loyaltyInfo {
            let tier = loyaltyInfo.tierLevel
            HStack(alignment: .center, spacing: .space.small) {
                Image.icon(.loyalty(type: .free_night_award), size: .small, renderingMode: .template)
                    .foregroundStyle(tier.tintColor())
                Button {
                    showFreeNightAwardsModal.toggle()
                } label: {
                    Text(.ReviewReservation.totalFreeNightAwardsList(freeNightAwards: eligibleFNAs.count))
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.default)
                }
                .buttonStyle(.plain)
            }
        }
    }

    @ViewBuilder private var pointsSummaryView: some View {
        if let loyaltyInfo = dataStore.loyaltyInfo {
            let tier = loyaltyInfo.tierLevel
            HStack(alignment: .center, spacing: .space.small) {
                Image.icon(.system(type: .star_outline), size: .small, renderingMode: .template)
                    .foregroundStyle(tier.tintColor())
                Text(.ReviewReservation.totalPointsList(totalPoints: loyaltyInfo.currentPointsBalance)) // You have <> points.
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.default)
            }
        }
    }

    @ViewBuilder private var pointsInsufficientView: some View {
        if let loyaltyInfo = dataStore.loyaltyInfo {
            let tier = loyaltyInfo.tierLevel
            HStack(alignment: .top, spacing: .space.small) {
                Image.icon(.system(type: .star_outline), size: .small, renderingMode: .template)
                    .foregroundStyle(tier.tintColor())
                VStack(alignment: .leading, spacing: .space.demiLarge) {
                    Text(.ReviewReservation.totalPointsNotEnough(totalPoints: loyaltyInfo.currentPointsBalance))
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.default)
                    TertiaryButton(.ReviewReservation.purchasePoints, type: .rightIcon(icon: .system(type: .arrow_forward)), verticalPadding: 0) {
                        guard let propertyCode = state.currentProperty?.id,
                              let url = URL(string: "https://www.marriott.com.cn/reservation/availability.mi?propertyCode=\(propertyCode)") else { return }
                        guard UIApplication.shared.canOpenURL(url) else { return }
                        UIApplication.shared.open(url)
                    }
                    .foregroundStyle(.theme.text.attention)
                }
            }
        }
    }

    @ViewBuilder private var FNANotEligibleView: some View {
        if let loyaltyInfo = dataStore.loyaltyInfo {
            let tier = loyaltyInfo.tierLevel
            HStack(alignment: .center, spacing: .space.small) {
                Image.icon(.loyalty(type: .free_night_award), size: .small, renderingMode: .template)
                    .foregroundStyle(tier.tintColor())

                Button {
                    showFreeNightAwardsModal.toggle()
                } label: {
                    Text(.ReviewReservation.totalFreeNightAwardsNotEligible)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.alternate)
                }
                .buttonStyle(.plain)
            }
        }
    }

    private var skeletonView: some View {
        StandardCard(cardType: .type9) {
            HStack(alignment: .top, spacing: .space.small) {
                if let loyaltyInfo = dataStore.loyaltyInfo {
                    let tier = loyaltyInfo.tierLevel
                    Image.icon(.system(type: .star_outline), size: .small, renderingMode: .template)
                        .foregroundStyle(tier.tintColor())
                    VStack(alignment: .leading, spacing: .space.demiLarge) {
                        SkeletonText(length: .full)
                        SkeletonText(length: .threeQuarters)
                    }
                }
            }

            .padding(.space.large)
            .frame(maxWidth: .infinity)
        }
    }

    private var redeemView: some View {
        ListItemLayout {
            Text(.ReviewReservation.redeemFreeNights)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
        } bodyContent: {
            EmptyView()
        } headerContent: {
            EmptyView()
        } leadingContent: {
            Image(icon: .loyalty(type: .free_night_award))
                .foregroundStyle(brandColor?.category(.brandIcon) ?? .black)
        } trailingContent: {
            TertiaryButton(.ReviewReservation.redeemNow, type: .rightIcon(icon: .system(type: .arrow_right))) {
                navControl.push(Destination.redeemFNA)
            }
            .foregroundStyle(brandColor?.category(.brandTextLink) ?? .black)
        } footerContent: {
            EmptyView()
        }
    }

    private var modifyRedeemView: some View {
        ListItemLayout {
            Text(.ReviewReservation.freeNightRedeemedTitle)
                .textStyle(.subtitleMedium)
                .foregroundStyle(.theme.text.default)
        } bodyContent: {
            Text(.ReviewReservation.freeNightRedeemedBody(state.redeemedFNAs.count))
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
        } headerContent: {
            EmptyView()
        } leadingContent: {
            Image(icon: .loyalty(type: .free_night_award))
                .foregroundStyle(brandColor?.category(.brandIcon) ?? .black)
        } trailingContent: {
            TertiaryButton(.ReviewReservation.freeNightRedeemedAction, type: .rightIcon(icon: .system(type: .arrow_right))) {
                navControl.push(Destination.redeemFNA)
            }
        } footerContent: {
            EmptyView()
        }
    }
}
