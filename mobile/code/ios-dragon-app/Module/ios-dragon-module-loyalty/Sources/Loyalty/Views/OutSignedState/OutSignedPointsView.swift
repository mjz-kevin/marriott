//
//  OutSignedPointsView.swift
//  Loyalty
//
//  Created by iwang632 on 2026/4/28.
//

import CommonUI
import SwiftUI
import CommonData
import MBoxes

struct OutSignedPointsView: View {
    enum PointsType: Int {
        case redeemedPoints = 0, earnedPoints
    }
    enum Constants {
        static let carouseTimeInterval: TimeInterval = 4
        static let pointsTabBarHeight: CGFloat = 52
        static let pointsViewHeight: CGFloat = 184
        static let fetchDelayNanoSeconds: UInt64 = 100_000_000
    }
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.analytics) var analytics
    @Environment(\.openURL) var openURL
    
    @Binding var navigationControl: BonvoyNavigationControl
    @State var currentTabIndex: Int = 0
    @State var redeemedPointsItems: [OutSignedPointsItem] = []
    @State var earnedPointsItems: [OutSignedPointsItem] = []
    @State var redeemedPointsSelectionIndex: Int = -1
    @State var earnedPointsSelectionIndex: Int = -1
    
    var tabTitles: [String] {
        [
            LocalizedStringResource.LoggedOut.loggedOutRedeemPointsTitle.toString(),
            LocalizedStringResource.LoggedOut.loggedOutEarnPointsTitle.toString()
        ]
    }
    
    var currentTabType: PointsType {
        .init(rawValue: currentTabIndex) ?? .redeemedPoints
    }
    
    func openLink(_ url: String?, index: Int) {
        guard let url, let destinationURL: URL = .init(string: url) else { return }
        //tracking
        if currentTabType == .redeemedPoints {
            analytics.track(
                event: LoyaltyAnalytics.Content.merchandising(
                    pageName: LoyaltyAnalytics.AccountSignInModal.signedOutScreenViewed.pageName,
                    lane: LoyaltyMBoxName.redeemPoints.name.rawValue,
                    tracking: redeemedPointsItems[index].tracking,
                    position: index + 1,
                    type: .click)
            )
        } else {
            analytics.track(
                event: LoyaltyAnalytics.Content.merchandising(
                    pageName: LoyaltyAnalytics.AccountSignInModal.signedOutScreenViewed.pageName,
                    lane: LoyaltyMBoxName.earnPoints.name.rawValue,
                    tracking: earnedPointsItems[index].tracking,
                    position: index + 1,
                    type: .click)
            )
        }
        // web link
        if LoyaltyDeepLinkGenerator.isWebLink(url) {
            navigationControl.push(AccountRootNavigation.wrapWebview(destinationURL))
        } else {
            // deeplink
            openURL(destinationURL)
        }
    }
    
    @ViewBuilder
    func pointsView(for items: [OutSignedPointsItem]) -> some View {
        ForEach(Array(items.enumerated()), id: \.offset) { index, item in
            OutSignedPointItemView(point: item, action: {
                openLink(item.destinationURL, index: index)
            })
            .frame(height: Constants.pointsViewHeight)
            .containerRelativeFrame(.horizontal)
            .id(item.id)
            .onScrollVisibilityChange { visibility in
                if visibility.isVisible && visibility.visiblePercentage == 1.0 {
                    if currentTabType == .redeemedPoints  {
                        redeemedPointsSelectionIndex = index
                    } else {
                        earnedPointsSelectionIndex = index
                    }
                }
            }
        }
    }
    
    @ViewBuilder
    private var pointUniqueView: some View {
        if let item = redeemedPointsItems.first,
           currentTabType == .redeemedPoints && redeemedPointsItems.count == 1 {
            OutSignedPointItemView(point: item, action: {
                openLink(item.destinationURL, index: 0)
            })
            .appMargin()
            .onAppear {
                analytics.track(event: LoyaltyAnalytics.Content.merchandising(
                    pageName: LoyaltyAnalytics.AccountSignInModal.signedOutScreenViewed.pageName,
                    lane: LoyaltyMBoxName.redeemPoints.name.rawValue,
                    tracking: redeemedPointsItems[0].tracking,
                    position: 1,
                    type: .load))
            }
        } else if let item = earnedPointsItems.first,
                  currentTabType == .earnedPoints && earnedPointsItems.count == 1 {
            OutSignedPointItemView(point: item, action: {
                openLink(item.destinationURL, index: 0)
            })
            .appMargin()
            .onAppear {
                analytics.track(event: LoyaltyAnalytics.Content.merchandising(
                    pageName: LoyaltyAnalytics.AccountSignInModal.signedOutScreenViewed.pageName,
                    lane: LoyaltyMBoxName.earnPoints.name.rawValue,
                    tracking: earnedPointsItems[0].tracking,
                    position: 1,
                    type: .load))
            }
        }
    }
    
    @ViewBuilder
    private var pointsContentView: some View {
        switch currentTabType {
        case .redeemedPoints where redeemedPointsItems.count > 1:
            Carousel(alignment: .center, spacing: .space.large) {
                pointsView(for: redeemedPointsItems)
            }
            .carouselScrolled(Constants.carouseTimeInterval)
            .appMargin()
            .scrollClipDisabled()
        case .earnedPoints where earnedPointsItems.count > 1:
            Carousel(alignment: .center, spacing: .space.large) {
                pointsView(for: earnedPointsItems)
            }
            .carouselScrolled(Constants.carouseTimeInterval)
            .appMargin()
            .scrollClipDisabled()
        default:
            pointUniqueView
                .frame(height: Constants.pointsViewHeight)
        }
    }
    
    private var tabBar: some View {
        MarriottPickerView(selection: $currentTabIndex) {
            ForEach(tabTitles.indices, id: \.self) { index in
                SegmentView(
                    type: .simple(text: tabTitles[index])
                )
                .frame(height: Constants.pointsTabBarHeight)
                .disabled(currentTabIndex != index)
                .tag(index)
            }
        }
        .padding(.horizontal, .space.xLarge)
        .marriottPickerStyle(.segmented(.theme.icon.decorative))
        .frame(maxWidth: .infinity, maxHeight: Constants.pointsTabBarHeight, alignment: .leading)
        .overlay(alignment: .bottom) {
            Rectangle()
                .fill(.theme.uiElement.divider)
                .frame(height: 1)
        }
        .background(.theme.background.card)
        .onChange(of: currentTabIndex) { _, newValue in
            if currentTabType == .redeemedPoints {
                analytics.track(event: LoyaltyAnalytics.AccountSignInModal.redeemPointsCTA)
            } else {
                analytics.track(event: LoyaltyAnalytics.AccountSignInModal.earnPointsCTA)
            }
        }
        .onChange(of: redeemedPointsSelectionIndex) { _, newValue in
            analytics.track(event: LoyaltyAnalytics.Content.merchandising(
                pageName: LoyaltyAnalytics.AccountSignInModal.signedOutScreenViewed.pageName,
                lane: LoyaltyMBoxName.redeemPoints.name.rawValue,
                tracking: redeemedPointsItems[newValue].tracking,
                position: newValue + 1,
                type: .load))
        }
        .onChange(of: earnedPointsSelectionIndex) { _, newValue in
            analytics.track(event: LoyaltyAnalytics.Content.merchandising(
                pageName: LoyaltyAnalytics.AccountSignInModal.signedOutScreenViewed.pageName,
                lane: LoyaltyMBoxName.earnPoints.name.rawValue,
                tracking: earnedPointsItems[newValue].tracking,
                position: newValue + 1,
                type: .load))
        }
    }
    
    var body: some View {
        VStack(alignment: .leading) {
            tabBar
            pointsContentView
                .padding(.top, .space.medium)
                .padding(.bottom, .space.xLarge)
        }
        .oneTimeTask {
            try? await Task.sleep(nanoseconds: Constants.fetchDelayNanoSeconds)
            redeemedPointsItems = (try? await  loyaltyEnvironment.fetchRedeemedPoints()) ?? [OutSignedPointsItem.defaultRedeemedPoint]
            earnedPointsItems = (try? await loyaltyEnvironment.fetchEarnedPoints()) ?? [OutSignedPointsItem.defaultEarnedPoint]
        }
    }
}
