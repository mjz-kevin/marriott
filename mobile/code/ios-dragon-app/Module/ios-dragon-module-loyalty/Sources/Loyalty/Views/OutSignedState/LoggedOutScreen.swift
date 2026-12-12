//
//  LoggedOutView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 12/12/24.
//
import SwiftUI
import CommonUI

struct LoggedOutScreen: View {
    @Environment(\.authEnvironment) var authEnvironment
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.colorTheme) var theme: Theme
    @Environment(\.analytics) var analytics
    
    @State var navigationControl: BonvoyNavigationControl = .init()
    @State private var scrollPosition = ScrollPosition(edge: .top)
    @State private var accountScrollContentOffsetY: CGFloat = 0

    enum Constants {
        static let headerViewHeight: CGFloat = 300
        static let stickyTriggerThreshold: CGFloat = 0.4
        static let delayedTimeDuration: CGFloat = 0.6
        static let headerCTAButtonHeight: CGFloat = 40
    }
    
    @ViewBuilder
    private var stickyNavBar: some View {
        AppBar(
            title: LocalizedStringResource.LoggedOut.loggedoutCreateaccountAction.toString(),
            actions: [],
            isShowDivider: true
        )
    }
    
    private var memberExclusiveBenefitsView: some View {
        VStack(alignment: .leading) {
            VStack(alignment: .leading) {
                VStack(alignment: .leading, spacing: .zero) {
                    Text(.LoggedOut.loggedoutMemberExclusiveBenefits)
                        .textStyle(.subtitleLarge)
                        .foregroundStyle(.theme.text.default)
                    LoyaltyTierBenefitsIntroView(navigationControl: $navigationControl)
                        .padding(.vertical, .space.large)
                    Spacer()
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .appMargin()
            }
            .padding(.top, .space.xLarge)
            .padding(.bottom, .space.medium)
            .background(
                Rectangle()
                    .fill(.theme.background.card)
                    .clipShape(
                        UnevenRoundedRectangle(
                            topLeadingRadius: .space.demiXLarge,
                            topTrailingRadius: .space.demiXLarge
                        )
                    )
            )
            HorizontalDivider()
                .padding(.top, .space.small)
                .frame(height: .space.medium)
        }
        .offset(y: .space.small)
    }
    
    @ViewBuilder
    private var headerView: some View {
        VStack(alignment: .center, spacing: .zero) {
            VStack(alignment: .center, spacing: .space.large) {
                tierBadge
                    .padding(.top, .space.xxLarge + .space.large)
                Text(.LoggedOut.loggedoutCreateaccountAction)
                    .textStyle(.subtitleExtraLarge)
                    .foregroundStyle(.theme.text.defaultInverse)
                Text(.LoggedOut.loggedoutHeadline)
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.defaultInverse)
                    .padding(.top, -.space.medium)
                HStack(alignment: .center, spacing: .space.large) {
                    Button {
                        authEnvironment.launchSignIn()
                        analytics.track(event: LoyaltyAnalytics.AccountSignInModal.signInCTA)
                    } label: {
                        Text(.LoggedOut.loggedoutSigninAction)
                            .textStyle(.buttonSmall)
                            .foregroundStyle(.theme.text.defaultInverse)
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.plain)
                    .padding(.space.medium)
                    .frame(maxWidth: .infinity)
                    .frame(height: Constants.headerCTAButtonHeight)
                    .overlay(Capsule().strokeBorder(Color.white, lineWidth: 1))
                    .accessibilityIdentifier("signInActionButton")
                    
                    Button {
                        authEnvironment.launchEnrollment()
                        analytics.track(event: LoyaltyAnalytics.AccountSignInModal.joinMarriottCTA)
                    } label: {
                        Text(.LoggedOut.loggedoutJoinNow)
                            .textStyle(.buttonSmall)
                            .foregroundColor(ColorPaletteToken.Standard.accent20.colorValue)
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.plain)
                    .padding(.space.medium)
                    .frame(maxWidth: .infinity)
                    .frame(height: Constants.headerCTAButtonHeight)
                    .background { Capsule().foregroundStyle(.white) }
                    .accessibilityIdentifier("createAccountButton")
                }
                .padding(.top, .space.medium)
            }
            .appMargin()
            .padding(.vertical, .space.xLarge)
            .padding(.bottom, .space.xLarge)
        }
        .background {
            GeometryReader { geometry in
                LoyaltyTier.member.backImage(for: .square)
                    .resizable()
                    .ignoresSafeArea()
                    .scaledToFill()
                    .frame(width: geometry.size.width, height: geometry.size.height)
            }
        }
        .frame(height: Constants.headerViewHeight)
        .stickyTrigger(threshold: Constants.stickyTriggerThreshold)
    }
    
    private var tierBadge: some View {
        ZStack {
            Image("Star", bundle: .module)
                .resizable()
                .frame(width: .spaceRole.iconXLarge, height: .spaceRole.iconXLarge)
                .foregroundStyle(.theme.icon.defaultInverse)
                .accessibilityIdentifier("tierBadge")
                .overlay {
                    Image(icon: .loyalty(type: .elite_status))
                        .resizable()
                        .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                        .foregroundStyle(LoyaltyTier.member.bannerGradient())
                        .accessibilityIdentifier("tierStatusIcon")
                }
        }
    }
    
    @ViewBuilder
    private var contentView: some View {
        StickyMenuContainer(
            floatingContent: {
                EmptyView()
            },
            stickyContent: {
                stickyNavBar
            }
        ) {
            VStack(alignment: .leading, spacing: .zero) {
                headerView
                memberExclusiveBenefitsView
                OutSignedPointsView(navigationControl: $navigationControl)
            }
        }
    }
    
    var body: some View {
        BonvoyNavigationStack(navigationControl: $navigationControl) {
            ZStack {
                contentView
            }
            .background(.theme.background.base)
            .scrollPosition($scrollPosition, anchor: .top)
            .onScrollGeometryChange(for: CGFloat.self, of: \.contentOffset.y) { _, newY in
                accountScrollContentOffsetY = newY
            }
            .trackViewAnalytics(for: .onAppear) {
                LoyaltyAnalytics.AccountSignInModal.signedOutScreenViewed
            }
            .navigationDestination(for: AccountRootNavigation.self) { dest in
                switch dest {
                case let .benefits(targetTier, isFromLoyaltyCard):
                    BenefitsScreen(activeTier: targetTier ?? .member, isFromLoyaltyCard: isFromLoyaltyCard)
                case .wrapWebview(let url):
                    WrappedWebView(url: url)
                default:
                    EmptyView()
                }
            }
            .navigationBarHidden(true)
            .navigationBarBackButtonHidden(true)
            .onAppear {
                restoreAccountScrollPosition()
            }
        }
    }

    private func restoreAccountScrollPosition() {
        let targetY = max(0, accountScrollContentOffsetY)
        DispatchQueue.main.asyncAfter(deadline: .now() + Constants.delayedTimeDuration) {
            scrollPosition.scrollTo(y: targetY)
        }
    }
}

#Preview(traits: .chinese) {
    TabView {
        NavigationStack {
            LoggedOutScreen()
        }
        .tabItem {
            Label("Account", systemImage: "person.fill")
        }
    }
}
