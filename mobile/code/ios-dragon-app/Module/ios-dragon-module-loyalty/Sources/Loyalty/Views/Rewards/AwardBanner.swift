//
//  AwardBanner.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/18/25.
//

import SwiftUI
import CommonUI




struct AwardBanner: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(LoyaltyEnvironment.self) var environment
    let award: Award
    @Binding var showAwardSheet: Bool
    var icon: Icon { award.type.icon }

    var expiresDate: String { DateFormatter.localizedString(from: award.expires, dateStyle: .short, timeStyle: .none) }
    // TODO: - Figure out the time for expiration warning
    var expiresSoon: Bool { award.expires < Date().addingTimeInterval(3600 * 24 * 7) }
    var expiresDateColor: Color { colorTheme.textColor.attentionText.colorValue }

    
    var body: some View {
        Button {
            showAwardSheet.toggle()
        } label: {
            StandardCard(cardType: .type1) {
                HStack {
                    Rectangle()
                        .fill(colorTheme.backgroundColor.baseBackground.colorValue)
                        .frame(width: 48, height: 48, alignment: .center)
                        .cornerRadius(14)
                    
                        .overlay(
                            RoundedRectangle(cornerRadius: 14)
                                .inset(by: 0.5)
                                .stroke(colorTheme.borderColor.cardBorderDefault.colorValue, lineWidth: 0.1)
                        )
                        .blur(radius: 0.1)
                        .shadow(color: .black.opacity(0.07), radius: 0.5, x: 0, y: 0)
                        .overlay(alignment: .center) {
                            Image.icon(icon)
                                .resizable()
                                .padding(with: .spaceDemiLarge)
                                .foregroundStyle(environment.currentTier?.highlightColor() ?? LoyaltyTier.member.highlightColor())
                                .accessibilityIdentifier("awardIcon")
                        }
                    VStack(alignment: .leading, space: .spaceSmall) {
                        Text(award.name)
                            .textStyle(.subtitleSmall)
                            .foregroundStyle(.theme.text.default)
                            .multilineTextAlignment(.leading)
                            .accessibilityIdentifier("awardName")
                        HStack(space: .spaceSmall) {
                            if expiresSoon {
                                // Warning exclamation icon
                                Image(systemName: "exclamationmark.triangle")
                                    .resizable()
                                    .frame(width: .spaceRole.iconSmall, height: .spaceRole.iconSmall)
                                    .foregroundStyle(expiresDateColor)
                                    .accessibilityIdentifier("awardsExpiringImage")
                            }
                            Text(LocalizedStringResource.Rewards.awardInfoExpiresDate(expiresDate))
                                .textStyle(.bodyExtraSmall)
                                .foregroundStyle(expiresSoon ? expiresDateColor : colorTheme.textColor.alternateText.colorValue)
                                .accessibilityIdentifier("awardsExpirationDate")
                            
                        }
                        
                    }
                    Spacer()
                }
                .padding(with: .spaceLarge)
            }
        }
        .accessibilityIdentifier("awardBanner")
        
    }
    
}

#Preview(traits: .loyalty, .english) {
    NavigationStack {
        AwardBanner(award: .sample, showAwardSheet: .constant(false))
            .appMargin()
    }
    .tint(LoyaltyTier.platinum.tintColor())
}
