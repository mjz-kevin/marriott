//
//  NativeContentComponent.swift
//  MarriottDiscover
//
//  Created by layne on 2026/4/7.
//

import Foundation
import SwiftUI

// MARK: - Protocol
protocol NativeContentComponent {
    var type: NativeContent.ComponentType { get }
    var header: ComponentHeader? { get }
}

struct ComponentHeader {
    let title: String?
    let cta: String?
    let ctaUrl: URL?
    let tracking: LoyaltySubPageModel.Tracking?
}

#Preview(traits: .discover) {
    ScrollView {
        VStack(spacing: 10) {
            LargeCardView(model: LargeCard(
                title: "预订 All-Inclusive by Marriott Bonvoy",
                subTitle: "探索令人心动的酒店和度假酒店",
                overline: "小标题",
                image: LoyaltySubPageModel.commonImages[0],
                destination: "marriottcn://mobile?fid=sr&m=SHAJW".toUrl(),
                tag: .init(content: .regular(title: "卡片标签")),
                tracking: nil
            ))
            HorizontalCardView(model: HorizontalCardDisplayModel(id: "SHAJW", name: "日赛谷丽思卡尔顿隐世酒店", imageURL: LoyaltySubPageModel.commonImages[1], tracking: nil))
            ThemedCardView(model: ThemedCard(title: "会员权益全盘点", subTitle: "花式玩转万豪旅享家积分"))
            VerticalCardView(
                model: VerticalCard(
                    title: "畅享旅行，陆空皆可",
                    subTitle: "使用积分支付航空出行和汽车租赁费用",
                    image: LoyaltySubPageModel.commonImages[2],
                    destination: "https://www.marriott.com.cn".toUrl(),
                    tagIcon: "https://img.icons8.com/ios-filled/100/000000/home.png".toUrl(),
                    tagTitle: "Trending",
                    tracking: nil
                )
            )
            QuickActionCardView(model: QuickActionCard(
                title: "国泰航空",
                subTitle: "以2:1比例将里程转换为积分",
                destination: "https://www.marriott.com.cn/".toUrl(),
                asset: nil,
                tracking: nil
            ))
            CobrandCardView(
                model: CobrandCard(
                    title: "万豪旅享家信用卡",
                    subTitle: "三种卡别，畅享精彩旅行 条款适用。",
                    image: LoyaltySubPageModel.commonImages[3],
                    callToAction: .init(title: "立即申请", destination: "https://www.marriott.com".toUrl()),
                    tracking: nil
                ),
                index: 5
            )
        }
    }
}

