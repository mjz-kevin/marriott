//
//  WelcomeNotificaitonSheet.swift
//  DragonApp
//
//  Created by Sebastian Dombrowski on 10/16/25.
//

import SwiftUI
import CommonUI
import Common
import Lottie

enum CelebrationType {
    case birthday(userName: String, tier: LoyaltyTier)
    case eliteWelcomeLevel(userName: String, tier: LoyaltyTier, memberRewardsNumber: String)
    case eliteRenewedLevel(userName: String, tier: LoyaltyTier, memberRewardsNumber: String)
}

private struct BenefitsItem {
    let icon: Icon
    let title: LocalizedStringResource
}

struct CelebrationNotification: View {
    @Environment(MainEnvironment.self) var mainEnvironment
    @Environment(\.colorTheme) var colorTheme
    
    var userName: String = ""
    var title: LocalizedStringResource
    var message: LocalizedStringResource?
    var cta: LocalizedStringResource
    var animationAssetName: String
    var type: CelebrationType
    @State var showShareSheet: Bool = false
    @State var showSheet: Bool = false
    @State var showAllElements: Bool = false
    
    init(type: CelebrationType) {
        self.type = type
        
        switch type {
        case .birthday(let userName, _):
            self.userName = userName
            self.title = .Main.nudgeCelebrationHappyBirthdayTitle
            self.message = .Main.nudgeCelebrationHappyBirthdayMessage
            self.cta = .Main.nudgeCelebrationHappyBirthdayCta
            self.animationAssetName = "birthday_celebration_confetti_animation_10"
        case .eliteWelcomeLevel(let userName, let tier, _):
            self.userName = userName
            self.title = .Main.nudgeCelebrationTierWelcomeTitle(tier: String(localized: tier.localizedName))
            self.message = nil
            self.cta = .Main.nudgeCelebrationTierWelcomeCta
            self.animationAssetName = tier.animationName
        case .eliteRenewedLevel(let userName, let tier, _):
            self.userName = userName
            self.title = .Main.nudgeCelebrationTierRenewedTitle(tier: String(localized: tier.localizedName))
            self.message = .Main.nudgeCelebrationTierRenewedMessage(currentTier: tier.localizedName.toString(), nextTier: tier.nextLoyaltyTier.localizedName.toString())
            self.cta = .Main.nudgeCelebrationTierWelcomeCta
            self.animationAssetName = tier.animationName
        }
    }
        
    var body: some View {
        @Bindable var notificationNudgeManager = mainEnvironment.notificaitonNudgeManager
        Rectangle()
            .fill(Color.clear)
            .background {
                if showSheet {
                    Rectangle()
                        .fill(background)
                        .transition(.opacity)
                }
            }
            .overlay(alignment: .bottom) {
                if showSheet {
                    VStack(spacing: 0) {
                        HStack(space: .spaceLarge) {
                            Spacer()
//                            SquareButton(icon: .system(type: .share_ios)) {
//                                showShareSheet = true
//                            }
                            SquareButton(icon: .system(type: .clear)) {
                                withAnimation {
                                    showAllElements = false
                                    showSheet = false
                                } completion: {
                                    notificationNudgeManager.dismissNotification()
                                }
                            }
                        }
                        .padding(.horizontal, with: .spaceXLarge)
                        .padding(.vertical, with: .demiXLarge)
                        .opacity(showAllElements ? 1.0 : 0.0)
                        
                        getImage(forType: type)
                            .padding(.bottom, -imageHeight / 2)
                            .padding(.bottom, with: .demiXLarge)
                            .zIndex(1)
                        
                        
                        VStack(alignment: .leading, spacing: 0) {
                            VStack(alignment: .leading, spacing: 0) {
                                Text("\(userName),")
                                    .textStyle(.overline)
                                    .foregroundStyle(.theme.text.alternate)
                                Text(title)
                                    .textStyle(.titleSmall)
                                    .padding(.bottom, with: .demiXLarge)
                                if let message {
                                    Text(message)
                                        .textStyle(.bodyMedium)
                                }
                                if case .eliteWelcomeLevel(_, let tier, _) = type {
                                    getTierContent(tier: tier)
                                }
                            }
                            
                            Spacer()
                            PrimaryButton(cta) {
                                switch type {
                                case .birthday(_, _):
                                    mainEnvironment.selectedTab = .discover
                                    // On Android, this takes the user to the booking tab but that doens't exist on iOS
                                case .eliteWelcomeLevel(_, _, _):
                                    mainEnvironment.showBenefits()
                                case .eliteRenewedLevel(_, _, _):
                                    mainEnvironment.showBenefits()
                                }
                                notificationNudgeManager.dismissNotification()
                            }
                            .padding(.vertical, with: .demiXLarge)
                        }
                        .padding(.horizontal, with: .spaceXLarge)
                        .padding(.top, imageHeight / 2)
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                        .background(
                            colorTheme.backgroundColor.contentBackground.colorValue
                                .clipShape(.rect(
                                    topLeadingRadius: BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius,
                                    bottomLeadingRadius: 0,
                                    bottomTrailingRadius: 0,
                                    topTrailingRadius: BorderStyleModifier.BorderRadius.borderRadiusXLarge.radius
                                ))
                        )
                        
                    }
                    .padding(.top, getSafeArea().top)
                    .transition(.move(edge: .bottom))
                }
            }
            .overlay {
                if showAllElements {
                    Lottie.LottieView(animation: .named("basic_member_celebration_confetti_10"))
                        .playing(loopMode: .playOnce)
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                        .allowsHitTesting(false)
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .ignoresSafeArea()
            .sheet(isPresented: $showShareSheet) {
                CelebrationNotificationShareSheet(type: type)
            }
            .onAppear {
                withAnimation {
                    
                    showSheet = true
                } completion: {
                    showAllElements = true
                }
            }
    }
    
    func getEliteLevelAnimationName(tier: LoyaltyTier) -> String {
        switch tier {
            
        case .member:
            return "basic_member_celebration_confetti_10"
        case .silver:
            return "silver_member_celebration_confetti_10"
        case .gold:
            return "gold_member_celebration_confetti_10"
        case .platinum:
            return "platinum_member_celebration_confetti_10"
        case .titanium:
            return "titanium_member_celebration_confetti_10"
        case .ambassador:
            return "ambassador_member_celebration_confetti_10"
        }
    }
    
    var imageHeight: CGFloat {
        switch type {
        case .birthday(_, _):
            212
        case .eliteWelcomeLevel(_, _, _):
            216
        case .eliteRenewedLevel(_, _, _):
            216
        }
    }
    
    @ViewBuilder
    func getImage(forType type: CelebrationType) -> some View {
        switch type {
        case .birthday(_, let tier):
            getCircleImage(image: Image("celebratory_badge", bundle: .main), imageBackgroundColor: tier.bannerGradient())
        
        case .eliteWelcomeLevel(let userName, let tier, let memberRewardsNumber):
            getMemberCard(userName: userName, memberRewardsNumber: memberRewardsNumber, tier: tier)
        case .eliteRenewedLevel(let userName, let tier, let memberRewardsNumber):
            getMemberCard(userName: userName, memberRewardsNumber: memberRewardsNumber, tier: tier)
        }
    }
    
    @ViewBuilder
    func getMemberCard(userName: String, memberRewardsNumber: String, tier: LoyaltyTier) -> some View {
        LoyaltyCardView(
            name: userName,
            memberRewardsNumber: memberRewardsNumber,
            tier: tier.localizedName.toString(),
            backgroundGradientColors: tier.bannerGradientColor
        )
        .frame(width: 311, height: imageHeight)
    }
    
    @ViewBuilder
    func getCircleImage(image: Image?, imageBackgroundColor: LinearGradient) -> some View {
        Circle()
            .fill(imageBackgroundColor)
            .frame(width: imageHeight, height: imageHeight)
            .overlay(alignment: .topTrailing) {
                Path { path in
                    path.move(to: CGPoint(x: 0, y: 0))
                    path.addLine(to: CGPoint(x: 190, y: 0))
                    path.addLine(to: CGPoint(x: 190, y: 212))
                    path.addLine(to: CGPoint(x: 121, y: 212))
                    path.closeSubpath()
                }
                    .fill(.white)
                    .frame(width: imageHeight, height: imageHeight)
                    .opacity(0.1)
                    .blendMode(.softLight)
                    .offset(x: 22, y: 0)
            }
            .clipShape(Circle())
            .overlay(alignment: .center) {
                if let image {
                    image
                        .resizable()
                        .renderingMode(.template)
                        .foregroundStyle(.white)
                        .frame(width: 100, height: 100)
                }
            }
    }
    
    @ViewBuilder
    func getTierContent(tier: LoyaltyTier) -> some View {
        VStack(alignment: .leading, space: .spaceLarge) {
            ForEach(tierBenefits(tier: tier), id: \.self.icon) { item in
                HStack(alignment: .center, space: .spaceLarge) {
                    Image.icon(item.icon)
                        .foregroundStyle(tier.tintColor())
                    Text(item.title)
                        .textStyle(.subtitleSmall)
                }
            }
        }
    }
    
    private func tierBenefits(tier: LoyaltyTier) -> [BenefitsItem] {
        switch tier {
            
        case .member:
            return []
        case .silver:
            return [
                BenefitsItem(icon: .hospitality(type: .late_check_out), title: .Main.nudgeCelebrationTierSilverLateCheckout),
                BenefitsItem(icon: .loyalty(type: .more_points_on_stays), title: .Main.nudgeCelebrationTierSilverBonusPoints),
                BenefitsItem(icon: .hospitality(type: .wifi), title: .Main.nudgeCelebrationTierSilverFreeWifi)
            ]

        case .gold:
            return [
                BenefitsItem(icon: .loyalty(type: .all_suite_room), title: .Main.nudgeCelebrationTierGoldRoomUpgrade),
                BenefitsItem(icon: .loyalty(type: .more_points_on_stays), title: .Main.nudgeCelebrationTierGoldBonusPoints),
                BenefitsItem(icon: .hospitality(type: .late_check_out), title: .Main.nudgeCelebrationTierGoldLateCheckout)
            ]
        case .platinum:
            return [
                BenefitsItem(icon: .loyalty(type: .all_suite_room), title: .Main.nudgeCelebrationTierPlatinumRoomUpgrade),
                BenefitsItem(icon: .loyalty(type: .more_points_on_stays), title: .Main.nudgeCelebrationTierPlatinumBonusPoints),
                BenefitsItem(icon: .hospitality(type: .gift), title: .Main.nudgeCelebrationTierPlatinumGift)
            ]
        case .titanium:
            return [
                BenefitsItem(icon: .loyalty(type: .all_suite_room), title: .Main.nudgeCelebrationTierTitaniumRoomUpgrade),
                BenefitsItem(icon: .loyalty(type: .more_points_on_stays), title: .Main.nudgeCelebrationTierTitaniumBonusPoints),
                BenefitsItem(icon: .hospitality(type: .gift), title: .Main.nudgeCelebrationTierTitaniumGift)
            ]
        case .ambassador:
            return [
                BenefitsItem(icon: .loyalty(type: .more_points_on_stays), title: .Main.nudgeCelebrationTierAmbassadorBonusPoints),
                BenefitsItem(icon: .loyalty(type: .ambassador), title: .Main.nudgeCelebrationTierAmbassadorService),
                BenefitsItem(icon: .hospitality(type: .late_check_out), title: .Main.nudgeCelebrationTierAmbassadorCheckout)
            ]
        }
    }
    
    var background: ThemeStyle {
        if case .eliteWelcomeLevel(_, _, _) = type {
            .theme.background.baseInverse
        } else {
            .theme.solidOverlay.modal
        }
    }
}

private extension LoyaltyTier {
    var animationName: String {
        switch self {
        
        case .member:
            return "basic_member_celebration_confetti_10"
        case .silver:
            return "silver_member_celebration_confetti_10"
        case .gold:
            return "gold_member_celebration_confetti_10"
        case .platinum:
            return "platinum_member_celebration_confetti_10"
        case .titanium:
            return "titanium_member_celebration_confetti_10"
        case .ambassador:
            return "ambassador_member_celebration_confetti_10"
        }
    }
}

#Preview {
    @Previewable @State var display = false
    VStack {
        PrimaryButton("show", action: {
            display = true
        })
    }
    .frame(maxWidth: .infinity, maxHeight: .infinity)
    .overlay {
        if display {
            CelebrationNotification(type: .birthday(userName: "Brittany", tier: .gold))
                .environment(MainEnvironment())
        }
    }
}
