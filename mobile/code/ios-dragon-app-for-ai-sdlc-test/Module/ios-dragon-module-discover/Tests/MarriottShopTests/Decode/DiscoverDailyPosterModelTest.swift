//
//  DiscoverDailyPosterModelTest.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/9/15.
//

import Testing
@testable import MarriottDiscover
import Foundation
import MBoxes

@Suite("DiscoverDailyPosterModelTest")
struct DiscoverDailyPosterModelTest {
    
    @Test("decode")
    func decode() throws {
        let model: ContentBaseModel<DiscoverDailyPosterModel> = try JSONDecoder.decode(from: Self.json)
        #expect(model.lineupItems?.count == 1)
        #expect(model.lineupItems?.first?.source?.first == "InlineMarketingContent")
        #expect(model.lineupItems?.first?.sourceContent?.first?.tracking?.analyticsName == "shanghai_stregis_promo")
        #expect(model.lineupItems?.first?.sourceContent?.first?.tracking?.analyticsCategory == "luxury_hotels")
        #expect(model.lineupItems?.first?.sourceContent?.first?.tracking?.metaTags == "奢华酒店, 静安区, 城市度假")
        #expect(model.lineupItems?.first?.sourceContent?.first?.dayOfMonth == 15)
        #expect(model.lineupItems?.first?.sourceContent?.first?.mashaCode == "STR_SHANGHAI_001")
        #expect(model.lineupItems?.first?.sourceContent?.first?.brandCode == "STREGIS")
        #expect(model.lineupItems?.first?.sourceContent?.first?.description == "在日赛谷的云雾与山影间，遇见一段静谧而奢雅的时光。")
        #expect(model.lineupItems?.first?.sourceContent?.first?.image?.absoluteString == "https://example.com/images/stregis_shanghai.jpg")
        #expect(model.lineupItems?.first?.sourceContent?.first?.hotelName == "上海静安瑞吉酒店")
        #expect(model.lineupItems?.first?.sourceContent?.first?.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118335")
        
        #expect(model.lineupItems?.first?.sourceContent?.last?.tracking?.analyticsName == "hangzhou_four_seasons")
        #expect(model.lineupItems?.first?.sourceContent?.last?.tracking?.analyticsCategory == "lake_resorts")
        #expect(model.lineupItems?.first?.sourceContent?.last?.tracking?.metaTags == "西湖, 奢华酒店, 文化体验")
        #expect(model.lineupItems?.first?.sourceContent?.last?.dayOfMonth == 17)
        #expect(model.lineupItems?.first?.sourceContent?.last?.mashaCode == "FS_HANGZHOU_003")
        #expect(model.lineupItems?.first?.sourceContent?.last?.brandCode == "FOURSEASONS")
        #expect(model.lineupItems?.first?.sourceContent?.last?.description == "在西子湖畔的晨曦与暮色中，品味江南园林的精致与宁静。")
        #expect(model.lineupItems?.first?.sourceContent?.last?.image?.absoluteString == "https://example.com/images/fs_hangzhou.jpg")
        #expect(model.lineupItems?.first?.sourceContent?.last?.hotelName == "杭州西子湖四季酒店")
        #expect(model.lineupItems?.first?.sourceContent?.last?.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118334")
    }
}

extension DiscoverDailyPosterModelTest {
    
    static let json = """
{
    "lineupItems": [
        {
            "source": [
                "InlineMarketingContent"
            ],
            "sourceContent": [
                {
                    "tracking": {
                        "analyticsName": "shanghai_stregis_promo",
                        "analyticsCategory": "luxury_hotels",
                        "metaTags": "奢华酒店, 静安区, 城市度假"
                    },
                    "dayOfMonth": 15,
                    "mashaCode": "STR_SHANGHAI_001",
                    "brandCode": "STREGIS",
                    "description": "在日赛谷的云雾与山影间，遇见一段静谧而奢雅的时光。",
                    "image": "https://example.com/images/stregis_shanghai.jpg",
                    "hotelName": "上海静安瑞吉酒店",
                    "destination": "marriott-cn://mobile?fid=mbo&oid=off-118335"
                },
                {
                    "tracking": {
                        "analyticsName": "hangzhou_four_seasons",
                        "analyticsCategory": "lake_resorts",
                        "metaTags": "西湖, 奢华酒店, 文化体验"
                    },
                    "dayOfMonth": 17,
                    "mashaCode": "FS_HANGZHOU_003",
                    "brandCode": "FOURSEASONS",
                    "description": "在西子湖畔的晨曦与暮色中，品味江南园林的精致与宁静。",
                    "image": "https://example.com/images/fs_hangzhou.jpg",
                    "hotelName": "杭州西子湖四季酒店",
                    "destination": "marriott-cn://mobile?fid=mbo&oid=off-118334"
                }
            ]
        }
    ]
}
"""
}
