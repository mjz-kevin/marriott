//
//  NativeCampainPageModelTest.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/9/4.
//

import Testing
import Common
@testable import MarriottDiscover
import Foundation
import MBoxes

@Suite("NativeCampainPageModelTest")
struct NativeCampainPageModelTest {
    
    @Test("decode")
    func decode() throws {
        let model: ContentBaseModel<NativeCampainPageModel> = try JSONDecoder.decode(from: Self.json)
        #expect(model.lineupItems?.count == 1)
        #expect(model.lineupItems?.first?.source?.first == "InlineMarketingContent")
        #expect(model.lineupItems?.first?.sourceContent?.first?.ncpid == "DME4612")
        #expect(model.lineupItems?.first?.sourceContent?.first?.tracking?.analyticsName == "Membersday0925")
        #expect(model.lineupItems?.first?.sourceContent?.first?.tracking?.analyticsCategory == "loyalty")
        #expect(model.lineupItems?.first?.sourceContent?.first?.tracking?.metaTags == "CN-Membersday0925")
        #expect(model.lineupItems?.first?.sourceContent?.first?.heroBanner?.first?.image?.absoluteString == AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/pdt-Destination-Marketing-HN-262390919355145:Square")
        #expect(model.lineupItems?.first?.sourceContent?.first?.heroBanner?.last?.image?.absoluteString == AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/GettyImages-1292478283:Square")
        #expect(model.lineupItems?.first?.sourceContent?.first?.headline == "开遛有一套")
        #expect(model.lineupItems?.first?.sourceContent?.first?.body == "万豪旅享家诚邀全家出动！\n入住套房，宽敞空间，一套享受；\n多重餐饮礼遇，舌尖美味，为旅途充电；\n探索本地奇妙乐趣，享观展活动权益，赋予出行多元体验；\n丰富套餐，为全家出行助力。")
        
        // Cards
        #expect(model.lineupItems?.first?.sourceContent?.first?.content?.first?.cards?.count == 2)
        if case let .banner(firstBannerCard) = model.lineupItems?.first?.sourceContent?.first?.content?.first?.cards?.first {
            #expect(firstBannerCard.image?.absoluteString == AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/dm-static-renditions/wi/apec/hws/c/cxrwi/en_us/photo/limited/assets/wi-cxrwi-cxrwi-family-activit42635-38449-classic-hor.jpg")
            #expect(firstBannerCard.headline == "套房连住两晚享八折")
            #expect(firstBannerCard.body == "享更大空间，更多优惠")
            #expect(firstBannerCard.label == "精选套餐")
            #expect(firstBannerCard.destination?.absoluteString == "marriottcn://mobile?fid=SR&m=NNGMC,NNGBR,KWLSI&altsearch=true")
            #expect(firstBannerCard.tracking?.analyticsName == "DemandGenSuite")
            #expect(firstBannerCard.tracking?.analyticsCategory == "shopping")
            #expect(firstBannerCard.tracking?.metaTags == "CN-DemandGenSuite")
        } else {
            fatalError()
        }
        if case let .banner(secondBannerCard) = model.lineupItems?.first?.sourceContent?.first?.content?.first?.cards?.last {
            #expect(secondBannerCard.image?.absoluteString == AppContentConfigManager.shared.configuration.cacheHost + "/content/dam/marriott-renditions/SYXDB/syxdb-dining-0029-hor-clsc.jpg")
            #expect(secondBannerCard.headline == "儿童入住免费用餐")
            #expect(secondBannerCard.body == "12岁以下儿童入住可免费享用儿童套餐")
            #expect(secondBannerCard.label == nil)
            #expect(secondBannerCard.destination?.absoluteString == "marriottcn://mobile?fid=mbo&oid=off-118335")
            #expect(secondBannerCard.tracking?.analyticsName == "DemandGenKid")
            #expect(secondBannerCard.tracking?.analyticsCategory == "shopping")
            #expect(secondBannerCard.tracking?.metaTags == "CN-DemandGenKid")
        } else {
            fatalError()
        }
        
        if case let .grid(firstGridCard) = model.lineupItems?.first?.sourceContent?.first?.content?.last?.cards?.first {
            #expect(firstGridCard.image?.absoluteString == AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/pdt-Qingdao-Destination-441762734542592:Square")
            #expect(firstGridCard.headline == "青岛")
            #expect(firstGridCard.destination?.absoluteString == "marriottcn://mobile?fid=SR&m=TAOMD,TAODM,TAOQF,TAOWI,TAOMC,TAOWQ,TNAJS,TNASR,TNASI")
            #expect(firstGridCard.tracking?.analyticsName == "QingdaoHomeDestination0925")
            #expect(firstGridCard.tracking?.analyticsCategory == "booking")
            #expect(firstGridCard.tracking?.metaTags == "CN-QingdaoHomeDestination0925")
        } else {
            fatalError()
        }
        if case let .grid(secondGridCard) = model.lineupItems?.first?.sourceContent?.first?.content?.last?.cards?.last {
            #expect(secondGridCard.image?.absoluteString == AppContentConfigManager.shared.configuration.cacheHost + "/is/image/marriotts7prod/-wuhov-wuhan-yellow-crane-tower-22563:Square")
            #expect(secondGridCard.headline == "武汉")
            #expect(secondGridCard.destination?.absoluteString == "marriottcn://mobile?fid=SR&m=WUHWS,WUHWI,WUHHK,WUHBR,WUHOV,WUHFP,WUHWW,WUHMW")
            #expect(secondGridCard.tracking?.analyticsName == "WuhanHomeDestination0925")
            #expect(secondGridCard.tracking?.analyticsCategory == "booking")
            #expect(secondGridCard.tracking?.metaTags == "CN-WuhanHomeDestination0925")
        } else {
            fatalError()
        }
        
        // Content
        #expect(model.lineupItems?.first?.sourceContent?.first?.content?.first?.type == .bannerCard)
        #expect(model.lineupItems?.first?.sourceContent?.first?.content?.first?.sectionName == "精选套餐")
        #expect(model.lineupItems?.first?.sourceContent?.first?.content?.last?.type == .gridCard)
        #expect(model.lineupItems?.first?.sourceContent?.first?.content?.last?.sectionName == "灵感目的地")
        
        #expect(model.lineupItems?.first?.sourceContent?.first?.termsAndConditions?.first?.headline == "阅读活动条款")
        #expect(model.lineupItems?.first?.sourceContent?.first?.termsAndConditions?.first?.destination?.absoluteString == "https://www.marriott.com.cn/marriott-brands/portfolio/playfulgetaway.mi")
        #expect(model.lineupItems?.first?.sourceContent?.first?.termsAndConditions?.last?.headline == "")
        #expect(model.lineupItems?.first?.sourceContent?.first?.termsAndConditions?.last?.destination?.absoluteString == nil)
        #expect(model.lineupItems?.first?.sourceContent?.first?.callToAction?.copy == "立即查看")
        #expect(model.lineupItems?.first?.sourceContent?.first?.callToAction?.destination?.absoluteString == "marriottcn://mobile?fid=SR&ct=Shanghai")
        #expect(model.lineupItems?.first?.sourceContent?.first?.offerExpirationDate?.timeIntervalSince1970 == 1759247940.0)
    }
}

extension NativeCampainPageModelTest {
    
    static let json =
"""
{
    "lineupItems": [
        {
            "source": [
                "InlineMarketingContent"
            ],
            "sourceContent": [
                {
                    "ncpid": "DME4612",
                    "tracking": {
                        "analyticsName": "Membersday0925",
                        "analyticsCategory": "loyalty",
                        "metaTags": "CN-Membersday0925",
                    },
                    "heroBanner": [
                        {
                            "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/pdt-Destination-Marketing-HN-262390919355145:Square"
                        },
                        {
                            "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/jw-shamj-family-by-jw-floor-38529:Square"
                        },
                        {
                            "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/pdt-MCD-CAMPAIGN-MSB-565128185121222:Square"
                        },
                        {
                            "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/GettyImages-1292478283:Square"
                        }
                    ],
                    "headline": "开遛有一套",
                    "body": "万豪旅享家诚邀全家出动！\\n入住套房，宽敞空间，一套享受；\\n多重餐饮礼遇，舌尖美味，为旅途充电；\\n探索本地奇妙乐趣，享观展活动权益，赋予出行多元体验；\\n丰富套餐，为全家出行助力。",
                    "content": [
                        {
                            "type": "bannerCard",
                            "sectionName": "精选套餐",
                            "cards": [
                                {
                                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/content/dam/marriott-renditions/dm-static-renditions/wi/apec/hws/c/cxrwi/en_us/photo/limited/assets/wi-cxrwi-cxrwi-family-activit42635-38449-classic-hor.jpg",
                                    "headline": "套房连住两晚享八折",
                                    "body": "享更大空间，更多优惠",
                                    "label": "精选套餐",
                                    "destination": "marriottcn://mobile?fid=SR&m=NNGMC,NNGBR,KWLSI&altsearch=true",
                                    "tracking": {
                                        "analyticsName": "DemandGenSuite",
                                        "analyticsCategory": "shopping",
                                        "metaTags": "CN-DemandGenSuite",
                                    }
                                },
                                {
                                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/content/dam/marriott-renditions/SYXDB/syxdb-dining-0029-hor-clsc.jpg",
                                    "headline": "儿童入住免费用餐",
                                    "body": "12岁以下儿童入住可免费享用儿童套餐",
                                    "label": "",
                                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118335",
                                    "tracking": {
                                        "analyticsName": "DemandGenKid",
                                        "analyticsCategory": "shopping",
                                        "metaTags": "CN-DemandGenKid",
                                    }
                                }
                            ]
                        },
                        {
                            "type": "gridCard",
                            "sectionName": "灵感目的地",
                            "cards": [
                                {
                                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/pdt-Qingdao-Destination-441762734542592:Square",
                                    "headline": "青岛",
                                    "destination": "marriottcn://mobile?fid=SR&m=TAOMD,TAODM,TAOQF,TAOWI,TAOMC,TAOWQ,TNAJS,TNASR,TNASI",
                                    "tracking": {
                                        "analyticsName": "QingdaoHomeDestination0925",
                                        "analyticsCategory": "booking",
                                        "metaTags": "CN-QingdaoHomeDestination0925",
                                    }
                                },
                                {
                                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/-wuhov-wuhan-yellow-crane-tower-22563:Square",
                                    "headline": "武汉",
                                    "destination": "marriottcn://mobile?fid=SR&m=WUHWS,WUHWI,WUHHK,WUHBR,WUHOV,WUHFP,WUHWW,WUHMW",
                                    "tracking": {
                                        "analyticsName": "WuhanHomeDestination0925",
                                        "analyticsCategory": "booking",
                                        "metaTags": "CN-WuhanHomeDestination0925",
                                    }
                                }
                            ]
                        }
                    ],
                    "termsAndConditions": [
                        {
                            "headline": "阅读活动条款",
                            "destination": "https://www.marriott.com.cn/marriott-brands/portfolio/playfulgetaway.mi"
                        },
                        {
                            "headline": "",
                            "destination": ""
                        }
                    ],
                    "callToAction": {
                        "copy": "立即查看",
                        "destination": "marriottcn://mobile?fid=SR&ct=Shanghai"
                    },
                    "offerExpirationDate": "2025-09-30T11:59:00-04:00"
                }
            ]
        }
    ]
}
"""
}
