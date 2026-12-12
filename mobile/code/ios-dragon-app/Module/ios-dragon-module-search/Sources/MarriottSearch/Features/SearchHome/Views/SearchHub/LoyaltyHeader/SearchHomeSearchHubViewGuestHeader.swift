//
//  SearchHomeSearchHubGuestHeader.swift
//  MarriottSearch
//
//  Created by czhan767 on 2026/4/23.
//

import SwiftUI
import Common
import CommonData
import CommonUI

extension SearchHome.SearchHubView {
    struct GuestHeader: View {
        @Environment(\.authEnvironment) var authEnvironment
        @Environment(\.analytics) var analytics
        
        var body: some View {
            HStack(spacing: .space.medium) {
                HStack(spacing: .space.small) {
                    Image.icon(.loyalty(type: .elite_status), size: .small, color: .defaultInverse)
                    Text(.searchhubGuestBannerJoinTitle)
                        .accessibilityIdentifier("guestBannerJoinTitle")
                }
                Spacer(minLength: .space.small)
                HStack(spacing: .space.small) {
                    Text(.searchhubGuestBannerSignInRegister)
                        .accessibilityIdentifier("guestBannerSignIn")
                    Image.icon(.system(type: .arrow_right), size: .extraSmall, color: .defaultInverse)
                }
            }
            .textStyle(.labelExtraSmall)
            .foregroundStyle(.theme.text.defaultInverse)
            .padding(.space.large)
            .background {
                LoyaltyTier.member.backgroundGraident()
            }
            .clipShape(
                UnevenRoundedRectangle(
                    topLeadingRadius: CGFloat.borderRadius.medium,
                    topTrailingRadius: CGFloat.borderRadius.medium
                )
            )
            .onTapGesture {
                analytics.track(event: SearchAnalytics.SearchHub.joinMarriottBonvoyCTA)
                authEnvironment.launchEnrollment()
            }
        }
    }
}
