//
//  InspirationViewModelTests.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/22.
//

import Testing
import Common
import Foundation
import MBoxes
@testable import MarriottDiscover


@Suite("InspirationViewModelTests")
@MainActor struct InspirationViewModelTests {
    let contentService = MockContentService()
    let dateFormatter: ISO8601DateFormatter = ISO8601DateFormatter()
    
    @Test func `test daily poster match case`() async {
        let `2022-12-02` = dateFormatter.date(from: "2022-12-02T18:13:00+08:00")!
        contentService.discoverModel = {
            DiscoverModel(
                destination: nil,
                travelIns: nil
            )
        }
        contentService.dailyPosters = {
            [
                DiscoverDailyPosterModel(
                    tracking: nil,
                    dayOfMonth: 2,
                    mashaCode: nil,
                    brandCode: "SZ",
                    description: "",
                    image: nil,
                    hotelName: "上海外滩瑞吉酒店",
                    destination: nil,
                    aiContent: nil
                ),
                DiscoverDailyPosterModel(
                    tracking: nil,
                    dayOfMonth: 4,
                    mashaCode: nil,
                    brandCode: "AK",
                    description: "",
                    image: nil,
                    hotelName: "上海外滩瑞吉酒店",
                    destination: nil,
                    aiContent: nil
                )
            ]
        }
        
        let userDefaults = UserDefaults(suiteName: UUID().uuidString)!
        let viewModel = InspirationViewModel(
            customerId: "testid",
            date: `2022-12-02`,
            contentService: contentService,
            userDefaults: userDefaults
        )
        
        await viewModel.fetch()
        
        #expect(viewModel.dailyPoster.brandCode == "SZ")
        
        #expect(viewModel.dailyPosterTitle == .Discover.retriveDailyInspiration)
        #expect(viewModel.dailyPosterIcon == .system(type: .arrow_drop_down))
        
        viewModel.dailyPosterViewModel.recordPresentation(date: `2022-12-02`)
        
        #expect(viewModel.dailyPosterTitle == .Discover.checkoutDailyInspiration)
        #expect(viewModel.dailyPosterIcon == .system(type: .check))
    }
    
    @Test func `test expired travel ins item should be filtered`() async {
        let `2025-09-25` = dateFormatter.date(from: "2025-09-25T18:13:00+08:00")!
        let travelInsContent = """
            [
                {
                    "layoutHint": "vertical",
                    "postDate": "2025-01-30T11:59:00+08:00",
                    "expirationDate": "2025-09-30T18:13:00+08:00",
                    "tag": "限时促销",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/md-szxmd-latitude-22-23686:Square",
                    "title": "夏季特惠 - 提前预订享7折",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118330"
                },
                {
                    "layoutHint": "vertical",
                    "postDate": "2025-01-30T11:59:00+08:00",
                    "expirationDate": "2025-09-21T18:13:00+08:00",
                    "tag": "限时促销",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/syxbr-lobby-0065:Square",
                    "title": "会员专享 - 免费升级房型",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118331"
                },
                {
                    "layoutHint": "layered",
                    "postDate": "2025-01-30T11:59:00+08:00",
                    "expirationDate": "2025-09-27T18:13:00+08:00",
                    "tag": "限时促销",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/cy-fuocy-5-fuocy-lobby-lounge:Square",
                    "title": "周末逍遥游套餐",
                    "subTitle": "包含双早+延迟退房",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118332"
                },
                {
                    "layoutHint": "square",
                    "postDate": "2025-03-30T11:59:00+08:00",
                    "expirationDate": "2025-10-21T18:13:00+08:00",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/pdt-Destination-Marketing-CD-772707261931947:Square",
                    "title": "商务差旅解决方案",
                    "subTitle": "专为企业客户定制",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118333"
                },
                {
                    "layoutHint": "layered",
                    "postDate": "2025-01-30T11:59:00+08:00",
                    "expirationDate": "2025-09-26T18:13:00+08:00",
                    "tag": "限时促销",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/szxwt-exterior-6366:Square",
                    "title": "家庭欢乐假期",
                    "subTitle": "儿童吃住免费",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118334"
                },
                {
                    "layoutHint": "square",
                    "postDate": "2025-01-30T11:59:00+08:00",
                    "expirationDate": "2025-09-26T18:13:00+08:00",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/jw-sinjw-premier-marina-view-room-king:Square",
                    "title": "奢华度假村系列",
                    "subTitle": "探索顶级度假体验",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118335"
                }
            ]
            """
        
        contentService.discoverModel = {
            DiscoverModel(
                destination: nil,
                travelIns: DiscoverTravelInsModel(
                    content: try! JSONDecoder.decode(from: travelInsContent) as [DiscoverTravelInsModel.Content]
                )
            )
        }
        contentService.dailyPosters = { [] }
        
        let viewModel = InspirationViewModel(
            date: `2025-09-25`,
            contentService: contentService
        )
        
        await viewModel.fetch()
        
        #expect(viewModel.topTravelInsSection.count == 4)
        #expect(String(viewModel.topTravelInsSection[3].viewNumberString!.suffix(5)) == ",000+")
        #expect(viewModel.bottomTravelInsSection.count == 1)
    }
    
    @Test func `test newest post date updating logic`() async {
        contentService.discoverModel = { DiscoverModel(destination: nil, travelIns: nil) }
        
        let newestTravelInsPostDateKey = InspirationViewModel.NewestTravelInsPostDateKey
        let userDefaults = UserDefaults(suiteName: UUID().uuidString)!
        
        let `2025-09-25` = dateFormatter.date(from: "2025-09-25T18:13:00+08:00")!
        userDefaults.setValue(`2025-09-25`, forKey: newestTravelInsPostDateKey)
        
        let viewModel = InspirationViewModel(
            date: dateFormatter.date(from: "2025-09-26T18:13:00+08:00")!,
            contentService: contentService,
            userDefaults: userDefaults
        )
        
        #expect(viewModel.isNewContentWithDate(dateFormatter.date(from: "2025-09-20T18:13:00+08:00")!) == false)
        #expect(viewModel.isNewContentWithDate(dateFormatter.date(from: "2025-09-27T18:13:00+08:00")!) == true)
        #expect(viewModel.isNewContentWithDate(dateFormatter.date(from: "2025-09-26T20:59:00+08:00")!) == true)
        #expect(viewModel.isNewContentWithDate(dateFormatter.date(from: "2025-09-25T18:14:00+08:00")!) == true)
    }
    
    @Test func `test expired destinations should not be rendered`() async {
        let destinationContent = """
            {
                "expirationDate": "2025-09-23T11:59:00+08:00",
                "content": [
                    {
                        "layoutHint": "gridFour",
                        "title": "All visitor 热门度假目的地",
                        "content": [
                            {
                                "title": "三亚亚龙湾",
                                "subTitle": "阳光沙滩与奢华度假村",
                                "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/xr-mlexr-family-fun-sandbank-20683:Square",
                                "destination": "marriott-cn://mobile?fid=mbo&oid=off-118331"
                            }
                        ]
                    }
                ]
            }
    """
        contentService.discoverModel = {
            DiscoverModel(
                destination: try! JSONDecoder.decode(from: destinationContent) as DiscoverDestinationModel,
                travelIns: nil
            )
        }
        contentService.dailyPosters = { [] }
        
        let viewModel = InspirationViewModel(
            date: dateFormatter.date(from: "2025-09-24T11:59:00+08:00")!,
            contentService: contentService
        )
        
        await viewModel.fetch()
        
        #expect(viewModel.destinations.count == 4)
    }
    
    @Test func `test valid destinations should be rendered`() async {
        let destinationContent = """
            {
                "expirationDate": "2025-09-25T11:59:00+08:00",
                "content": [
                    {
                        "layoutHint": "gridFour",
                        "title": "All visitor 热门度假目的地",
                        "content": [
                            {
                                "title": "三亚亚龙湾",
                                "subTitle": "阳光沙滩与奢华度假村",
                                "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/xr-mlexr-family-fun-sandbank-20683:Square",
                                "destination": "marriott-cn://mobile?fid=mbo&oid=off-118331"
                            }
                        ]
                    }
                ]
            }
    """
        contentService.discoverModel = {
            DiscoverModel(
                destination: try! JSONDecoder.decode(from: destinationContent) as DiscoverDestinationModel,
                travelIns: nil
            )
        }
        contentService.dailyPosters = { [] }
        
        let viewModel = InspirationViewModel(
            date: dateFormatter.date(from: "2025-09-24T11:59:00+08:00")!,
            contentService: contentService
        )
        
        await viewModel.fetch()
        
        #expect(viewModel.destinations.count == 1)
    }
    
    @Test func `test new label should be cleared`() async {
        contentService.discoverModel = {
            DiscoverModel(
                destination: nil,
                travelIns: nil
            )
        }
        contentService.dailyPosters = { [] }
        
        let viewModel = InspirationViewModel(
            contentService: contentService
        )
        
        let itemJson = """
        {
            "layoutHint": "vertical",
            "postDate": "2025-01-30T11:59:00+08:00",
            "expirationDate": "2025-09-30T18:13:00+08:00",
            "tag": "限时促销",
            "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/md-szxmd-latitude-22-23686:Square",
            "title": "夏季特惠 - 提前预订享7折",
            "destination": "marriottcn://mobile?fid=mbo&oid=off-118330"
        }
        """
        
        let content: DiscoverTravelInsModel.Content = try! JSONDecoder.decode(from: itemJson)
        
        await MainActor.run {
            viewModel.topTravelInsSection = [
                InspirationViewModel.TravelInsItemModel(
                    content: content,
                    viewNumberString: nil,
                    isNew: true
                ),
                InspirationViewModel.TravelInsItemModel(
                    content: content,
                    viewNumberString: nil,
                    isNew: true
                )
            ]
            
            viewModel.bottomTravelInsSection = [
                InspirationViewModel.TravelInsItemModel(
                    content: content,
                    viewNumberString: nil,
                    isNew: true
                )
            ]
        }
        
        viewModel.resetNewLabels()
        
        #expect(viewModel.topTravelInsSection.allSatisfy { $0.isNew == false })
        #expect(viewModel.bottomTravelInsSection.allSatisfy { $0.isNew == false })
    }
    
    @Test func `test square content should not be considered as new`() async {
        let `2025-09-25` = dateFormatter.date(from: "2025-09-25T18:13:00+08:00")!
        let travelInsContent = """
            [
                {
                    "layoutHint": "vertical",
                    "postDate": "2025-09-26T18:13:00+08:00",
                    "expirationDate": "2025-10-15T18:13:00+08:00",
                    "tag": "限时促销",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/syxbr-lobby-0065:Square",
                    "title": "会员专享 - 免费升级房型",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118331"
                },
                {
                    "layoutHint": "layered",        
                    "postDate": "2025-09-26T18:13:00+08:00",
                    "expirationDate": "2025-10-15T18:13:00+08:00",
                    "tag": "限时促销",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/cy-fuocy-5-fuocy-lobby-lounge:Square",
                    "title": "周末逍遥游套餐",
                    "subTitle": "包含双早+延迟退房",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118332"
                },
                {
                    "layoutHint": "square",
                    "postDate": "2025-09-26T18:13:00+08:00",
                    "expirationDate": "2025-10-15T18:13:00+08:00",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/pdt-Destination-Marketing-CD-772707261931947:Square",
                    "title": "商务差旅解决方案",
                    "subTitle": "专为企业客户定制",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118333"
                },
                {
                    "layoutHint": "square",
                    "postDate": "2025-09-26T18:13:00+08:00",
                    "expirationDate": "2025-10-15T18:13:00+08:00",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/pdt-Destination-Marketing-CD-772707261931947:Square",
                    "title": "商务差旅解决方案",
                    "subTitle": "专为企业客户定制",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118333"
                }
            ]
            """
        
        contentService.discoverModel = {
            DiscoverModel(
                destination: nil,
                travelIns: DiscoverTravelInsModel(
                    content: try! JSONDecoder.decode(from: travelInsContent) as [DiscoverTravelInsModel.Content]
                )
            )
        }
        contentService.dailyPosters = { [] }
        
        let viewModel = InspirationViewModel(
            customerId: "testid",
            date: `2025-09-25`,
            contentService: contentService,
            userDefaults: UserDefaults(suiteName: UUID().uuidString)!
        )
        
        await viewModel.fetch()
        
        #expect(viewModel.topTravelInsSection.count == 4)
        #expect(viewModel.topTravelInsSection[0].isNew)
        #expect(viewModel.topTravelInsSection[1].isNew)
        #expect(viewModel.topTravelInsSection[2].isNew == false)
        #expect(viewModel.topTravelInsSection[3].isNew == false)
    }
    
    @Test func `test newestTravelInsPostDateKey is related to customerId`() async {
        let viewModel = InspirationViewModel(
            customerId: "any-customer-id"
        )
        
        let newestTravelInsPostDateKey = viewModel.newestTravelInsPostDateKey
        #expect(newestTravelInsPostDateKey == "NewestTravelInsPostDateKey:any-customer-id")
    }
    
    @Test func `test future date should not be stored`() async {
        let `2025-09-26` = dateFormatter.date(from: "2025-09-26T18:13:00+08:00")!
        let travelInsContent = """
            [
                {
                    "layoutHint": "layered",        
                    "postDate": "2025-09-25T18:13:00+08:00",
                    "expirationDate": "2025-10-15T18:13:00+08:00",
                    "tag": "限时促销",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/cy-fuocy-5-fuocy-lobby-lounge:Square",
                    "title": "周末逍遥游套餐",
                    "subTitle": "包含双早+延迟退房",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118332"
                },
                {
                    "layoutHint": "square",
                    "postDate": "2026-09-27T18:13:00+08:00",
                    "expirationDate": "2025-10-15T18:13:00+08:00",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/pdt-Destination-Marketing-CD-772707261931947:Square",
                    "title": "商务差旅解决方案",
                    "subTitle": "专为企业客户定制",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118333"
                },
                {
                    "layoutHint": "layered",        
                    "postDate": "2025-09-25T18:13:00+08:00",
                    "expirationDate": "2025-10-15T18:13:00+08:00",
                    "tag": "限时促销",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/cy-fuocy-5-fuocy-lobby-lounge:Square",
                    "title": "周末逍遥游套餐",
                    "subTitle": "包含双早+延迟退房",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118332"
                },
                {
                    "layoutHint": "square",
                    "postDate": "2026-09-27T18:13:00+08:00",
                    "expirationDate": "2025-10-15T18:13:00+08:00",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/pdt-Destination-Marketing-CD-772707261931947:Square",
                    "title": "商务差旅解决方案",
                    "subTitle": "专为企业客户定制",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118333"
                }
            ]
            """
        
        contentService.discoverModel = {
            DiscoverModel(
                destination: nil,
                travelIns: DiscoverTravelInsModel(
                    content: try! JSONDecoder.decode(from: travelInsContent) as [DiscoverTravelInsModel.Content]
                )
            )
        }
        contentService.dailyPosters = { [] }
        
        let userDefaults = UserDefaults(suiteName: UUID().uuidString)!
        let viewModel = InspirationViewModel(
            customerId: "testid",
            date: `2025-09-26`,
            contentService: contentService,
            userDefaults: userDefaults
        )
        
        await viewModel.fetch()
        
        let savedDateBeforeResetingLabels = userDefaults.value(forKey: viewModel.newestTravelInsPostDateKey) as? Date
        #expect(savedDateBeforeResetingLabels == nil)
        
        viewModel.resetNewLabels()
        let savedDateAfterResetingLabels = userDefaults.value(forKey: viewModel.newestTravelInsPostDateKey) as? Date
        #expect(savedDateAfterResetingLabels == dateFormatter.date(from: "2025-09-25T18:13:00+08:00")!)
    }
    
    @Test func `test travel ins should use fallback content when response from mbox is less than 4`() async {
        let `2025-09-26` = dateFormatter.date(from: "2025-09-26T18:13:00+08:00")!
        let travelInsContent = """
            [
                {
                    "layoutHint": "layered",        
                    "postDate": "2025-09-25T18:13:00+08:00",
                    "expirationDate": "2025-10-15T18:13:00+08:00",
                    "tag": "限时促销",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/cy-fuocy-5-fuocy-lobby-lounge:Square",
                    "title": "周末逍遥游套餐",
                    "subTitle": "包含双早+延迟退房",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118332"
                },
                {
                    "layoutHint": "square",
                    "postDate": "2026-09-27T18:13:00+08:00",
                    "expirationDate": "2025-10-15T18:13:00+08:00",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/pdt-Destination-Marketing-CD-772707261931947:Square",
                    "title": "商务差旅解决方案",
                    "subTitle": "专为企业客户定制",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118333"
                },
                {
                    "layoutHint": "layered",        
                    "postDate": "2025-09-25T18:13:00+08:00",
                    "expirationDate": "2025-10-15T18:13:00+08:00",
                    "tag": "限时促销",
                    "image": "\(AppContentConfigManager.shared.configuration.cacheHost)/is/image/marriotts7prod/cy-fuocy-5-fuocy-lobby-lounge:Square",
                    "title": "周末逍遥游套餐",
                    "subTitle": "包含双早+延迟退房",
                    "destination": "marriottcn://mobile?fid=mbo&oid=off-118332"
                }
            ]
            """
        
        contentService.discoverModel = {
            DiscoverModel(
                destination: nil,
                travelIns: DiscoverTravelInsModel(
                    content: try! JSONDecoder.decode(from: travelInsContent) as [DiscoverTravelInsModel.Content]
                )
            )
        }
        contentService.dailyPosters = { [] }
        
        let viewModel = InspirationViewModel(
            customerId: "testid",
            date: `2025-09-26`,
            contentService: contentService
        )
        
        await viewModel.fetch()
        
        #expect(viewModel.topTravelInsSection.count == 4)
        #expect(viewModel.bottomTravelInsSection.isEmpty)
    }
    
    @Test func `test travel ins and destiantions should use fallback content when request failed`() async {
        let `2025-09-26` = dateFormatter.date(from: "2025-09-26T18:13:00+08:00")!
        contentService.discoverModel = { throw NSError(domain: "Failed to request", code: 500) } 
        contentService.dailyPosters = { [] }
        
        let viewModel = InspirationViewModel(
            customerId: "testid",
            date: `2025-09-26`,
            contentService: contentService
        )
        
        await viewModel.fetch()
        
        #expect(viewModel.topTravelInsSection.count == 4)
        #expect(viewModel.bottomTravelInsSection.isEmpty)
        #expect(viewModel.destinations.description == InspirationViewModel.fallbackDestinations().content?.description)
    }
}
