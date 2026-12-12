//
//  ExclusiveOffersView.swift
//  MarriottTrips
//
//  Created by mhou516 on 2026/3/6.
//


import SwiftUI
import CommonUI
import CommonData
import Common
import MBoxes

struct ExclusiveOffersView: View {
    @State private var offers: [RecommendForYouModel] = []
    @Environment(\.openURL) var openURL
    @Environment(\.analytics) var tracker

    let contentService: TripContentService = TripContentServiceImpl()

    var body: some View {
        ZStack {
            Color.clear
            if !offers.isEmpty {
                GroupBox(.exclusiveOffersTitle) {
                    offersCarousel
                        .accessibilityIdentifier("exclusiveOffersLabel")
                }
                .groupBoxStyle(.boxShadow(contentStyle: nil))
            }
        }
        .task {
            offers = (try? await contentService.fetchTripExclusiveOffers()) ?? []
        }
    }

    private var offersCarousel: some View {
        ScrollableHStack(type: .fixedWidthLarge) {
            ForEach(Array(offers.enumerated()), id: \.offset) { offset, offer in
                ExclusiveOfferCard(offer: offer) {
                    if let url = offer.destinationURL {
                        openURL(url)
                    }
                    tracker.track(event: TripsAnalytics.ExclusiveOffers.merchandising(lane: TripMBoxName.tripExclusiveOffers.name.rawValue,
                                                                                      tracking: offer.tracking,
                                                                                      position: offset + 1,
                                                                                      type: .click))
                }
                .containerRelativeFrame(.horizontal, count: 1, span: 1, spacing: SpaceToken.spaceLarge.size)
                .trackViewAnalytics(for: .onAppear) {
                    TripsAnalytics.ExclusiveOffers.merchandising(lane: TripMBoxName.tripExclusiveOffers.name.rawValue,
                                                                 tracking: offer.tracking,
                                                                 position: offset + 1,
                                                                 type: .load)
                }
            }
        }
        .frame(height: 184)
        .safeAreaPadding(.horizontal, .zero)
        .scrollClipDisabled()
    }
}

struct ExclusiveOfferCard: View {
    let offer: RecommendForYouModel
    let action: () -> Void

    var body: some View {
        Button {
            action()
        } label: {
            AsyncImageView(url: offer.imageURL)
                .frame(height: 184)
                .shadeImageOverlay()
                .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius))
                .shadow(type: .none)
                .overlay(alignment: .bottomLeading) {
                    VStack(alignment: .leading, spacing: .space.small) {
                        Group {
                            Text(offer.headlineText ?? "")
                                .lineLimit(2)
                        }
                        .textStyle(.subtitleExtraLarge)

                        if let bodyText = offer.bodyText, !bodyText.isEmpty {
                            Group {
                                Text(bodyText)
                                    .lineLimit(1)
                            }
                            .textStyle(.bodySmall)
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.bottom, .space.large)
                    .padding(.horizontal, .space.large)
                }
                .foregroundStyle(.theme.text.defaultInverse)
        }
    }
}

extension LocalizedStringResource {

    static var exclusiveOffersTitle: LocalizedStringResource {
        return .init(
            "trip_detail_exclusive_offers_label",
            defaultValue: "专享优惠",
            table: "MarriottTrips",
            bundle: .atURL(Bundle.module.bundleURL)
        )
    }
}
