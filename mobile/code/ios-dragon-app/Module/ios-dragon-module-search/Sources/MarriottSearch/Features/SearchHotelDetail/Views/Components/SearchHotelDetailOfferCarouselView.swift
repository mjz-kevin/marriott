//
//  OfferCarousel.swift
//  MarriottShop
//
//  Created by John Suarez on 9/25/25.
//
import SwiftUI
import CommonUI
import CommonData
import Common

extension SearchHotelDetail {
    struct OfferCarouselView: View {
        @Environment(\.navControl) private var navControl
        @Environment(SharedEnvironment.self) var sharedEnvironment
        @Environment(SearchCriteriaEnvironment.self) var searchCriteriaEnvironment
        @Environment(SearchEnvironment.self) var searchEnvironment
        
        let property: Property
        let offers: [OffersSearchOffer]
        
        public init(property: Property, offers: [OffersSearchOffer]) {
            self.property = property
            self.offers = offers
        }
        
        var body: some View {
            VStack(alignment: .leading, spacing: .space.large) {
                HStack(alignment: .center, spacing: .space.large) {
                    Text(.HotelDetail.offersSectionTitle)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
//                .padding(.horizontal, .spaceRole.appMargin)
                
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(alignment: .top, spacing: .space.large) {
                        ForEach(Array(offers.enumerated()), id: \.element.id) { index, offer in
                            OfferCarouselCardView(offer: offer, defaultImageIndex: index)
                                .onTapGesture {
                                    navControl.navigateToOfferDetail(
                                        property: property,
                                        offerId: offer.id,
                                        defaultImageIndex: (index % 4)
                                    )
                                }
                                .trackInteractionAnalytics(for: .onTap) {
                                    SearchAnalytics.HotelDetails.offerCTA
                                }
                        }
                    }
                }
//                .contentMargins(.horizontal, .spaceRole.appMargin, for: .scrollContent)
                .scrollClipDisabled()
                .fixedSize(horizontal: offers.count <= 1, vertical: false)
                .frame(maxWidth: .infinity, alignment: .center)
            }
        }
    }
}
