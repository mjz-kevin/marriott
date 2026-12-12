//
//  SearchHotelDetailHeroView.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/16.
//

import SwiftUI
import CommonUI

extension SearchHotelDetail {
    struct HeroView<BasicContent: View>: View {
        let brandCode: String
        let propertyId: String
        let imageURLs: [URL]
        let basicContent: BasicContent

        init(
            brandCode: String,
            propertyId: String,
            imageURLs: [URL],
            @ViewBuilder basicContent: () -> BasicContent = { EmptyView() }
        ) {
            self.brandCode = brandCode
            self.propertyId = propertyId
            self.imageURLs = imageURLs
            self.basicContent = basicContent()
        }

        var body: some View {
            HeroCarousel(marriottImageURLs: imageURLs, scrollBehavior: .finite)
                .carouselIndicators(.number, padding: EdgeInsets(top: 0, leading: 0, bottom: .space.demiXLarge, trailing: .space.xLarge))
                .ignoresSafeArea(edges: .horizontal)
                .overlay(alignment: .bottom) {
                    VStack(alignment: .leading, spacing: .space.large) {
                        BrandLogoImage(
                            brandCode: brandCode,
                            propertyCode: propertyId,
                            renderingMode: .template(AnyShapeStyle(.white))
                        )
                        .frame(width: 126, height: 84, alignment: .bottom)

                        basicContent
                    }
                    .padding(.bottom, .spaceRole.appMargin)
                    .frame(maxWidth: .infinity, alignment: .bottomLeading)
                }
        }
    }
}
