//
//  PromotionDetailScreen.swift
//  Loyalty
//
//  Created by iwang632 on 2025/8/31.
//

import SwiftUI
import Common
import CommonUI

struct PromotionDetailScreen: View {
    enum Constants {
        enum ProgressBar {
            static let height: CGFloat = 8
            static let cornerRadius: CGFloat = 5
        }
    }
    
    @Environment(LoyaltyEnvironment.self) var loyaltyEnviroment
    @Environment(\.snackbar) var snackbar
    
    @State var registerSuccess: Bool = false
    @State var tracker = Tracker()
    
    let viewModel: PromotionDetailViewModel
    
    init(promotion: GuestPromotion, shouldAutoRegister: Bool) {
        self.viewModel = .init(promotion: promotion, shouldAutoRegister: shouldAutoRegister)
    }
    
    init(promotionId: String, shouldAutoRegister: Bool) {
        self.viewModel = .init(promotionId: promotionId, shouldAutoRegister: shouldAutoRegister)
    }
    
    var shareItemContent: String {
        "\(PromotionsOffersModel.Localizable.sharingPromotionDetailTitle.localizedString) \n \(displayedTitle)"
    }
    
    var currentTier: LoyaltyTier? {
        loyaltyEnviroment.currentTier
    }
    
    var promotionModel: BasePromotionModel? {
        guard let promotion = viewModel.promotion else { return nil }
        if promotion.isRegistered {
            return loyaltyEnviroment.promotionsModel?.registeredPromotions.first { $0.id == promotion.id }
        } else if promotion.isPast {
            return loyaltyEnviroment.promotionsModel?.pastPromotions.first { $0.id == promotion.id }
        }
        return nil
    }
    
    var displayedTitle: String {
        viewModel.promotion?.displayedTitle ?? ""
    }

    func resolvedTermsAndConditionsHTML(for promotion: GuestPromotion) -> String {
        (promotion.offersTermsAndConditionsDescription ?? "").resolvingRelativeLinks()
    }
    
    var progressView: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            if promotionModel?.showProgressBar ?? false {
                Text(promotionModel?.progressBarLabel ?? "")
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("promoProgressBarLabel")
                progressBar
                    .accessibilityIdentifier("promoProgressBar")
            }
            earnedAwardsTilesView
                .padding(.top, .space.large)
        }
        .background(.theme.background.content)
        .padding(.space.xLarge)
    }
    
    @ViewBuilder
    var mainContent: some View {
        if let promotion = viewModel.promotion {
            VStack(alignment: .leading, spacing: .zero) {
                VStack(alignment: .leading, spacing: .space.large) {
                    Text(promotion.offersShortDescription ?? "")
                        .textStyle(.subtitleSmall)
                        .foregroundStyle(.theme.text.default)
                        .padding(.horizontal, .space.xLarge)
                        .padding(.top, .space.large)
                        .accessibilityIdentifier("promoOfferShortDescription")
                    if let promotionURL: URL = promotion.imageURL {
                        AsyncImageView(url: promotionURL, cachePolicy: .disk)
                            .aspectRatio(2.5, contentMode: .fill)
                            .padding(.horizontal, .zero)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("promoImage")
                    }
                    DeferredHTMLText(html: promotion.offersDetailsDescription ?? "", textStyle: .bodySmall, lineSpacing: 5)
                        .foregroundStyle(.theme.text.default)
                        .padding([.horizontal, .bottom], .space.xLarge)
                        .padding(.top, .space.large)
                        .accessibilityIdentifier("promoOfferDescription")
                }
                .padding(.horizontal, .zero)
                .background(.theme.background.content)
                
                DeferredHTMLText(
                    html: resolvedTermsAndConditionsHTML(for: promotion),
                    textStyle: .bodySmall,
                    lineSpacing: 10
                )
                    .padding([.horizontal, .top], .space.xLarge)
                    .padding(.bottom, .space.xxLarge)
                    .accessibilityIdentifier("promoOfferTerms")
            }
            .background(.theme.background.base)
            .padding(.zero)
        }
    }
    
    var progressBar: some View {
        GeometryReader { geo in
            RoundedRectangle(cornerSize: .init(width: Constants.ProgressBar.cornerRadius, height: Constants.ProgressBar.cornerRadius))
                .frame(height: Constants.ProgressBar.height)
                .foregroundStyle(.theme.uiElement.divider)
                .overlay(
                    currentTier?.bannerGradient()
                        .mask(alignment: .leading){
                            RoundedRectangle(cornerSize: .init(width: Constants.ProgressBar.cornerRadius, height: Constants.ProgressBar.cornerRadius))
                                .frame(width: geo.size.width * CGFloat(promotionModel?.progressBarValue ?? 0), alignment: .leading)
                        }
                )
        }
        .frame(height: Constants.ProgressBar.height)
    }
    
    var earnedAwardsTilesView: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            if promotionModel?.showPointsTile ?? false {
                pointsEarnedTile(promotionModel?.pointsEarned ?? 0, PromotionsOffersModel.Localizable.bonusPointsEarnedTitle)
            }
            
            if promotionModel?.showNightsTile ?? false {
                freeNightAwardTitle(PromotionsOffersModel.Localizable.eliteNightsCreditText, promotionModel?.promotion.hurdleAchieved ?? 0)
            }
        }
    }
    
    @ViewBuilder
    var registerFooterView: some View {
        if let promotion = viewModel.promotion {
            if promotion.isNew && !registerSuccess {
                VStack(alignment: .leading, spacing: .zero) {
                    HorizontalDivider()
                    PrimaryButton(PromotionsOffersModel.Localizable.promotionsRegisterActionTitle, isLoading: loyaltyEnviroment.promotionRegistering == .loading) {
                        Task {
                            if promotion.isNew {
                                await loyaltyEnviroment.registerPromotion(for: promotion) { viewState in
                                    self.registerFeedBackAction(with: viewState)
                                    
                                    if viewState == .success {
                                        tracker.track(event: "promotion_registration", channel: .um)
                                    }
                                }
                            }
                        }
                    }
                    .onSimultaneousTap {
                        tracker.track(event: "promo_button_clk", channel: .um, attributes: [
                            "button_name": PromotionsOffersModel.Localizable.promotionsRegisterActionTitle.toString()
                        ])
                    }
                    .accessibilityIdentifier("registerButton")
                    .padding(.horizontal, .space.xLarge)
                    .padding(.vertical, .space.large)
                }
                .background(.theme.background.content)
            } else {
                VStack(alignment: .leading, spacing: .zero) {
                    HorizontalDivider()
                    progressView
                }
                .background(.theme.background.content)
            }
        }
    }
    
    func pointsEarnedTile(_ points: Int, _ title: LocalizedStringResource) -> some View {
        VStack(alignment: .leading, spacing: .space.small) {
            Text(title)
                .textStyle(.overline)
                .foregroundStyle(.theme.text.alternate)
                .accessibilityIdentifier("pointsEarnedTileTitle")
            
            Text(verbatim: points.string(format: .plain))
                .textStyle(.subtitleExtraLarge)
                .foregroundStyle(promotionModel?.noProgress ?? false ? .theme.text.alternate : .theme.text.default)
                .accessibilityIdentifier("pointsEarnedTileValue")
        }
    }
    
    func freeNightAwardTitle(_ title: LocalizedStringResource, _ value: Int) -> some View {
        VStack(alignment: .leading) {
            Text(title)
                .textStyle(.overline)
                .foregroundStyle(.theme.text.alternate)
                .accessibilityIdentifier("freeNightAwardTileTitle")
            Text(verbatim: value.string(format: .plain))
                .textStyle(.subtitleExtraLarge)
                .foregroundStyle(promotionModel?.noProgress ?? false ? .theme.text.alternate : .theme.text.default)
                .accessibilityIdentifier("freeNightAwardTileValue")
        }
    }
    
    @MainActor
    func registerFeedBackAction(with viewState: ViewState) {
        guard let promotion = viewModel.promotion else { return }
        let status: String = viewState == .success ?
        PromotionsOffersModel.Localizable.successfulPromotionRegistrationMessageContentText.localizedString :
        loyaltyEnviroment.promotionRegisteringFailMessage
        let style: MessageSnackbar.Style = viewState == .success ? .standard : .error
        snackbar.show(message: status, style:style, duration: .automatic)
        self.viewModel.promotion = loyaltyEnviroment.promotionsModel?.registeredPromotions.first(where: { $0.id == promotion.id })?.promotion ?? promotion
        registerSuccess = viewState == .success
    }
    
    var body: some View {
        TrackableScrollView(title: displayedTitle.localizedStringResource, titleLimit: .noLimit) {
            mainContent
        }
        .background(.theme.background.content)
        .hideBonvoyTabBar()
        .safeAreaInset(edge: .bottom) {
            registerFooterView
        }
        .ignoresSafeArea(edges: .bottom)
        .environment(\.tracker, tracker)
        .onAppear {
            tracker.enterPage("promo_page", channel: .um)
            tracker.track(event: "promo_page", channel: .um)
        }
        .onDisappear {
            tracker.exitPage("promo_page", channel: .um)
        }
//        .toolbar {
//            ToolbarItem(placement: .topBarTrailing) {
//                ShareLink(item: shareItemContent) {
//                    Image(icon: .system(type: .share_ios))
//                        .foregroundStyle(.theme.icon.default)
//                }
//                .padding(.trailing, 10)
//                .accessibilityIdentifier("shareButton")
//            }
//        }
        .task {
            await viewModel.refreshAndRegisterPromotionIfNeeded(environment: loyaltyEnviroment) {
                registerFeedBackAction(with: $0)
            }
        }
    }
    

}

@Observable
class PromotionDetailViewModel {
    
    let promotionId: String
    var promotion: GuestPromotion?
    let shouldAutoRegister: Bool
    
    init(promotionId: String, shouldAutoRegister: Bool) {
        self.promotionId = promotionId
        self.shouldAutoRegister = shouldAutoRegister
    }
    
    init(promotion: GuestPromotion, shouldAutoRegister: Bool) {
        self.promotionId = promotion.id
        self.promotion = promotion
        self.shouldAutoRegister = shouldAutoRegister
    }
    
    @MainActor
    func refreshAndRegisterPromotionIfNeeded(environment: LoyaltyEnvironment, registerAction: (ViewState) -> Void) async {
        if let promotion {
            if promotion.isNew && shouldAutoRegister {
                await environment.registerPromotion(for: promotion) { viewState in
                    registerAction(viewState)
                }
            }
        } else {
            if let data = environment.promotionsModel?.promotions.first(where: {
                $0.id == promotionId
            }) {
                promotion = data
            } else {
                await environment.refreshPromotions()
                if let data = environment.promotionsModel?.promotions.first(where: {
                    $0.id == promotionId
                }) {
                    promotion = data
                    if data.isNew && shouldAutoRegister {
                        await environment.registerPromotion(for: data) { viewState in
                            registerAction(viewState)
                        }
                    }
                }
            }
        }
    }
}

#Preview(traits: .loyalty) {
    PromotionDetailScreen(
        promotion: GuestPromotion.mockPromotion,
        shouldAutoRegister: false
    )
}
