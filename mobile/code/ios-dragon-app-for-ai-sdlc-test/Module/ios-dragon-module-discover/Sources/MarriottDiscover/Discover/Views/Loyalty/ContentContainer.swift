//
//  ContentContainer.swift
//  MarriottDiscover
//
//  Created by layne on 2026/4/3.
//

import Foundation
import SwiftUI
import Common

enum ContentType {
    case web
    case native
}

protocol DiscoverContent {
    var type: ContentType { get }
    var title: String { get }
    var contentId: String? { get }
    var pageName: String? { get }
}

struct ContentContainerModel {
    let contents: [DiscoverContent]
}

private struct ContentLayout: Layout {
    var activeIndex: Int

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        guard subviews.indices.contains(activeIndex) else { return .zero }
        return subviews[activeIndex].sizeThatFits(proposal)
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        let width = proposal.width ?? bounds.width
        let fullProposal = ProposedViewSize(width: width, height: proposal.height)
        let collapsedProposal = ProposedViewSize(width: width, height: 0)
        
        for (index, subview) in subviews.enumerated() {
            subview.place(
                at: CGPoint(x: bounds.minX, y: bounds.minY),
                proposal: index == activeIndex ? fullProposal : collapsedProposal
            )
        }
    }
}

struct ContentContainer: View {
    let model: ContentContainerModel
    @Binding var currentTabIndex: Int
    @Environment(\.analytics) var tracker

    var body: some View {
        ContentLayout(activeIndex: currentTabIndex) {
            ForEach(Array(model.contents.enumerated()), id: \.offset) { index, content in
                tabContent(content: content, isActive: index == currentTabIndex)
                    .opacity(index == currentTabIndex ? 1 : 0)
                    .allowsHitTesting(index == currentTabIndex)
                    .accessibilityHidden(index != currentTabIndex)
            }
        }
        .clipped()
        .background(.theme.background.card)
        .onChange(of: currentTabIndex, initial: true) {
            tracker.track(event: DiscoverAnalytics.Loyalty.screenViewed(pageName: model.contents[safe: currentTabIndex]?.pageName ?? ""))
        }
    }
    
    @ViewBuilder
    private func tabContent(content: DiscoverContent, isActive: Bool) -> some View {
        switch content.type {
        case .web:
            if let webContent = content as? WebContent {
                WebContentView(url: webContent.url, isActive: isActive, tracker: tracker)
                    .webViewToolbarVisibility(.hidden, for: .bottomBar, .navigation)
            }
        case .native:
            if let nativeContent = content as? NativeContent {
                NativeContentView(sections: nativeContent.sections, moreOptionsModel: nativeContent.moreOptions, isActive: isActive)
            }
        }
    }
}

#Preview {
    ContentContainer(
        model: .init(contents: [
            WebContent(title: "会员日", url: URL(string: "https://www.marriott.com.cn/")!, contentId: nil, pageName: nil),
            NativeContent(title: "兑换积分", contentId: nil, pageName: nil, sections: [
                .init(icon: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg"),
                      title: "酒店",
                      subtitle: "探索在30余个酒店品牌及超过10,000个全球目的地兑换积分与奖励的方式。",
                      components: [
                        LargeCardSection(header: .init(title: "探索", cta: nil, ctaUrl: nil, tracking: nil), models: [], tracking: nil),
                        HorizontalCardSection(header: .init(title: "推荐兑换", cta: nil, ctaUrl: nil, tracking: nil), models: [.init(code: "SHAJW", tracking: nil), .init(code: "MFMJW", tracking: nil)], tracking: nil),
                        ThemedCardSection(header: .init(title: "", cta: nil, ctaUrl: nil, tracking: nil), models: [], tracking: nil)
                      ],
                      tracking: nil
                     ),
            ], bottomSheet: nil),
            NativeContent(title: "赚取积分", contentId: nil, pageName: nil, sections: [
                .init(icon: URL(string: "https://homes-and-villas.marriott.com/assets/images/collections/eco_luxe.jpg"),
                      title: "酒店",
                      subtitle: "探索在30余个酒店品牌及超过10,000个全球目的地兑换积分与奖励的方式。",
                      components: [
                        LargeCardSection(header: .init(title: "探索", cta: nil, ctaUrl: nil, tracking: nil), models: [], tracking: nil)
                      ],
                      tracking: nil
                     )
            ], bottomSheet: nil)
        ]),
        currentTabIndex: .constant(0)
    )
    .frame(height: 200)
}
