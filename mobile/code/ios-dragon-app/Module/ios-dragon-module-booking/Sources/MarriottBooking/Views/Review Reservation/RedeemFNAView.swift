//
//  SwiftUIView.swift
//  MarriottBooking
//
//  Created by mai092 on 2026/1/16.
//

import SwiftUI
import Common
import CommonUI

struct RedeemFNAView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var bookingState
    @Environment(\.navControl) var navigation
    @Environment(\.snackbar) var snackbar
    @Environment(\.hotelBrand) private var brandColor
    @State var redeemedFNAs: [FreeNightAwardDetail] = []
    @State var submitState: ViewSubmissionState = .none

    var body: some View {
        VStack(alignment: .leading, spacing: .zero) {
            VStack {
                ForEach(eligibleFNAs, id: \.id) { item in
                    VStack(alignment: .leading, spacing: .zero) {
                        HStack(alignment: .top) {
                            Image.icon(.loyalty(type: .free_night_award))
                                .resizable()
                                .frame(width: .spaceRole.iconLarge, height: .spaceRole.iconLarge)
                                .foregroundStyle(brandColor?.category(.brandIcon) ?? .black)
                                .padding(.trailing, .space.large)
                            VStack(alignment: .leading, spacing: .space.medium) {
                                Text(item.name)
                                    .textStyle(.subtitleMedium)
                                    .foregroundStyle(.theme.text.default)
                                Text(LocalizedStringResource.ReviewReservation.validUntil(formattedDate(for: item)))
                                    .textStyle(.bodySmall)
                                    .foregroundStyle(.theme.text.alternate)
                                Text(LocalizedStringResource.ReviewReservation.freeNightAwardsPointsRequired(item.topOffPoints.formatted(.number)))
                                    .textStyle(.bodySmall)
                                    .foregroundStyle(.theme.text.alternate)
                                    .lineLimit(2)
                                    .multilineTextAlignment(.leading)
                                    .fixedSize(horizontal: false, vertical: true)
                                    .layoutPriority(1)
                                if redeemedFNAs.contains(where: { $0 == item}) {
                                    redeemedView(item: item)
                                } else {
                                    PrimaryButton(.ReviewReservation.freeNightAwardsRedeem, type: .small) {
                                        redeemFNA(item)
                                    }
                                }
                            }
                        }
                        .padding(.vertical, .space.demiLarge)
                        HorizontalDivider()
                    }
                }
            }
            Spacer()
            Text(LocalizedStringResource.ReviewReservation.freeNightAwardsTopOffInfoNote)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
                .padding(.vertical, .space.large)
        }
        .appMargin()
        .background(.theme.background.content)
        .scaffold(largeTitle: LocalizedStringResource.ReviewReservation.freeNightAwardsEligibleTitle.toString())
        .safeAreaInset(edge: .bottom) {
            PrimaryButton(.done, isLoading: submitState == .submitted) {
                Task {
                    await done()
                }
            }
            .padding(.horizontal, .spaceRole.appMargin)
        }
        .onFirstTask {
            redeemedFNAs = bookingState.redeemedFNAs
        }
    }


    private func redeemedView(item: FreeNightAwardDetail) -> some View {
        HStack(alignment: .center, spacing: .space.small) {
            Image(icon: .system(type: .check))
                .foregroundStyle(.theme.icon.actionSuccess)
            Text(.ReviewReservation.freeNightAwardsRedeemed)
                .textStyle(.bodyExtraSmall)
                .foregroundStyle(.theme.text.default)
            Spacer()
            TertiaryButton(.delete) {
                redeemedFNAs.removeAll { $0 == item }
            }
        }
    }

    private var eligibleFNAs: [FreeNightAwardDetail] {
        guard let FNAs = dataStore.cart?.eligibleFNAs else { return [] }
        return FNAs
    }

    private func formattedDate(for item: FreeNightAwardDetail) -> String {
        DateFormatter.localizedString(from: item.expires, dateStyle: .long, timeStyle: .none)
    }

    private func redeemFNA(_ item: FreeNightAwardDetail) {
        if dataStore.cart?.shouldAlertForFNARedemption == true {
            snackbar.show(
                message: LocalizedStringResource.ReviewReservation.fnaFifthNightFreePromotionNotApplicableText.toString(),
                duration: .interactive,
                actions: [.dismiss]
            )
        }

        redeemedFNAs.append(item)
    }

    private func done() async {
        do {
            submitState = .submitted
            guard let currentCart = dataStore.cart else { return }
            try await dataStore.updateCartWithRedemption(currentCart: currentCart, awards: redeemedFNAs)
            bookingState.redeemedFNAs = redeemedFNAs
            await MainActor.run {
                navigation.pop()
            }
        } catch {
            submitState = .error
            snackbar.show(message: error.localizedDescription, style: .error)
        }
    }
}

#Preview {
    RedeemFNAView()
}
