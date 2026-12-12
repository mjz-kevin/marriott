//
//  RateDetailView.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/7/24.
//

import SwiftUI
import CommonUI
import CommonData
import Common

struct RateDetailView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state
    @Environment(\.dismiss) private var dismiss
    @Environment(\.groupBookingEnvironment) private var groupBookingEnvironment
    @State private var terms: Room.Terms?

    let room: Room
    let rate: Rate
    let shouldDisplayFooter: Bool // footer is not needed when presented from reservation view
    let isIncludeTaxAndFees: Bool
    let searchCriteria: SearchCriteria
    let selectAction: () -> Void
    
    /// Cancellation Policy Rule (CP, CF, CPC) descriptions are handled separately.
    let cancellationPolicyRuleCodes: [Room.Terms.Rule.Code] = [.CP, .CF, .CPC]
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: .space.medium) {
                if let property = state.currentProperty {
                    Text(property.name)
                        .textStyle(.overline)
                        .foregroundStyle(.theme.text.alternate)
                }
                VStack(alignment: .leading, spacing: .space.small) {
                    Text(rate.name)
                    if let description = rate.description {
                        Text(description)
                    }
                }
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
                
                if let terms {
                    VStack(alignment: .leading, spacing: 0) {
                        tails(for: terms.productRules)
                        if terms.isVerificationRequired {
                            verificationTile
                        }
                        modifyResverationTile
                        cancellationPolicyTail(for: terms)
                    }
                } else {
                    loadingView
                }
            }
        }
        .contentMargins(.horizontal, .spaceRole.appMargin, for: .scrollContent)
        .contentMargins(.top, .space.demiLarge, for: .scrollContent)
        .contentMargins(.bottom, .space.large, for: .scrollContent)
        .safeAreaInset(edge: .top) {
            headerView
        }
        .safeAreaInset(edge: .bottom) {
            if shouldDisplayFooter {
                footerView
            }
        }
        .trackViewAnalytics(for: .onAppear) {
            BookingAnalytics.RateDetails.screenViewed
        }
    }
    
    var headerView: some View {
        VStack(spacing: .space.demiXLarge) {
            HStack {
                Spacer()
                Button {
                    dismiss()
                } label: {
                    Image(icon: .system(type: .clear))
                        .frame(width: 24, height: 24)
                        .foregroundStyle(.theme.icon.default)
                }
            }
            .frame(maxWidth: .infinity)
            Text(.rateDetails)
                .textStyle(.titleSmall)
                .foregroundStyle(.theme.text.default)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(.horizontal, .spaceRole.appMargin)
        .padding(.top, .space.demiXLarge)
        .padding(.bottom, .space.large)
        .background(.theme.background.content)
        .overlay(alignment: .top) {
            Capsule()
                .frame(width: 42, height: 4)
                .foregroundStyle(.theme.icon.alternate)
                .offset(y: 8)
        }
    }
    
    var footerView: some View {
        HStack(spacing: 0) {
            priceView
            PrimaryButton(.select, type: .largeWrapContent) {
                dismiss()
                selectAction()
            }
        }
        .padding(.vertical, .spaceRole.cardMarginDefault)
        .padding(.horizontal, .space.demiXLarge)
        .background(.theme.background.content)
        .overlay(alignment: .top) {
            HorizontalDivider()
        }
    }
    
    @ViewBuilder
    var priceView: some View {
        let priceDetail = priceDetail()
        VStack(alignment: .leading, spacing: .space.small) {
            if let cashValue = priceDetail.cash, let currencyValue = priceDetail.currency {
                HStack(alignment: .firstTextBaseline, spacing: .space.small) {
                    HStack(spacing: 0) {
                        Text(ExchangeableCurrency(code: currencyValue).symbol)
                        Text(Int(cashValue.rounded(.down)), format: .number)
                    }
                    .textStyle(.priceActive)
                    .foregroundStyle(.theme.text.default)
                    Text(.pricePerNight(currencyValue))
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.default)
                }
            }
            if let pointsValue = priceDetail.points {
                HStack(alignment: .firstTextBaseline, spacing: .space.small) {
                    Text("\(priceDetail.cash != nil ? "+" : "")\(pointsValue.formatted(.number))")
                        .textStyle(.priceActive)
                        .foregroundStyle(.theme.text.default)
                    Text(.pointsStay)
                        .textStyle(.bodyExtraSmall)
                        .foregroundStyle(.theme.text.default)
                }
            }
            if isIncludeTaxAndFees {
                Text(.taxesAndFeesIncluded)
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
    
    func priceDetail() -> (cash: Double?, currency: String?, points: Int?) {
        var cashValue: Double?
        var currencyValue: String?
        var pointsValue: Int?
        let roomsCount = Double(searchCriteria.roomsAndGuests.roomsCount)
        let payment: Rate.Payment? = if let targetCurrency = searchCriteria.currency,
                                        let currencyExchanger = dataStore.configuration?.currencyExchanger {
            rate.payment?.exchange(to: targetCurrency, with: currencyExchanger)
        } else {
            rate.payment
        }
        switch payment {
        case .cash(let cash):
            let price = isIncludeTaxAndFees ? cash.totalPricePerRoomNight : cash.pricePerRoomNight
            cashValue = floor(price.amount)
            currencyValue = price.currency
        case .points(let points):
            let ratePoints = points.pointsPerStay
            pointsValue = ratePoints.points
        case .mixed(let mixed):
            let price = isIncludeTaxAndFees ? mixed.totalPricePerRoomNight : mixed.pricePerRoomNight
            cashValue = floor(price.amount)
            currencyValue = price.currency
            let ratePoints = mixed.pointsPerStay
            pointsValue = ratePoints.points
        case .none:
            break
        }
        return (cashValue, currencyValue, pointsValue)
    }
    
    @ViewBuilder
    func tails(for rules: [Room.Terms.Rule]) -> some View {
        let filteredRules = rules.filter { !cancellationPolicyRuleCodes.contains($0.code) }
        ForEach(filteredRules) { rule in
            let additionalRateInformationTitle = LocalizedStringResource.additionalRateInformation.toString()
            let title = (rule.code == .RF && !rule.descriptions.isEmpty) ? additionalRateInformationTitle : rule.title
            let description = rule.descriptions.joined(separator: " ")
            RateDetailViewTile(title: title, description: description)
        }
    }
    
    @ViewBuilder
    var verificationTile: some View {
        let title = LocalizedStringResource.whenYouCheckIn.toString()
        let description = LocalizedStringResource.pleaseBePreparedToShowProofOfEligibilityForYourRateSuchAsAMembershipCardCorporateOrGovernmentIdentificationCardOrProofOfYourAge.toString()
        RateDetailViewTile(title: title, description: description)
    }
    
    @ViewBuilder
    var modifyResverationTile: some View {
        let title = LocalizedStringResource.modifyingYourReservation.toString()
        let description = LocalizedStringResource.anyChangeInTheLengthOrDatesOfAReservationMayResultInARateChange.toString()
        RateDetailViewTile(title: title, description: description)
    }
    
    @ViewBuilder
    func cancellationPolicyTail(for terms: Room.Terms) -> some View {
        // Group booking events do not include a cancellation policy.
        if !groupBookingEnvironment.isActiveGroupBooking, let description = terms.cancellationPolicyTailDescription {
            RateDetailViewTile(title: LocalizedStringResource.cancellationPolicy.toString(), description: description)
        }
    }
    
    var loadingView: some View {
        ProgressView()
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .task {
                do {
                    terms = try await dataStore.fetchRoomTerms(roomId: rate.id)
                    state.currentRoom?.terms = terms
                } catch {
                    
                }
            }
    }
}


struct RateDetailViewTile: View {
    let title: String
    let description: String
    
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            VStack(alignment: .leading, spacing: .space.small) {
                Group {
                    Text(title)
                        .textStyle(.subtitleLarge)
                    Text(description)
                        .textStyle(.bodySmall)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .foregroundStyle(.theme.text.default)
            .padding(.top, .space.large)
            .padding(.bottom, .space.demiXLarge)
            HorizontalDivider()
        }
    }
}
