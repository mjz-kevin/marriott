//
//  MemberSupportScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/16/25.
//

import SwiftUI
import CommonUI

struct MemberSupportScreen: View {
    @Environment(LoyaltyEnvironment.self) var environment
    @Environment(\.appConfig) var appConfig
    @Environment(\.colorTheme) var colorTheme
    
    var body: some View {
        TrackableScrollView(title: Settings.Localizable.memberSupport) {
            VStack {
                if environment.currentTier == .ambassador {
                    AmbassadorService()
                }
                if let urlString: String = appConfig.link(for: .contactMemberSupportUrl, locale: "zh") {
                    WebNavListLink(.Settings.memberSupportVisitHelpCenter, link: .externalWebView(url: urlString))
                        .accessibilityIdentifier("visitHelpCenterButton")
                }
            }
            .safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
        }
        .tint(colorTheme.textColor.defaultText.colorValue)
        .background {
            colorTheme.backgroundColor.contentBackground.colorValue
                .ignoresSafeArea()
        }
        .hideBonvoyTabBar()
    }
}

struct AmbassadorService: View {
    @Environment(LoyaltyEnvironment.self) var environment
    @Environment(\.appConfig) var appConfig
    
    var body: some View {
        VStack(alignment: .leading, space: .spaceLarge) {
            Text(.Settings.memberSupportAmbassadorTitle)
                .textStyle(.overline)
                .accessibilityIdentifier("ambassadorServiceLabel")
            if let personalSupportInfo = personalSupportInfo {
                AmbassadorSupportTile(ambassadorSupportInfo: personalSupportInfo, showDetails: personalSupportInfo.showDetails)
            } else {
                StandardCard(cardType: .type2) {
                    VStack(alignment: .leading, space: .spaceMedium) {
                        Text(.Settings.memberSupportAmbassadorPersonalServiceSubtitle)
                            .textStyle(.subtitleMedium)
                            .accessibilityIdentifier("personalAmbassadorLabel")
                        Text(.Settings.memberSupportAmbassadorPersonalServiceUnavailableMessage)
                            .textStyle(.bodySmall)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .accessibilityIdentifier("personalAmbassadorUnavailable")
                    }
                    .padding(with: .spaceLarge)
                    .foregroundStyle(.theme.text.default)
                }
            }
            AmbassadorSupportTile(ambassadorSupportInfo: anytimeSupportInfo)
        }
        .task {
            try? await environment.fetchAmbassdorContactPhoneInfo()
        }
    }
    
    var personalSupportInfo: AmbassadorSupportInfo? {
        guard let info = environment.guestInformation?.loyaltyInformation.rewards.ambassadorContactInfo else {
            return nil
        }
        
        if let emailAddress = info.emailAddress, let phoneNumber = info.phoneNumber, let name = info.name {
            return AmbassadorSupportInfo(
                title: name,
                subtitle1: .Settings.memberSupportAmbassadorPersonalServiceSubtitle,
                subtitle2: info.workSchedule,
                phoneNumberLabel: .Settings.memberSupportAmbassadorPhoneLabel(name),
                phoneNumber: phoneNumber,
                emailAddressLabel: .Settings.memberSupportAmbassadorEmailLabel(name),
                emailAddress: emailAddress
            )
        } else {
            return nil
        }
    }
    
    var anytimeSupportInfo: AmbassadorSupportInfo {
        return AmbassadorSupportInfo(
            title: String(localized: .Settings.memberSupportAmbassadorAnytimeServiceTitle),
            subtitle1: .Settings.memberSupportAmbassadorAnytimeServiceSubtitle,
            phoneNumberLabel: .Settings.memberSupportAmbassadorAnytimeServicePhoneLabel,
            phoneNumber: appConfig.phoneNumber(for: .rewardsMainTollFreeAmbassador, locale: "CN")?.nilIfBlank() ?? appConfig.phoneNumber(for: .rewardsMainDirectAmbassador, locale: "CN") ?? environment.ambassadorContactPhoneNumber,
            emailAddressLabel: .Settings.memberSupportAmbassadorAnytimeServiceEmailLabel,
            emailAddress: "ambassador.service@marriott.com",
            showDetails: personalSupportInfo == nil
        )
    }
}

struct AmbassadorSupportTile: View {
    var ambassadorSupportInfo: AmbassadorSupportInfo
    @State var showDetails: Bool = true
    @Environment(\.openURL) private var openURL
    
    var body: some View {
        StandardCard(cardType: .type2) {
            VStack(alignment: .leading, spacing: 0) {
                HStack(alignment: .center, spacing: 0) {
                    VStack(alignment: .leading, space: .spaceSmall) {
                        Text(ambassadorSupportInfo.title)
                            .textStyle(.subtitleMedium)
                            .accessibilityIdentifier("ambassadorTitle")
                        Text(ambassadorSupportInfo.subtitle1)
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                            .accessibilityIdentifier("ambassadorSubtitle1")
                        if !showDetails, let subtitle2 = ambassadorSupportInfo.subtitle2 {
                            Text(subtitle2)
                                .textStyle(.bodySmall)
                                .padding(.top, with: .spaceMedium)
                                .accessibilityIdentifier("ambassadorSubtitle2")
                        }
                    }
                    Spacer()
                    Image.icon(.system(type: showDetails ? .arrow_down : .arrow_right))
                        .accessibilityIdentifier("ambassadorChevron")
                }
                .padding(with: .spaceLarge)
                
                if showDetails {
                    HorizontalDivider()
                    Button(action: {
                        openURL.call(ambassadorSupportInfo.phoneNumber)
                    }) {
                        LinkListItem(
                            type: .small,
                            headline: ambassadorSupportInfo.phoneNumberLabel,
                            leadingIcon: .system(type: .phone),
                            showNavLink: true,
                            noDivider: true
                        )
                        .padding([.leading, .trailing], with: .spaceLarge)
                    }
                    .accessibilityIdentifier("callAmbassador")
                    
                    HorizontalDivider()
                    Button(action: {
                        UIApplication.openEmail(ambassadorSupportInfo.emailAddress)
                    }) {
                        LinkListItem(
                            type: .small,
                            headline: ambassadorSupportInfo.emailAddressLabel,
                            leadingIcon: .system(type: .mail),
                            showNavLink: true,
                            noDivider: true
                        )
                        .padding([.leading, .trailing], with: .spaceLarge)
                    }
                    .accessibilityIdentifier("emailAmbassador")
                }
            }
            .foregroundStyle(.theme.text.default)
            .frame(maxWidth: .infinity)
        }
        
        .onTapGesture {
            showDetails.toggle()
        }
    }
}

struct AmbassadorSupportInfo {
    var title: String
    var subtitle1: LocalizedStringResource
    var subtitle2: String?
    var phoneNumberLabel: LocalizedStringResource
    var phoneNumber: String
    var emailAddressLabel: LocalizedStringResource
    var emailAddress: String
    var showDetails: Bool = false
}

#Preview("Member Support Screen", traits: .english, .loyalty) {
    NavigationStack {
        MemberSupportScreen()
            .navigationDestination(WebNav.self)
    }
}

#Preview("Ambassador Support Tile", traits: .english, .loyalty) {
    AmbassadorSupportTile(
        ambassadorSupportInfo: AmbassadorSupportInfo(
            title: "Tom Lewiston",
            subtitle1: "Personal Ambassador",
            subtitle2: "Mon - Wed (8:00 AM - 5:00 PM EST)",
            phoneNumberLabel: "Call Toll-Free",
            phoneNumber: "400-688-9886",
            emailAddressLabel: "Email Us",
            emailAddress: "support@marriott.com"
        ),
        showDetails: true
    )
    .appMargin()
}

