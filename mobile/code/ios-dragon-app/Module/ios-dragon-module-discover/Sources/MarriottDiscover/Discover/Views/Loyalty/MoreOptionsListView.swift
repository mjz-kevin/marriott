//
//  MoreOptionsListView.swift
//  MarriottDiscover
//
//  Created by jjin477 on 2026/4/23.
//

import SwiftUI
import CommonUI

struct MoreOptionsModel {
    struct Item {
        let title: String
        let image: URL?
        let destination: URL?
        let tracking: LoyaltySubPageModel.Tracking?
    }
    
    let title: String
    let items: [Item]
}

// MARK: - Item View

struct MoreOptionItemView: View {
    let model: MoreOptionsModel.Item
    @Environment(\.openURL) private var openURL
    var onClicked: (() -> Void)? = nil

    var body: some View {
        Button {
            if let url = model.destination {
                openURL(url)
            }
            onClicked?()
        } label: {
            HStack(alignment: .center, spacing: .space.large) {
                DiscoverImageView(url: model.image) { phase in
                    switch phase {
                    case .success(let image):
                        image
                            .resizable()
                            .renderingMode(.template)
                            .aspectRatio(contentMode: .fill)
                    default:
                        SkeletonImage()
                    }
                }
                .frame(width: .space.demiXLarge, height: .space.demiXLarge)
                .clipped()

                Text(model.title)
                    .textStyle(.subtitleSmall)
                    .fontWeight(.medium)
                    .foregroundStyle(.theme.text.default)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .lineLimit(1)

                Image.icon(.system(type: .arrow_right), size: .medium)
                    .foregroundStyle(.theme.text.default)
            }
            .padding(.vertical, .space.large)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }
}

// MARK: - List View

struct MoreOptionsListView: View {
    let model: MoreOptionsModel
    @Environment(\.analytics) var tracker
    @Environment(\.trackedPageName) var pageName

    var body: some View {
        if model.items.isEmpty {
            EmptyView()
        } else {
            VStack(alignment: .leading, spacing: .space.large) {
                Text(model.title)
                    .textStyle(.overline)
                    .fontWeight(.medium)
                    .foregroundStyle(.theme.text.alternate)

                VStack(spacing: 0) {
                    ForEach(Array(model.items.enumerated()), id: \.offset) { index, item in
                        MoreOptionItemView(model: item) {
                            trackMerchandisingClick(index: index, item: item)
                        }
                        .trackMerchandisingLoad(tracking: item.tracking, position: index + 1)

                        if index < model.items.count - 1 {
                            HorizontalDivider()
                        }
                    }
                }
            }
            .padding(.horizontal, .space.xLarge)
        }
    }
    
    private func trackMerchandisingClick(index: Int, item: MoreOptionsModel.Item) {
        tracker.track(event: DiscoverAnalytics.Loyalty.merchandising(
            pageName: pageName,
            lane: item.tracking?.lane,
            tracking: .init(
                analyticsName: item.tracking?.msg,
                analyticsCategory: item.tracking?.type,
                metaTags: nil),
            position: index + 1,
            type: .click
        ))
    }
}

// MARK: - Preview

#Preview {
    let items: [MoreOptionsModel.Item] = [
        .init(
            title: "购买积分",
            image: "https://img.icons8.com/ios-filled/100/000000/star.png".toUrl(),
            destination: "marriottcn://mobilekey".toUrl(),
            tracking: nil
        ),
        .init(
            title: "购赠积分购赠积分购赠积分购赠积分购赠积分购赠积分购赠积分",
            image: "bundleimage:///icon_tab_loyalty".toUrl(),
            destination: "https://www.marriott.com.cn".toUrl(),
            tracking: nil
        ),
        .init(
            title: "",
            image: "bundleimage:///Fallback/fallback_image_pdt-Destination-Marketing-SH-841728230331259".toUrl(),
            destination: "https://www.marriott.com.cn".toUrl(),
            tracking: nil
        ),
        .init(
            title: "积分翻倍",
            image: "https://img.icons8.com/ios-filled/100/000000/star.png".toUrl(),
            destination: nil,
            tracking: nil
        ),
        .init(
            title: "捐赠积分",
            image: "bundleimage:///icon_tab_loyalty".toUrl(),
            destination: nil,
            tracking: nil
        ),
    ]

    VStack {
        MoreOptionsListView(model: .init(title: "更多选择", items: items))
    }
}
