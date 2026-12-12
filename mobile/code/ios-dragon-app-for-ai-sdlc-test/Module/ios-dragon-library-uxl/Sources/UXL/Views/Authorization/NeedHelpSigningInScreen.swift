//
//  NeedHelpSigningInScreen.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 12/19/24.
//

import SwiftUI
import CommonUI
import Common

enum NeedHelpSigningInLinks: Hashable {
    case forgotPassword
    case forgotMemberNumber
    case visitHelpCenter
}

struct NeedHelpSigningInScreen: View {
    @Environment(\.dismiss) var dismiss
    @Environment(\.appConfig) var appConfig
    @State var showPhoneAlerts: Bool = false
    
    var numberPlaceholder: String {
        appConfig.phoneNumber(for: .rewardsLoginHelp, locale: "CN") ?? "400 688 9889"
    }
    
    private var formattedSupportPhone: String {
        PhoneNumberFormatter.formatForDisplay(numberPlaceholder, countryCode: "CN")
    }
    
    public var body: some View {
        VStack {
            VStack(alignment: .leading, space: .spaceMedium) {
                NavigationLink(value: NeedHelpSigningInLinks.forgotPassword) {
                    LinkListItem(type: .large,
                                 headline: .NeedHelp.needHelpForgotPasswordTitle,
                                 secondary: .NeedHelp.needHelpForgotPasswordSubtitle)
                    .multilineTextAlignment(.leading)
                }
                .accessibilityIdentifier("forgotPwRow")
                
                NavigationLink(value: NeedHelpSigningInLinks.forgotMemberNumber) {
                    LinkListItem(type: .large,
                                 headline: .NeedHelp.needHelpForgotMemberNumberTitle,
                                 secondary: .NeedHelp.needHelpForgotMemberNumberSubtitle)
                    .multilineTextAlignment(.leading)
                }
                .trackInteractionAnalytics(for: .onTap, {
                    UXLAnalytics.SignInModal.forgetMemberIDCTA
                })
                .accessibilityIdentifier("forgotMemberRow")
                
                Button {
                    self.showPhoneAlerts.toggle()
                } label: {
                    LinkListItem(type: .large,
                                 headline: .NeedHelp.needHelpEmailTitle,
                                 secondary: .NeedHelp.needHelpEmailSubtitle(formattedSupportPhone),
                                 showNavLink: false,
                                 trailingIcon: .system(type: .phone),
                                 noDivider: true)
                    .multilineTextAlignment(.leading)
                }
                .padding(0)
                .accessibilityIdentifier("forgotEmailRow")
                
            }
            .padding(.vertical, with: .spaceLarge)
            .background(.theme.background.content)
            
            VStack(alignment: .leading, spacing: 0){
                Text(.NeedHelp.needMoreHelpText)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                    .accessibilityIdentifier("needMoreHelpText")
                CustomerSupportLinListItem(showDivider: false)
                    .accessibilityIdentifier("helpButton")
            }
            .padding(.vertical, with: .spaceLarge)
            .background(.theme.background.base)
        }
        .appMargin()
        .scaffold(largeTitle: LocalizedStringResource.NeedHelp.needHelpTitle.toString())
        .background(.theme.background.base)
        .phoneNumberCallDialog(
            Text(LocalizedStringResource.NeedHelp.callPhoneNumberAlertTitle(formattedSupportPhone).toString()),
            isPresented: $showPhoneAlerts,
            phoneNumbers: [numberPlaceholder],
            countryCode: "CN"
        )
        .navigationDestination(for: NeedHelpSigningInLinks.self) { dest in
            switch dest {
            case .forgotPassword:
                ResetPasswordScreen()
            case .forgotMemberNumber:
                LookUpMemberNumberScreen()
            case .visitHelpCenter:
                Text("Web Lookup")
            }
        }
    }
}

#Preview {
    BonvoyNavigationStack {
        NeedHelpSigningInScreen()
    }
    .previewLocale()
}
