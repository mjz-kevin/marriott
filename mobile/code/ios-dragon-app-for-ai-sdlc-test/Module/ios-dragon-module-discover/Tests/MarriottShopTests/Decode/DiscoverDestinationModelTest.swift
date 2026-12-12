//
//  DiscoverDestinationModelTest.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/9/15.
//

import Foundation

import Testing
@testable import MarriottDiscover
import Foundation
import MBoxes

@Suite("DiscoverDestinationModelTest")
struct DiscoverDestinationModelTest {
    
    @Test("decode")
    func decode() throws {
        let model: ContentBaseModel<DiscoverDestinationModel> = try JSONDecoder.decode(from: Self.json)
        #expect(model.lineupItems?.count == 1)
        #expect(model.lineupItems?.first?.source?.first == "InlineMarketingContent")
        #expect(model.lineupItems?.first?.sourceContent?.first?.expirationDate?.timeIntervalSince1970 == 1751299140.0)
        
        if case let .gridFour(gridFourItem) = model.lineupItems?.first?.sourceContent?.first?.content?[safe: 0] {
            #expect(gridFourItem.layoutHint == .gridFour)
            #expect(gridFourItem.title == "热门度假目的地")
            #expect(gridFourItem.content[safe: 0]?.tracking?.analyticsName == "sanya_beach_promo")
            #expect(gridFourItem.content[safe: 0]?.tracking?.analyticsCategory == "beach_destinations")
            #expect(gridFourItem.content[safe: 0]?.tracking?.metaTags == "三亚, 海滩, 家庭游")
            #expect(gridFourItem.content[safe: 0]?.title == "三亚亚龙湾")
            #expect(gridFourItem.content[safe: 0]?.subTitle == "阳光沙滩与奢华度假村")
            #expect(gridFourItem.content[safe: 0]?.image?.absoluteString == "https://images.unsplash.com/photo-1544551763-46a013bb70d5")
            #expect(gridFourItem.content[safe: 0]?.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118331")
            
            #expect(gridFourItem.content[safe: 1]?.tracking?.analyticsName == "lijiang_culture_tour")
            #expect(gridFourItem.content[safe: 1]?.tracking?.analyticsCategory == "cultural_destinations")
            #expect(gridFourItem.content[safe: 1]?.tracking?.metaTags == "丽江, 古城, 文化体验")
            #expect(gridFourItem.content[safe: 1]?.title == "丽江古城")
            #expect(gridFourItem.content[safe: 1]?.subTitle == "探索纳西文化与雪山美景")
            #expect(gridFourItem.content[safe: 1]?.image?.absoluteString == "https://images.unsplash.com/photo-1580548250096-5eebd51ad678")
            #expect(gridFourItem.content[safe: 1]?.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118332")
            
            #expect(gridFourItem.content[safe: 2]?.tracking?.analyticsName == "guilin_landscape")
            #expect(gridFourItem.content[safe: 2]?.tracking?.analyticsCategory == "nature_destinations")
            #expect(gridFourItem.content[safe: 2]?.tracking?.metaTags == "桂林, 山水, 摄影")
            #expect(gridFourItem.content[safe: 2]?.title == "桂林山水")
            #expect(gridFourItem.content[safe: 2]?.subTitle == "中国山水画的真实写照")
            #expect(gridFourItem.content[safe: 2]?.image?.absoluteString == "https://images.unsplash.com/photo-1600855242457-7ba592406c4a")
            #expect(gridFourItem.content[safe: 2]?.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118333")
            
            #expect(gridFourItem.content[safe: 3]?.tracking?.analyticsName == "shanghai_city_break")
            #expect(gridFourItem.content[safe: 3]?.tracking?.analyticsCategory == "city_destinations")
            #expect(gridFourItem.content[safe: 3]?.tracking?.metaTags == "上海, 都市, 购物")
            #expect(gridFourItem.content[safe: 3]?.title == "上海外滩")
            #expect(gridFourItem.content[safe: 3]?.subTitle == "现代都市与历史风貌的交融")
            #expect(gridFourItem.content[safe: 3]?.image?.absoluteString == "https://images.unsplash.com/photo-1527281400686-6a5bbe7490d6")
            #expect(gridFourItem.content[safe: 3]?.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118334")
        } else {
            fatalError()
        }
        
        if case let .topWide(topWideItem) = model.lineupItems?.first?.sourceContent?.first?.content?[safe: 1] {
            #expect(topWideItem.layoutHint == .topWide)
            #expect(topWideItem.title == "特色酒店推荐")
            #expect(topWideItem.content[safe: 0]?.tracking?.analyticsName == "banyan_tree_anjl")
            #expect(topWideItem.content[safe: 0]?.tracking?.analyticsCategory == "luxury_hotels")
            #expect(topWideItem.content[safe: 0]?.tracking?.metaTags == "安吉, 悦榕庄, 避暑")
            #expect(topWideItem.content[safe: 0]?.title == "安吉悦榕庄")
            #expect(topWideItem.content[safe: 0]?.subTitle == "隐匿于竹海中的奢华度假体验")
            #expect(topWideItem.content[safe: 0]?.image?.absoluteString == "https://images.unsplash.com/photo-1566073771259-6a8506099945")
            #expect(topWideItem.content[safe: 0]?.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118331")
            
            #expect(topWideItem.content[safe: 1]?.tracking?.analyticsName == "amanfayun_hangzhou")
            #expect(topWideItem.content[safe: 1]?.tracking?.analyticsCategory == "boutique_hotels")
            #expect(topWideItem.content[safe: 1]?.tracking?.metaTags == "杭州, 法云安缦, 禅意")
            #expect(topWideItem.content[safe: 1]?.title == "法云安缦")
            #expect(topWideItem.content[safe: 1]?.subTitle == "灵隐寺旁的禅意栖居之地")
            #expect(topWideItem.content[safe: 1]?.image?.absoluteString == "https://images.unsplash.com/photo-1584132967334-10e028bd69c7")
            #expect(topWideItem.content[safe: 1]?.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118332")
            
            #expect(topWideItem.content[safe: 2]?.tracking?.analyticsName == "stregis_beijing")
            #expect(topWideItem.content[safe: 2]?.tracking?.analyticsCategory == "business_hotels")
            #expect(topWideItem.content[safe: 2]?.tracking?.metaTags == "北京, 瑞吉, 商务")
            #expect(topWideItem.content[safe: 2]?.title == "北京瑞吉酒店")
            #expect(topWideItem.content[safe: 2]?.subTitle == "外交官青睐的奢华下榻之所")
            #expect(topWideItem.content[safe: 2]?.image?.absoluteString == "https://images.unsplash.com/photo-1568084680786-84c0e436cfe7")
            #expect(topWideItem.content[safe: 2]?.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118333")
        } else {
            fatalError()
        }
        
        if case let .rightStack(rightStack) = model.lineupItems?.first?.sourceContent?.first?.content?[safe: 2] {
            #expect(rightStack.layoutHint == .rightStack)
            #expect(rightStack.title == "限时特惠")
            #expect(rightStack.backgroundImage?.absoluteString == "https://images.unsplash.com/photo-1535827841776-54e59c5ab733")
            #expect(rightStack.label == "7折起")
            #expect(rightStack.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118334")
            #expect(rightStack.content[safe: 0]?.tracking?.analyticsName == "summer_flash_sale")
            #expect(rightStack.content[safe: 0]?.tracking?.analyticsCategory == "promotions")
            #expect(rightStack.content[safe: 0]?.tracking?.metaTags == "限时优惠, 夏季促销, 特价")
            #expect(rightStack.content[safe: 0]?.title == "夏季闪购")
            #expect(rightStack.content[safe: 0]?.image?.absoluteString == "https://images.unsplash.com/photo-1551103786-2d9bcacbb91c")
            #expect(rightStack.content[safe: 0]?.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118335")
            
            #expect(rightStack.content[safe: 1]?.tracking?.analyticsName == "family_package")
            #expect(rightStack.content[safe: 1]?.tracking?.analyticsCategory == "packages")
            #expect(rightStack.content[safe: 1]?.tracking?.metaTags == "家庭套餐, 亲子, 优惠")
            #expect(rightStack.content[safe: 1]?.title == "亲子套餐")
            #expect(rightStack.content[safe: 1]?.image?.absoluteString == "https://images.unsplash.com/photo-1571896349842-33c89424de2d")
            #expect(rightStack.content[safe: 1]?.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118334")
        } else {
            fatalError()
        }
    }
}

extension DiscoverDestinationModelTest {
    
    static let json = """
{
    "lineupItems": [
        {
            "source": [
                "InlineMarketingContent"
            ],
            "sourceContent": [
                {
                    "expirationDate": "2025-06-30T11:59:00-04:00",
                    "content": [
                        {
                            "layoutHint": "gridFour",
                            "title": "热门度假目的地",
                            "content": [
                                {
                                    "tracking": {
                                        "analyticsName": "sanya_beach_promo",
                                        "analyticsCategory": "beach_destinations",
                                        "metaTags": "三亚, 海滩, 家庭游"
                                    },
                                    "title": "三亚亚龙湾",
                                    "subTitle": "阳光沙滩与奢华度假村",
                                    "image": "https://images.unsplash.com/photo-1544551763-46a013bb70d5",
                                    "destination": "marriott-cn://mobile?fid=mbo&oid=off-118331"
                                },
                                {
                                    "tracking": {
                                        "analyticsName": "lijiang_culture_tour",
                                        "analyticsCategory": "cultural_destinations",
                                        "metaTags": "丽江, 古城, 文化体验"
                                    },
                                    "title": "丽江古城",
                                    "subTitle": "探索纳西文化与雪山美景",
                                    "image": "https://images.unsplash.com/photo-1580548250096-5eebd51ad678",
                                    "destination": "marriott-cn://mobile?fid=mbo&oid=off-118332"
                                },
                                {
                                    "tracking": {
                                        "analyticsName": "guilin_landscape",
                                        "analyticsCategory": "nature_destinations",
                                        "metaTags": "桂林, 山水, 摄影"
                                    },
                                    "title": "桂林山水",
                                    "subTitle": "中国山水画的真实写照",
                                    "image": "https://images.unsplash.com/photo-1600855242457-7ba592406c4a",
                                    "destination": "marriott-cn://mobile?fid=mbo&oid=off-118333"
                                },
                                {
                                    "tracking": {
                                        "analyticsName": "shanghai_city_break",
                                        "analyticsCategory": "city_destinations",
                                        "metaTags": "上海, 都市, 购物"
                                    },
                                    "title": "上海外滩",
                                    "subTitle": "现代都市与历史风貌的交融",
                                    "image": "https://images.unsplash.com/photo-1527281400686-6a5bbe7490d6",
                                    "destination": "marriott-cn://mobile?fid=mbo&oid=off-118334"
                                }
                            ]
                        },
                        {
                            "layoutHint": "topWide",
                            "title": "特色酒店推荐",
                            "content": [
                                {
                                    "tracking": {
                                        "analyticsName": "banyan_tree_anjl",
                                        "analyticsCategory": "luxury_hotels",
                                        "metaTags": "安吉, 悦榕庄, 避暑"
                                    },
                                    "title": "安吉悦榕庄",
                                    "subTitle": "隐匿于竹海中的奢华度假体验",
                                    "image": "https://images.unsplash.com/photo-1566073771259-6a8506099945",
                                    "destination": "marriott-cn://mobile?fid=mbo&oid=off-118331"
                                },
                                {
                                    "tracking": {
                                        "analyticsName": "amanfayun_hangzhou",
                                        "analyticsCategory": "boutique_hotels",
                                        "metaTags": "杭州, 法云安缦, 禅意"
                                    },
                                    "title": "法云安缦",
                                    "subTitle": "灵隐寺旁的禅意栖居之地",
                                    "image": "https://images.unsplash.com/photo-1584132967334-10e028bd69c7",
                                    "destination": "marriott-cn://mobile?fid=mbo&oid=off-118332"
                                },
                                {
                                    "tracking": {
                                        "analyticsName": "stregis_beijing",
                                        "analyticsCategory": "business_hotels",
                                        "metaTags": "北京, 瑞吉, 商务"
                                    },
                                    "title": "北京瑞吉酒店",
                                    "subTitle": "外交官青睐的奢华下榻之所",
                                    "image": "https://images.unsplash.com/photo-1568084680786-84c0e436cfe7",
                                    "destination": "marriott-cn://mobile?fid=mbo&oid=off-118333"
                                }
                            ]
                        },
                        {
                            "layoutHint": "rightStack",
                            "title": "限时特惠",
                            "backgroundImage": "https://images.unsplash.com/photo-1535827841776-54e59c5ab733",
                            "label": "7折起",
                            "destination": "marriott-cn://mobile?fid=mbo&oid=off-118334",
                            "content": [
                                {
                                    "tracking": {
                                        "analyticsName": "summer_flash_sale",
                                        "analyticsCategory": "promotions",
                                        "metaTags": "限时优惠, 夏季促销, 特价"
                                    },
                                    "title": "夏季闪购",
                                    "image": "https://images.unsplash.com/photo-1551103786-2d9bcacbb91c",
                                    "destination": "marriott-cn://mobile?fid=mbo&oid=off-118335"
                                },
                                {
                                    "tracking": {
                                        "analyticsName": "family_package",
                                        "analyticsCategory": "packages",
                                        "metaTags": "家庭套餐, 亲子, 优惠"
                                    },
                                    "title": "亲子套餐",
                                    "image": "https://images.unsplash.com/photo-1571896349842-33c89424de2d",
                                    "destination": "marriott-cn://mobile?fid=mbo&oid=off-118334"
                                }
                            ]
                        }
                    ]
                }
            ]
        }
    ]
}
"""
}
