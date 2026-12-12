//
//  DiscoverAnalytics+Loyalty.swift
//  MarriottDiscover
//
//  Created by layne on 2026/6/1.
//  
//

import Common
import CommonData
import SwiftUI

extension DiscoverAnalytics {
    
    enum Loyalty: AnalyticsEvent {
        case screenViewed(pageName: String?)
        case merchandising(pageName: String?, lane: String?, tracking: Tracking?, position: Int, type: DynamicContentType)
        
        var type: AnalyticsEventType {
            switch self {
            case .screenViewed: .state
            case .merchandising: .state
            }
        }
        
        var pageName: String {
            switch self {
            case .screenViewed(let pageName), .merchandising(let pageName, _, _, _, _):
                if let pageName {
                    "Discover Tab|Loyalty Sub-tab|\(pageName)"
                } else {
                    "Discover Tab|Loyalty Sub-tab"
                }
            }
        }
        
        var properties: [AnalyticsIdentifier : any Codable]? {
            switch self {
            case .screenViewed: nil
            case let .merchandising(_, lane, tracking, position, type):
                dynamicContent(lane: lane ?? "null", tracking: tracking, position: position, type: type)
            }
        }
    }
}

private struct TrackMerchandisingLoadModifier: ViewModifier {
    @Environment(\.nativeContentIsActive) private var isActiveFromEnvironment
    @Environment(\.analytics) private var tracker
    @Environment(\.trackedPageName) private var pageName
    @State private var isScrolledVisible = false
    @State private var hasTracked = false

    let tracking: LoyaltySubPageModel.Tracking?
    let position: Int
    let threshold: CGFloat

    func body(content: Content) -> some View {
        content
            .onScrollVisibilityChange(threshold: threshold) { visible in
                isScrolledVisible = visible
                if !visible {
                    hasTracked = false
                }
                tryTrack()
            }
            .onChange(of: isActiveFromEnvironment) {
                if !isActiveFromEnvironment {
                    hasTracked = false
                }
                tryTrack()
            }
    }

    private func tryTrack() {
        guard isActiveFromEnvironment, isScrolledVisible, !hasTracked else { return }
        hasTracked = true
        tracker.track(event: DiscoverAnalytics.Loyalty.merchandising(
            pageName: pageName,
            lane: tracking?.lane,
            tracking: .init(
                analyticsName: tracking?.msg,
                analyticsCategory: tracking?.type,
                metaTags: nil
            ),
            position: position,
            type: .load
        ))
    }
}

extension View {
    func trackMerchandisingLoad(
        tracking: LoyaltySubPageModel.Tracking?,
        position: Int,
        threshold: CGFloat = 0.1
    ) -> some View {
        modifier(TrackMerchandisingLoadModifier(
            tracking: tracking,
            position: position,
            threshold: threshold
        ))
    }
}

extension EnvironmentValues {
    @Entry var trackedPageName: String = ""
}
