//
//  InspirationViewModel+Fallback.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/10/31.
//  

import Foundation
import MBoxes
import Common

extension InspirationViewModel {
    static func fallbackTravelIns() -> [DiscoverTravelInsModel.Content] {
        return [
            DiscoverTravelInsModel.Content.layered(
                DiscoverTravelInsModel.Content.LayeredItem(
                    tracking: Tracking(
                        analyticsName: "GlobalMTPDiscover",
                        analyticsCategory: "loyalty",
                        metaTags: "CN-GlobalMTPDiscover"
                    ),
                    layoutHint: .layered,
                    postDate: nil,
                    expirationDate: .distantFuture,
                    tag: nil,
                    image: URL(string: "bundleimage:///Fallback/fallback_image_pdt-689710224-305853797512067"),
                    title: "搭乘航班，乐享更多礼遇",
                    subTitle: "35+家合作航司",
                    destination: URL(string: "https://travel-partner.marriott.com/zh-cn")
                )
            ),
            DiscoverTravelInsModel.Content.layered(
                DiscoverTravelInsModel.Content.LayeredItem(
                    tracking: Tracking(
                        analyticsName: "MBVFamilyProgramDiscover",
                        analyticsCategory: "booking",
                        metaTags: "CN-MBVFamilyProgramDiscover"
                    ),
                    layoutHint: .layered,
                    postDate: nil,
                    expirationDate: .distantFuture,
                    tag: nil,
                    image: URL(string: "bundleimage:///Fallback/fallback_image_mc-squad-king-34273"),
                    title: "加入豪友团，开启奇妙亲子体验",
                    subTitle: nil,
                    destination: URL(string: "marriottcn://mobile?fid=mbo&oid=OFF-170044")
                )
            ),
            DiscoverTravelInsModel.Content.layered(
                DiscoverTravelInsModel.Content.LayeredItem(
                    tracking: Tracking(
                        analyticsName: "BoutiqueDiscover",
                        analyticsCategory: "shopping",
                        metaTags: "CN-BoutiqueDiscover"
                    ),
                    layoutHint: .layered,
                    postDate: nil,
                    expirationDate: .distantFuture,
                    tag: nil,
                    image: URL(string: "bundleimage:///Fallback/fallback_image_wh-shawh-bedding-product-21427-60232"),
                    title: "旅享体验在家延续，点击前往精品店",
                    subTitle: nil,
                    destination: URL(string: "https://www.marriottbonvoyboutiques.cn/zh-CN/?utm_source=Marriott&utm_medium=MB_APP&utm_campaign=Default&utm_content=Banner")
                )
            ),
            DiscoverTravelInsModel.Content.layered(
                DiscoverTravelInsModel.Content.LayeredItem(
                    tracking: Tracking(
                        analyticsName: "EarnandRedeemDiscover",
                        analyticsCategory: "loyalty",
                        metaTags: "CN-EarnandRedeemDiscover"
                    ),
                    layoutHint: .layered,
                    postDate: nil,
                    expirationDate: .distantFuture,
                    tag: "会员专享",
                    image: URL(string: "bundleimage:///Fallback/fallback_image_wh-cy-sancd-sancd-room-service-10734"),
                    title: "餐饮优惠低至8折并赚取积分",
                    subTitle: "这一刻，恰如其分",
                    destination: URL(string: "marriottcn://mobile?fid=ncp&mbox=CNAPP_NCP0001&ncpid=NCP0001")
                )
            )
        ]
        
        
        
        
    }
    
    static func fallbackDestinations() -> DiscoverDestinationModel {
        let content = [
            DiscoverDestinationModel.Content.topWide(
                DiscoverDestinationModel.Content.TopWideItem(
                    layoutHint: .topWide,
                    title: "值得探索的目的地",
                    content: [
                        DiscoverDestinationModel.Content.TopWideItem.Content(
                            tracking: Tracking(
                                analyticsName: "WuhanDestinationEvergreen",
                                analyticsCategory: "booking",
                                metaTags: "CN-WuhanDestinationEvergreen"
                            ),
                            title: "武汉",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_-wuhov-wuhan-yellow-crane-tower-22563"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&ct=Wuhan,CN"
                            )
                        ),
                        DiscoverDestinationModel.Content.TopWideItem.Content(
                            tracking: Tracking(
                                analyticsName: "NanjingDestinationEvergreen",
                                analyticsCategory: "booking",
                                metaTags: "CN-NanjingDestinationEvergreen"
                            ),
                            title: "南京",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_pdt-Destination-Marketing-NJ-390869672002194"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&ct=Nanjing,CN"
                            )
                        ),
                        DiscoverDestinationModel.Content.TopWideItem.Content(
                            tracking: Tracking(
                                analyticsName: "SuzhouDestinationEvergreen",
                                analyticsCategory: "booking",
                                metaTags: "CN-SuzhouDestinationEvergreen"
                            ),
                            title: "苏州",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_pdt-Destination-Marketing-SZ-400092209018587"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&ct=Suzhou,CN"
                            )
                        ),
                    ]
                )
            ),
            DiscoverDestinationModel.Content.gridFour(
                DiscoverDestinationModel.Content.GridFourItem(
                    layoutHint: .gridFour,
                    title: "值得探索的目的地",
                    content: [
                        DiscoverDestinationModel.Content.GridFourItem.Content(
                            tracking: Tracking(
                                analyticsName: "BangkokDestinationEvergreen",
                                analyticsCategory: "booking",
                                metaTags: "CN-BangkokDestinationEvergreen"
                            ),
                            title: "曼谷",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_bonvoy-bangkok-thailand-24293"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&ct=Bangkok"
                            )
                        ),
                        DiscoverDestinationModel.Content.GridFourItem.Content(
                            tracking: Tracking(
                                analyticsName: "SingaporeDestinationEvergreen",
                                analyticsCategory: "booking",
                                metaTags: "CN-SingaporeDestinationEvergreen"
                            ),
                            title: "新加坡",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_rcsinga_00502"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&ct=Singapore"
                            )
                        ),
                        DiscoverDestinationModel.Content.GridFourItem.Content(
                            tracking: Tracking(
                                analyticsName: "PhuketDestinationEvergreen",
                                analyticsCategory: "booking",
                                metaTags: "CN-PhuketDestinationEvergreen"
                            ),
                            title: "普吉岛",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_bonvoy-adbestock-155114060-41486-87737"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&ct=Phuket"
                            )
                        ),
                        DiscoverDestinationModel.Content.GridFourItem.Content(
                            tracking: Tracking(
                                analyticsName: "SydneyDestinationEvergreen",
                                analyticsCategory: "booking",
                                metaTags: "CN-SydneyDestinationEvergreen"
                            ),
                            title: "悉尼",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_mc-sydmc-sydney-harbour-skyline-30873"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&ct=Sydney"
                            )
                        ),
                    ]
                )
            ),
            DiscoverDestinationModel.Content.gridFour(
                DiscoverDestinationModel.Content.GridFourItem(
                    layoutHint: .gridFour,
                    title: "值得探索的目的地",
                    content: [
                        DiscoverDestinationModel.Content.GridFourItem.Content(
                            tracking: Tracking(
                                analyticsName: "ChengduDestinationEvergreen",
                                analyticsCategory: "booking",
                                metaTags: "CN-ChengduDestinationEvergreen"
                            ),
                            title: "成都",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_pdt-Destination-Marketing-CD-772707261931947"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&ct=Chengdu,CN"
                            )
                        ),
                        DiscoverDestinationModel.Content.GridFourItem.Content(
                            tracking: Tracking(
                                analyticsName: "ChangshaDestinationEvergreen",
                                analyticsCategory: "booking",
                                metaTags: "CN-ChangshaDestinationEvergreen"
                            ),
                            title: "长沙",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_pdt-Destination-Marketing-CS-262605910181174"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&ct=Changsha,CN"
                            )
                        ),
                        DiscoverDestinationModel.Content.GridFourItem.Content(
                            tracking: Tracking(
                                analyticsName: "HainanDestinationEvergreen",
                                analyticsCategory: "booking",
                                metaTags: "CN-HainanDestinationEvergreen"
                            ),
                            title: "海南",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_jw-syxdb-mh-syxdb-balcony-3274"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&m=SYXFP,SYXDB,SYXAK,SYXSS,SYXMC,SYXTX,SYXBR,SYXWS,SYXHS,SYXJW,SYXXB,SYXWI,SYXPS,SYXPF,SYXMD,SYXBW,HAKRZ,HAKMH,HAKMC,HAKSI,HAKWI,SYXFQ,CGDFP&altsearch=true"
                            )
                        ),
                        DiscoverDestinationModel.Content.GridFourItem.Content(
                            tracking: Tracking(
                                analyticsName: "ShanghaiDestinationEvergreen",
                                analyticsCategory: "booking",
                                metaTags: "CN-ShanghaiDestinationEvergreen"
                            ),
                            title: "上海",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_pdt-Destination-Marketing-SH-841728230331259"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&ct=Shanghai,CN"
                            )
                        ),
                    ]
                )
            ),
            DiscoverDestinationModel.Content.topWide(
                DiscoverDestinationModel.Content.TopWideItem(
                    layoutHint: .topWide,
                    title: "值得探索的目的地",
                    content: [
                        DiscoverDestinationModel.Content.TopWideItem.Content(
                            tracking: Tracking(
                                analyticsName: "ZhuhaiDestination1225",
                                analyticsCategory: "booking",
                                metaTags: "CN-ZhuhaiDestination1225"
                            ),
                            title: "珠海",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_mc-zuhmz-dong-ao-island-view-24917"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&ct=Zhuhai,CN"
                            )
                        ),
                        DiscoverDestinationModel.Content.TopWideItem.Content(
                            tracking: Tracking(
                                analyticsName: "HarbinDestinationEvergreen",
                                analyticsCategory: "booking",
                                metaTags: "CN-HarbinDestinationEvergreen"
                            ),
                            title: "哈尔滨",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_pdt-Harbin-Ice-Snow-Worl67177-170611148015976"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&ct=harbin,CN"
                            )
                        ),
                        DiscoverDestinationModel.Content.TopWideItem.Content(
                            tracking: Tracking(
                                analyticsName: "HongKongDestinationEvergreen",
                                analyticsCategory: "booking",
                                metaTags: "CN-HongKongDestinationEvergreen"
                            ),
                            title: "香港",
                            subTitle: "立即探索",
                            image: URL(
                                string: "bundleimage:///Fallback/fallback_image_pdt-JordHammond-HongKong-739569223059559"
                            ),
                            destination: URL(
                                string: "marriottcn://mobile?fid=SR&ct=HongKong,CN"
                            )
                        ),
                    ]
                )
            ),
        ]
        return DiscoverDestinationModel(expirationDate: .distantFuture, content: content)
    }
}

