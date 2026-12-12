//
//  OfferCarouselCard.swift
//  MarriottShop
//
//  Created by John Suarez on 9/25/25.
//

import CommonData
import CommonUI
import SwiftUI

extension SearchHotelDetail {
    struct OfferCarouselCardView: View {
        let offer: OffersSearchOffer
        let defaultImageIndex: Int
        
        init(offer: OffersSearchOffer, defaultImageIndex: Int) {
            self.offer = offer
            self.defaultImageIndex = defaultImageIndex
        }

        var body: some View {
            let shape = RoundedRectangle(cornerRadius: .borderRadius.large)
            VStack(alignment: .leading, spacing: .zero) {
                offerImage
                VStack {
                    HStack(alignment: .top, spacing: .space.medium) {
                        offerInformation
                    }
                }
            }
            .frame(width: 311)
            .clipShape(shape)
            .background {
                shape
                    .fill(.theme.background.card)
                    .stroke(.theme.border.card, lineWidth: .borderWidth.thin)
                    .shadow(type: .shadow02)
            }
        }

        @ViewBuilder
        var offerImage: some View {
            if let imageUrl = offer.imageUrl?.nilIfEmpty() {
                AsyncImageView(marriottURL: imageUrl, fit: .thumbnail)
                    .frame(width: 311, height: 133)
                    .scaledToFit()
                    .clipped()
            }
            else {
                Rectangle()
                    .aspectRatio(21.0 / 9.0, contentMode: .fit)
                    .overlay {
                        MBopDefaultImage(index: defaultImageIndex)
                            .aspectRatio(contentMode: .fill)
                    }
                    .clipped()
            }
        }

        @ViewBuilder
        var offerInformation: some View {
            VStack(alignment: .leading, spacing: .space.medium) {
                Text(offer.title)
                    .textStyle(.subtitleMedium)
                    .frame(maxWidth: .infinity, alignment: .leading)
                if let category = offer.offerCategory {
                    HStack(alignment: .center, spacing: .space.small) {
                        Image(icon: .loyalty(type: .member_rates))
                            .resizable()
                            .frame(width: .space.demiLarge, height: .space.demiLarge)
                            .foregroundStyle(.theme.icon.alternate)
                        Text(category)
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                    }
                }
            }
            .padding(.spaceRole.cardMarginDefault)
        }
    }
}

