//
//  AmbassadorSummaryView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/14/24.
//

import SwiftUI
import CommonUI
import Common

struct AmbassadorSummaryView: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.appConfig) var appConfig
    
    var contactInfo: AmbassadorContactInfo? = nil
    var eliteSupportPhoneNumber: String? = nil
    
    var body: some View {
        StandardCard(cardType: .type3) {
            
            VStack(alignment: .leading, space: .demiXLarge) {
                Text(LocalizedStringResource("Ambassador Service", bundle: .atURL(Bundle.module.bundleURL)))
                    .textStyle(.subtitleLarge)
                    .accessibilityIdentifier("ambassadorServiceLabel")
                
                VStack(space: .spaceLarge) {
                    if let contactInfo = contactInfo {
                        AmbassadorPhoneTree(
                            title: LocalizedStringResource(stringLiteral: contactInfo.name ?? ""),
                            subTitle1: LocalizedStringResource("Personal Ambassador", bundle: .atURL(Bundle.module.bundleURL)),
                            subTitle2: contactInfo.workSchedule,
                            phoneNumber: contactInfo.phoneNumber,
                            emailAddress: contactInfo.emailAddress
                        )
                    } else {
                        StandardCard(cardType: .type2) {
                            VStack(alignment: .leading, space: .spaceMedium) {
                                Text(LocalizedStringResource("Personal Ambassador", bundle: .atURL(Bundle.module.bundleURL)))
                                    .textStyle(.subtitleMedium)
                                    .accessibilityIdentifier("personalAmbassadorLabel")
                                
                                Text(LocalizedStringResource("We're sorry, contact details are not currently available. Please check back later.", bundle: .atURL(Bundle.module.bundleURL)))
                                    .textStyle(.bodySmall)
                                    .accessibilityIdentifier("personalAmbassadorUnavailable")
                            }
                            .padding(with: .spaceLarge)
                            .background(.theme.background.content)
                            .frame(maxWidth: .infinity)
                        }
                    }
                    
                    if let phoneNumber = appConfig.phoneNumber(for: .rewardsMainTollFreeAmbassador, locale: "CN", loyaltyTier: .ambassador) {
                        AmbassadorPhoneTree(
                            title: LocalizedStringResource("Anytime Ambassador Team", bundle: .atURL(Bundle.module.bundleURL)),
                            subTitle1: LocalizedStringResource("Available 24/7", bundle: .atURL(Bundle.module.bundleURL)),
                            phoneNumber:  phoneNumber,
                            phoneNumberLabel: LocalizedStringResource("Call Toll-Free", bundle: .atURL(Bundle.module.bundleURL)),
                            emailAddress: "ambassador.service@marriott.com",
                            emailAddressLabel: LocalizedStringResource("Email Us", bundle: .atURL(Bundle.module.bundleURL)),
                            showDetails: contactInfo == nil
                        )
                    }
             
                }
            }
            .foregroundStyle(.theme.text.default)
            .padding(.vertical, with: .demiXLarge)
            .padding(.horizontal, with: .spaceXLarge)
        }
        
    }
}


struct AmbassadorPhoneTree: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.openURL) private var openURL
    var title: LocalizedStringResource
    var subTitle1: LocalizedStringResource
    var subTitle2: String?
    
    var phoneNumber: String?
    var phoneNumberLabel: LocalizedStringResource?
    var emailAddress: String?
    var emailAddressLabel: LocalizedStringResource?
    
    @State var showDetails: Bool = false
    @State var showPhoneActionSheet: Bool = false
    
    var icon: Icon {
        showDetails ? .system(type: .arrow_down) : .system(type: .arrow_right)
    }
    
    var body: some View {
        StandardCard(cardType: .type1) {
            VStack(spacing: 0) {
                Button {
                    withAnimation {
                        showDetails.toggle()
                    }
                } label: {
                    HStack(alignment: .center) {
                        VStack(alignment: .leading, space: .spaceMedium) {
                            Text(title)
                                .textStyle(.subtitleMedium)
                                .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                                .accessibilityIdentifier("ambassadorTitle")
                            Text(subTitle1)
                                .textStyle(.labelExtraSmall)
                                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                                .accessibilityIdentifier("ambassadorSubtitle1")
                            if !showDetails, let subTitle2 = subTitle2 {
                                Text(subTitle2)
                                    .textStyle(.bodySmall)
                                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                                    .accessibilityIdentifier("ambassadorSubtitle2")
                            }
                        }
                        
                        Spacer()
                        Image(icon: .system(type: .arrow_right))
                            .rotationEffect(.degrees(showDetails ? 90 : 0))
                            .accessibilityIdentifier("ambassadorChevron")
                    }
                }
                .safeAreaPadding()
                .accessibilityIdentifier("ambassadorInfo")
                
                if showDetails {
                    Divider()
                        .transition(.opacity)
                    
                    cta(icon: .system(type: .phone), label: phoneNumberLabel ?? LocalizedStringResource("Call \(title)")) {
                        showPhoneActionSheet = true
                    }
                    .accessibilityIdentifier("callAmbassador")
                    HorizontalDivider()
                    cta(icon: .system(type: .mail), label: emailAddressLabel ?? LocalizedStringResource("Email \(title)")) {
                        UIApplication.openEmail(emailAddress)
                    }
                    .accessibilityIdentifier("emailAmbassador")
                }
            }
            
        }
        .tint(colorTheme.textColor.defaultText.colorValue)
        .confirmationDialog("", isPresented: $showPhoneActionSheet, titleVisibility: .hidden) {
            if let phoneNumber {
                Button(
                    String(localized: LocalizedStringResource("Call", bundle: .atURL(Bundle.module.bundleURL)))
                    + " \(PhoneNumberFormatter.formatForDisplay(phoneNumber))"
                ) {
                    openURL.call(phoneNumber)
                }
                .accessibilityIdentifier("callButton")
            }
            Button(String(localized: LocalizedStringResource("Cancel", bundle: .atURL(Bundle.module.bundleURL))), role: .cancel) {}
                .accessibilityIdentifier("cancelCallButton")
        }
    }
    
    @ViewBuilder
    func cta(icon: Icon, label: LocalizedStringResource, onClick: @escaping () -> Void) -> some View {
        Button {
            onClick()
        } label: {
            HStack(alignment: .center, spacing: SpaceToken.spaceLarge.size) {
                Image(icon: icon)
                    .resizable()
                    .aspectRatio(1.0, contentMode: .fit)
                    .frame(height: 16)
                    .accessibilityIdentifier("contactAmbassadorIcon")
                Text(label)
                    .textStyle(.subtitleSmall)
                    .accessibilityIdentifier("contactAmbassador")
                Spacer()
                Image(icon: .system(type: .arrow_right))
                    .accessibilityIdentifier("contactAmbassadorChevron")
            }
        }
        .safeAreaPadding()
        .frame(alignment: .top)
        .clipped()
        .transition(.opacity)
    }
}

#Preview("Ambassador Summary View", traits: .english) {
    AmbassadorSummaryView(
        contactInfo: AmbassadorContactInfo(emailAddress: "Tom_Lewinston@marriott.com", name: "Tom Lewinston", phoneNumber: "+12345678901", workSchedule: "6am to 6pm")
    )
}
