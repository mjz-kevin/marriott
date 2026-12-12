//
//  OffersModel.swift
//  Loyalty
//
//  Created by iwang632 on 2025/9/9.
//

import SwiftUI
import CommonData
import CommonUI
import MBoxes

struct OffersStandardView: View {
    var offer: RecommendForYouModel
    var action: (() -> Void)? = nil
    
    enum Constants {
        static let offersSquareSizeHeight: Double = 252.0
    }
    
    var body: some View {
        Button {
            self.action?()
        } label: {
            AsyncImageView(url: offer.imageURL)
                .frame(height: Constants.offersSquareSizeHeight)
                .shadeImageOverlay()
                .clipShape(RoundedRectangle(cornerRadius: 10))
                .shadow(type: .none)
                .overlay(alignment: .topLeading) {
                    offer.tag.map { tag in
                        OverlayTagView(
                            icon: tag.icon,
                            text: tag.title,
                            isFullCornerRadius: true
                        )
                        .padding(.space.large)
                    }
                }
                .overlay(alignment: .bottom) {
                    VStack(alignment: .leading, spacing: .space.large) {
                        Text(offer.headlineText ?? "")
                            .textStyle(.subtitleExtraLarge)
                            .accessibilityIdentifier("offerViewTitle")
                    }
                    .padding(.bottom, .space.xLarge)
                    .padding(.horizontal, .space.large)
                }
                .foregroundStyle(.theme.text.defaultInverse)
        }
        .buttonStyle(.navStyle)
    }
}

extension RecommendForYouModel {
    static let json = """
    {
      "lineupItems": [
        {
          "source": [
            "InlineMarketingContent"
          ],
          "sourceContent": [
            {
              "offerTag": "",
              "imageURL": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/GettyImages-1292478283:Square",
              "headlineText": "测试 逢8就出发\\n抢88元微信满减券，与秋风一起开溜",
              "destinationURL": "https://campaign.marriott.com.cn/reservation-mp?path=memberDay&scid=2509MD_APP&utm_source=APP&utm_campaign=2509memberday&enrollmentSource=GMDD",
              "category": "loyalty",
              "analyticsName": "Membersday0925",
              "metaTags": "CN-Membersday0925",
              "offerExpirationDate": "2025-09-14T11:59:00-05:00"
            },
            {
              "offerTag": "memberExclusive",
              "imageURL": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/pdt-Xinjiang-Destination-808010326142252:Square",
              "headlineText": "测试  探秘新疆\\n入住获赠高达5000点积分",
              "destinationURL": "marriott://mobile?fid=SR&altsearch=true&m=KRLBR,KRLCY,URCFP,BPLAC&sr=S2449",
              "analyticsCategory": "booking",
              "analyticsName": "CN-XinjiangPush0925",
              "metaTags": "CN-XinjiangPush0925",
              "offerExpirationDate": "2025-09-23T11:59:00-04:00"
            },
            {
              "offerTag": "memberExclusive",
              "imageURL": AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/wi-kulwi-weskulwiwn-520125:Square",
              "headlineText": "吃喝玩乐马来西亚",
              "destinationURL": "marriott://mobile?fid=SR&cn=MY&oid=M96",
              "analyticsCategory": "booking",
              "analyticsName": "MYRoomsCampaign_08/25",
              "metaTags": "CN_MYRoomsCampaign_08/25",
              "offerExpirationDate": "2025-09-30T11:59:00-04:00"
            }
          ]
        }
      ]
    }
    """

    static let mockOffersModel: ContentBaseModel<RecommendForYouModel>? = try? JSONDecoder.decode(from: Self.json)
}

#Preview {
    if let model: RecommendForYouModel = RecommendForYouModel.mockOffersModel?.lineupItems?.first?.sourceContent?.first {
        OffersStandardView(offer: model, action: nil)
            .appMargin()
    }
}
