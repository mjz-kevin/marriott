//
//  SwiftUIView.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/7/16.
//

import SwiftUI
import CommonUI
import CommonData

struct RateCardSectionView: View {
    @Environment(\.redactionReasons) var redactionReasons
    @Environment(\.mbopInfoEnvironment) var mbopInfoEnvironment
    @Environment(DataStore.self) private var dataStore
    
    let rateType: Rate.RateType
    let rates: [Rate]
    let room: Room
    let isIncludeTaxAndFees: Bool
    @State private var isShowMore = false
    
    let searchCriteria: SearchCriteria
    
    @State private var showFreeNightAwardsSheet = false
    var body: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Group {
                if rateType == .offers,
                   let mbopTitle = mbopInfoEnvironment.mbopInfo?.title {
                    Text(mbopTitle)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                } else if rateType == .pointsAndMore {
                    pointsAndMoreHeader
                } else {
                    Text(rateType.localized)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                }
            }
            .skeletonLoader(isLoading: redactionReasons == .placeholder)
            
            ForEach(rates.prefix(isShowMore ? rates.count : 2)) { rate in
                RateCardView(rate: rate, room: room, isIncludeTaxAndFees: isIncludeTaxAndFees, isOfferRate: rateType == .offers, searchCriteria: searchCriteria)
            }
            if rates.count > 2 {
                showMoreButton
            }
        }
        .sheetAdaptable(isPresented: $showFreeNightAwardsSheet) {
            if let delegate = dataStore.configuration?.delegate {
                AnyView(delegate.sharedFreeNightAwardsView())
                    .presentationCornerRadius(30)
            } else {
                EmptyView()
            }
        }
    }
    
    @ViewBuilder
    private var pointsAndMoreHeader: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            Text(rateType.localized)
                .textStyle(.subtitleLarge)
                .foregroundStyle(.theme.text.default)
            HStack(alignment: .center, spacing: .space.small) {
                Text(pointsAndMoreRewardsSummary)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
                if showsFreeNightAwardsTooltip {
                    Button {
                        showFreeNightAwardsSheet = true
                    } label: {
                        Image(icon: Icon.system(type: .information))
                            .resizable()
                            .frame(width: 16, height: 16)
                            .foregroundStyle(.theme.text.alternate)
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(
                        LocalizedStringResource.rateListPointsAndMoreFreeNightAwardsAccessibility
                    )
                }
            }
        }
    }
    
    private var showsFreeNightAwardsTooltip: Bool {
        (dataStore.loyaltyInfo?.freeNightAwardsCount ?? 0) >= 1
    }
    
    private var pointsAndMoreRewardsSummary: String {
        let points = dataStore.loyaltyInfo?.currentPointsBalance ?? 0
        let freeNightAwards = dataStore.loyaltyInfo?.freeNightAwardsCount ?? 0
        let pointsStr = points.toDisplayedText()
        if freeNightAwards == 0 {
            return LocalizedStringResource.rateListPointsAndMoreRewardsPointsOnly(pointsStr).toString()
        }
        let fnaStr = freeNightAwards.string()
        return LocalizedStringResource.rateListPointsAndMoreRewardsWithFreeNights(pointsStr, fnaStr).toString()
    }
    
    @ViewBuilder
    var showMoreButton: some View {
        let moreRatesCount = rates.count - 2
        TertiaryButton(
            isShowMore ?
                .hideElements(moreRatesCount, rateType.localized) :
                    .showElements(moreRatesCount, rateType.localized),
            type: .rightIcon(
                icon: .system(
                    type: isShowMore ? .minus : .add
                )
            )
        ) {
            isShowMore.toggle()
        }
        .skeletonLoader(isLoading: redactionReasons == .placeholder)
        .frame(height: 48)
        .frame(maxWidth: .infinity)
        .background {
            RoundedRectangle(cornerRadius: .borderRadius.large)
                .fill(.theme.background.card)
                .stroke(.theme.border.default, lineWidth: 1)
        }
    }
}
