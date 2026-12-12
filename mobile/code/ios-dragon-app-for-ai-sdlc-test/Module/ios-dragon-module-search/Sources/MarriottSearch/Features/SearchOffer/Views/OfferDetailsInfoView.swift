//
//  OfferDetailsInfoView.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/19.
//

import CommonData
import CommonUI
import SwiftUI

extension SearchOffer {
    public struct DetailsInfoView: View {
        @Environment(\.colorTheme) private var colorTheme
        @Environment(\.hotelBrand) private var brand
        @Environment(\.openURL) var openURL

        var offer: Offer
        var termsAction: (String) -> Void
        
        public init(offer: Offer, termsAction: @escaping (String) -> Void)
        {
            self.offer = offer
            self.termsAction = termsAction
        }

        public var body: some View {
            VStack(alignment: .leading, spacing: .space.demiXLarge) {
                VStack(spacing: .space.large) {
                    // Icon
                    Image.icon(.hospitality(type: .tag), size: .large)
                        .foregroundStyle(.brand.icon)
                    
                    // Title
                    Text(offer.title)
                        .textStyle(.subtitleExtraLarge)
                        .padding(.bottom, .space.medium)
                        .multilineTextAlignment(.center)
                }
                .frame(maxWidth: .infinity, alignment: .center)
                
                VStack(spacing: .space.large) {
                    HorizontalDivider()
                    
                    // Offer Start
                    HStack(alignment: .center) {
                        Text(.OfferDetails.offerBeginsLabel)
                            .textStyle(.labelSmall)
                            .foregroundStyle(.theme.text.alternate)
                        Spacer()
                        Text(offer.stayStartDate, format: .dateTime.month().day())
                            .textStyle(.labelSmall)
                    }
                    
                    // Offer End
                    HStack {
                        Text(.OfferDetails.offerEndsLabel)
                            .textStyle(.labelSmall)
                            .foregroundStyle(.theme.text.alternate)
                        Spacer()
                        Text(offer.stayEndDate, format: .dateTime.month().day())
                            .textStyle(.labelSmall)
                    }
                    
                    // Min Stay
                    HStack {
                        Text(.OfferDetails.offerMinimumStayLabel)
                            .textStyle(.labelSmall)
                            .foregroundStyle(.theme.text.alternate)
                        Spacer()
                        Text(.OfferDetails.offerMinimumStayNights(offer.minimumStay))
                            .textStyle(.labelSmall)
                    }
                    
                    HorizontalDivider()
                }
                .frame(maxWidth: .infinity)

                // Description Teaser
                VStack(alignment: .leading, spacing: .space.large) {
                    Text(.OfferDetails.details)
                        .textStyle(.overline)
                        .foregroundStyle(.theme.text.alternate)
                    
                    // Description
                    if let description = offer.description {
                        let teaser = offer.descriptionTeaser.map { $0 + "<br>" } ?? ""
                        DeferredHTMLText(html: teaser + description, textStyle: .bodyMedium, lineSpacing: 10)
                    }
                }
                .frame(maxWidth: .infinity)

                // Terms & Conditions
                let terms = (offer.termsAndConditions ?? "") + (offer.additionalTerms ?? "")
                
                if !terms.isEmpty {
                    Text(.OfferDetails.offerTermsConditions)
                        .textStyle(.buttonSmall)
                        .onTapGesture {
                            termsAction(terms)
                        }
                }
            }
            .background(.theme.background.content)
            .frame(maxWidth: .infinity)
            .safeAreaPadding(.spaceRole.appMargin)
        }
    }
}
