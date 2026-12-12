//
//  DiscoverTravelInsModelTest.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/9/16.
//

import Testing
@testable import MarriottDiscover
import Foundation
import MBoxes

@Suite("DiscoverTravelInsModelTest")
struct DiscoverTravelInsModelTest {
    
    @Test("decode")
    func decode() throws {
        let model: ContentBaseModel<DiscoverTravelInsModel> = try JSONDecoder.decode(from: Self.json)
        #expect(model.lineupItems?.count == 1)
        #expect(model.lineupItems?.first?.source?.first == "InlineMarketingContent")
        let contents = model.lineupItems?.first?.sourceContent?.first?.content
        
        if case let .vertical(verticalModelFirst) = contents?[safe: 0] {
            #expect(verticalModelFirst.tracking?.analyticsName == "summer_promo_2025")
            #expect(verticalModelFirst.tracking?.analyticsCategory == "marketing_promo")
            #expect(verticalModelFirst.tracking?.metaTags == "summer, promotion, limited time")
            #expect(verticalModelFirst.layoutHint == .vertical)
            #expect(verticalModelFirst.postDate?.timeIntervalSince1970 == 1738252740.0)
            #expect(verticalModelFirst.expirationDate?.timeIntervalSince1970 == 1751299140.0)
            #expect(verticalModelFirst.tag == "限时促销")
            #expect(verticalModelFirst.image?.absoluteString == "https://example.com/images/summer-promo.jpg")
            #expect(verticalModelFirst.title == "夏季特惠 - 提前预订享7折")
            #expect(verticalModelFirst.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118330")
        } else {
            fatalError()
        }
        
        if case let .vertical(verticalModelSecond) = contents?[safe: 1] {
            #expect(verticalModelSecond.tracking?.analyticsName == "member_exclusive")
            #expect(verticalModelSecond.tracking?.analyticsCategory == "member_benefits")
            #expect(verticalModelSecond.tracking?.metaTags == "member, exclusive, offer")
            #expect(verticalModelSecond.layoutHint == .vertical)
            #expect(verticalModelSecond.postDate?.timeIntervalSince1970 == 1738252740.0)
            #expect(verticalModelSecond.expirationDate?.timeIntervalSince1970 == 1751299140.0)
            #expect(verticalModelSecond.tag == "限时促销")
            #expect(verticalModelSecond.image?.absoluteString == "https://example.com/images/member-exclusive.jpg")
            #expect(verticalModelSecond.title == "会员专享 - 免费升级房型")
            #expect(verticalModelSecond.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118331")
        } else {
            fatalError()
        }
        
        if case let .layered(layeredModelFirst) = contents?[safe: 2] {
            #expect(layeredModelFirst.tracking?.analyticsName == "weekend_getaway")
            #expect(layeredModelFirst.tracking?.analyticsCategory == "package_deal")
            #expect(layeredModelFirst.tracking?.metaTags == "weekend, package, getaway")
            #expect(layeredModelFirst.layoutHint == .layered)
            #expect(layeredModelFirst.postDate?.timeIntervalSince1970 == 1738252740.0)
            #expect(layeredModelFirst.expirationDate?.timeIntervalSince1970 == 1751299140.0)
            #expect(layeredModelFirst.tag == "限时促销")
            #expect(layeredModelFirst.image?.absoluteString == "https://example.com/images/weekend-getaway.jpg")
            #expect(layeredModelFirst.title == "周末逍遥游套餐")
            #expect(layeredModelFirst.subTitle == "包含双早+延迟退房")
            #expect(layeredModelFirst.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118332")
        } else {
            fatalError()
        }
        
        if case let .square(squareModelFirst) = contents?[safe: 3] {
            #expect(squareModelFirst.tracking?.analyticsName == "business_travel")
            #expect(squareModelFirst.tracking?.analyticsCategory == "corporate_offer")
            #expect(squareModelFirst.tracking?.metaTags == "business, corporate, travel")
            #expect(squareModelFirst.layoutHint == .square)
            #expect(squareModelFirst.postDate?.timeIntervalSince1970 == 1738252740.0)
            #expect(squareModelFirst.expirationDate?.timeIntervalSince1970 == 1751299140.0)
            #expect(squareModelFirst.image?.absoluteString == "https://example.com/images/business-travel.jpg")
            #expect(squareModelFirst.title == "商务差旅解决方案")
            #expect(squareModelFirst.subTitle == "专为企业客户定制")
            #expect(squareModelFirst.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118333")
        } else {
            fatalError()
        }
        
        if case let .layered(layeredModelSecond) = contents?[safe: 4] {
            #expect(layeredModelSecond.tracking?.analyticsName == "family_vacation")
            #expect(layeredModelSecond.tracking?.analyticsCategory == "family_package")
            #expect(layeredModelSecond.tracking?.metaTags == "family, vacation, kids")
            #expect(layeredModelSecond.layoutHint == .layered)
            #expect(layeredModelSecond.postDate?.timeIntervalSince1970 == 1738252740.0)
            #expect(layeredModelSecond.expirationDate?.timeIntervalSince1970 == 1751299140.0)
            #expect(layeredModelSecond.tag == "限时促销")
            #expect(layeredModelSecond.image?.absoluteString == "https://example.com/images/family-vacation.jpg")
            #expect(layeredModelSecond.title == "家庭欢乐假期")
            #expect(layeredModelSecond.subTitle == "儿童吃住免费")
            #expect(layeredModelSecond.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118334")
        } else {
            fatalError()
        }
        
        if case let .square(squareModelSecond) = contents?[safe: 5] {
            #expect(squareModelSecond.tracking?.analyticsName == "luxury_resorts")
            #expect(squareModelSecond.tracking?.analyticsCategory == "luxury_collection")
            #expect(squareModelSecond.tracking?.metaTags == "luxury, resort, collection")
            #expect(squareModelSecond.layoutHint == .square)
            #expect(squareModelSecond.postDate?.timeIntervalSince1970 == 1738252740.0)
            #expect(squareModelSecond.expirationDate?.timeIntervalSince1970 == 1751299140.0)
            #expect(squareModelSecond.image?.absoluteString == "https://example.com/images/luxury-resort.jpg")
            #expect(squareModelSecond.title == "奢华度假村系列")
            #expect(squareModelSecond.subTitle == "探索顶级度假体验")
            #expect(squareModelSecond.destination?.absoluteString == "marriott-cn://mobile?fid=mbo&oid=off-118335")
        } else {
            fatalError()
        }
    }
}

extension DiscoverTravelInsModelTest {
    
    static let json = """
{
    "lineupItems": [
        {
            "source": [
                "InlineMarketingContent"
            ],
            "sourceContent": [
                {
                    "content": [
                        {
                            "tracking": {
                                "analyticsName": "summer_promo_2025",
                                "analyticsCategory": "marketing_promo",
                                "metaTags": "summer, promotion, limited time"
                            },
                            "layoutHint": "vertical",
                            "postDate": "2025-01-30T11:59:00-04:00",
                            "expirationDate": "2025-06-30T11:59:00-04:00",
                            "tag": "限时促销",
                            "image": "https://example.com/images/summer-promo.jpg",
                            "title": "夏季特惠 - 提前预订享7折",
                            "destination": "marriott-cn://mobile?fid=mbo&oid=off-118330"
                        },
                        {
                            "tracking": {
                                "analyticsName": "member_exclusive",
                                "analyticsCategory": "member_benefits",
                                "metaTags": "member, exclusive, offer"
                            },
                            "layoutHint": "vertical",
                            "postDate": "2025-01-30T11:59:00-04:00",
                            "expirationDate": "2025-06-30T11:59:00-04:00",
                            "tag": "限时促销",
                            "image": "https://example.com/images/member-exclusive.jpg",
                            "title": "会员专享 - 免费升级房型",
                            "destination": "marriott-cn://mobile?fid=mbo&oid=off-118331"
                        },
                        {
                            "tracking": {
                                "analyticsName": "weekend_getaway",
                                "analyticsCategory": "package_deal",
                                "metaTags": "weekend, package, getaway"
                            },
                            "layoutHint": "layered",
                            "postDate": "2025-01-30T11:59:00-04:00",
                            "expirationDate": "2025-06-30T11:59:00-04:00",
                            "tag": "限时促销",
                            "image": "https://example.com/images/weekend-getaway.jpg",
                            "title": "周末逍遥游套餐",
                            "subTitle": "包含双早+延迟退房",
                            "destination": "marriott-cn://mobile?fid=mbo&oid=off-118332"
                        },
                        {
                            "tracking": {
                                "analyticsName": "business_travel",
                                "analyticsCategory": "corporate_offer",
                                "metaTags": "business, corporate, travel"
                            },
                            "layoutHint": "square",
                            "postDate": "2025-01-30T11:59:00-04:00",
                            "expirationDate": "2025-06-30T11:59:00-04:00",
                            "image": "https://example.com/images/business-travel.jpg",
                            "title": "商务差旅解决方案",
                            "subTitle": "专为企业客户定制",
                            "destination": "marriott-cn://mobile?fid=mbo&oid=off-118333"
                        },
                        {
                            "tracking": {
                                "analyticsName": "family_vacation",
                                "analyticsCategory": "family_package",
                                "metaTags": "family, vacation, kids"
                            },
                            "layoutHint": "layered",
                            "postDate": "2025-01-30T11:59:00-04:00",
                            "expirationDate": "2025-06-30T11:59:00-04:00",
                            "tag": "限时促销",
                            "image": "https://example.com/images/family-vacation.jpg",
                            "title": "家庭欢乐假期",
                            "subTitle": "儿童吃住免费",
                            "destination": "marriott-cn://mobile?fid=mbo&oid=off-118334"
                        },
                        {
                            "tracking": {
                                "analyticsName": "luxury_resorts",
                                "analyticsCategory": "luxury_collection",
                                "metaTags": "luxury, resort, collection"
                            },
                            "layoutHint": "square",
                            "postDate": "2025-01-30T11:59:00-04:00",
                            "expirationDate": "2025-06-30T11:59:00-04:00",
                            "image": "https://example.com/images/luxury-resort.jpg",
                            "title": "奢华度假村系列",
                            "subTitle": "探索顶级度假体验",
                            "destination": "marriott-cn://mobile?fid=mbo&oid=off-118335"
                        }
                    ]
                }
            ]
        }
    ]
}
"""
}
