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
import Loyalty

struct CelebrationNotificationShareSheet: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    
    var userName: String = ""
    var message: LocalizedStringResource?
    var tileTitle: LocalizedStringResource
    var tileMessage: LocalizedStringResource
    var type: CelebrationType
    @State private var imageToShare: CGImage? = nil
    
    init(type: CelebrationType) {
        self.type = type
        
        switch type {
        case .birthday(let userName, _):
            self.userName = userName
            self.message = .Main.nudgeCelebrationShareMessageBirthday
            self.tileTitle = .Main.nudgeCelebrationShareTileTitleBirthday(name: userName)
            self.tileMessage = .Main.nudgeCelebrationShareTileMessageBirthday
        case .eliteWelcomeLevel(_, let tier, _):
            self.tileTitle = .Main.nudgeCelebrationShareTileTitleTierWelcome
            self.message = .Main.nudgeCelebrationShareMessageTierRenewed(tier: tier.localizedName.toString())
            self.tileMessage = .Main.nudgeCelebrationShareTileMessageTierWelcome(tier: tier.localizedName.toString())
        case .eliteRenewedLevel(_, let tier, _):
            self.tileTitle = .Main.nudgeCelebrationShareTileTitleTierRenewed(tier: tier.localizedName.toString())
            self.tileMessage = .Main.nudgeCelebrationShareTileMessageTierRenewed(tier: tier.localizedName.toString())
        }
    }
        
    var body: some View {
        let content = tileContent()
        
        VStack(spacing: 0) {
            HStack(space: .spaceLarge) {
                HStack(spacing: 0) {
                    Spacer()
                    Button {
                        dismiss()
                    } label: {
                        Image(icon: .system(type: .clear))
                    }.buttonStyle(.plain)
                        .accessibilityIdentifier("dismissButton")
                        .padding([.top, .trailing], with: .spaceXLarge)
                }
                
            }
            VStack(alignment: .leading, space: .spaceLarge) {
                Text(.Main.nudgeCelebrationShareTitle)
                    .textStyle(.titleSmall)
                if let message {
                    Text(message)
                        .textStyle(.bodySmall)
                }
                
                ScrollView(.vertical) {
                    content
                }
                
            }
            .padding(.horizontal, with: .spaceXLarge)
            .padding(.top, with: .spaceLarge)
            
            Spacer()
            HorizontalDivider()
            
            PrimaryButton(.Main.nudgeCelebrationShareCta) {
                let renderer = ImageRenderer(content: content)
                if let image = renderer.cgImage {
                    imageToShare = image
                }
            }
            .padding(.horizontal, with: .spaceXLarge)
            .padding(.top, with: .spaceLarge)
        }
        .foregroundStyle(.theme.text.default)
        .sheet(isPresented: Binding(get: {
            imageToShare != nil
        }, set: { newValue in
            imageToShare = nil
        })) {
            if let imageToShare {
                ShareSheet(
                    content: [UIImage(cgImage: imageToShare, scale: 1.0, orientation: .up)],
                    previewTitle: "Share The Excitement"
                )
            }
        }
    }
    
    @ViewBuilder
    func tileContent() -> some View {
        switch type {
            case .birthday(_, let tier):
                birthdayContent(tier: tier)
        case .eliteWelcomeLevel(userName: _, tier: let tier, _):
                tierContent(tier: tier)
        case .eliteRenewedLevel(_, let tier, _):
            tierContent(tier: tier)
        }
    }
    
    @ViewBuilder
    func birthdayContent(tier: LoyaltyTier) -> some View {
        VStack(spacing: 0) {
            VStack(alignment: .center, space: .spaceLarge) {
                Text(tileTitle)
                    .textStyle(.titleSmall)
                    .fixedSize(horizontal: false, vertical: true)
                    .multilineTextAlignment(.center)
                    .padding(.top, 120)
                Text(tileMessage)
                    .textStyle(.bodyLarge)
                    .fixedSize(horizontal: false, vertical: true)
                    .multilineTextAlignment(.center)
                LogoImage(logo: .marriottBonvoy, renderMode: .original)
                    .frame(height: 34)
                    .padding(.top, 40)
                    .padding(.bottom, with: .spaceXLarge)
            }
            .background(alignment: .topLeading) {
                    Image("birthday_confetti", bundle: .main)
                        .resizable()
                        .frame(maxWidth: .infinity)
                        .scaledToFit()
            }
            .frame(maxWidth: .infinity)
            .background(.theme.background.content)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
            
            
        }
        .padding(.top, 56)
        .padding(with: .spaceLarge)
        .overlay(alignment: .top) {
            Circle()
                .fill(tier.bannerGradient())
                .overlay(alignment: .topTrailing) {
                    Path { path in
                        path.move(to: CGPoint(x: 0, y: 0))
                        path.addLine(to: CGPoint(x: 190, y: 0))
                        path.addLine(to: CGPoint(x: 190, y: 212))
                        path.addLine(to: CGPoint(x: 121, y: 212))
                        path.closeSubpath()
                    }
                        .fill(.white)
                        .frame(width: 212, height: 212)
                        .opacity(0.1)
                        .blendMode(.softLight)
                        .offset(x: 22, y: 0)
                }
                .clipShape(Circle())
                .frame(width: 212, height: 212)
                .overlay(alignment: .center) {
                    Image("celebratory_badge", bundle: .main)
                        .resizable()
                        .foregroundStyle(.white)
                        .frame(width: 100, height: 100)
                }
                .scaleEffect(0.7, anchor: .top)
                .padding(.top, with: .spaceLarge)
                .zIndex(1)
        }
        .background(.theme.background.base)
        .padding(.vertical, with: .spaceLarge)
    }
    
    @ViewBuilder
    func tierContent(tier: LoyaltyTier) -> some View {
        VStack(alignment: .center) {
            Image("BonvoyLogo", bundle: .main)
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(height: 28)
                .padding(.top, with: .spaceLarge)
                .padding(.bottom, with: .demiXLarge)
            Text(tileTitle)
                .textStyle(.subtitleLarge)
                .multilineTextAlignment(.center)
                .padding(.bottom, with: .spaceLarge)
            Text(tileMessage)
                .textStyle(.bodyExtraSmall)
                .multilineTextAlignment(.center)
            Spacer()
        }
        .padding(.horizontal, with: .spaceLarge)
        .foregroundStyle(.theme.text.defaultInverse)
        .frame(width: 311, height: 216)
        .background {
            GradientCardBackground(colors: tier.bannerGradientColor)
        }
        .padding(.vertical, with: .spaceLarge)
    }
}

#Preview {
    CelebrationNotificationShareSheet(type: .birthday(userName: "Brittany", tier: .gold))
}

#Preview {
    CelebrationNotificationShareSheet(type: .eliteWelcomeLevel(userName: "Brittany", tier: .gold, memberRewardsNumber: "123"))
}
