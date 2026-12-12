//
//  CommunicationsPreferenceScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/28/25.
//

import SwiftUI
import CommonUI

// TODO: handling of push notifications is missing

struct CommunicationPreferencesScreen: View {
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    
    var body: some View {
        CommunicationPreferencesScreenContent(vm: CommunicationOptionsFormModel(service: loyaltyEnvironment))
    }
}
struct CommunicationPreferencesScreenContent: View {
    @Environment(\.snackbar) var snackbar
    @Environment(\.navControl) var navControl
    @Environment(\.colorTheme) var colorTheme
    @Bindable var viewModel: CommunicationOptionsFormModel
    
    init(vm: CommunicationOptionsFormModel) {
            self.viewModel = vm
    }
    
    var body: some View {
        TrackableScrollView(title: Localizable.communicationPreferencesTitle) {
            VStack(alignment: .leading, spacing: 0) {
                if viewModel.isLoading {
                    skeletonLoader
                } else if let settings = viewModel.current {
                    VStack(alignment: .leading, space: .spaceLarge) {
                        // MARK: - Account & Trip Notifications
                        Group {
                            accountTripNotifications
                            if viewModel.current?.accountNotifySMS != nil {
                                Toggle(String(localized: Localizable.smsToggleLabel), isOn: Binding(
                                    get: { settings.accountNotifySMS?.subscribed ?? false},
                                    set: { viewModel.current?.accountNotifySMS?.subscribed = $0 }
                                ))
                                .textStyle(.subtitleLarge)
                                .tint(colorTheme.uiElementsColor.switchTrackOn.colorValue)
                                .accessibilityIdentifier("accountSmsToggle")
                                HorizontalDivider()
                            }
                            if viewModel.current?.accountNotifyPush != nil {
                                Toggle(String(localized: Localizable.pushNotificationsToggleLabel), isOn: Binding(
                                    get: { settings.accountNotifyPush?.subscribed ?? false },
                                    set: { viewModel.current?.accountNotifyPush?.subscribed = $0 }
                                ))
                                .textStyle(.subtitleLarge)
                                .tint(colorTheme.uiElementsColor.switchTrackOn.colorValue)
                                .accessibilityIdentifier("pnsToggle")
                                HorizontalDivider()
                            }
                        }
                        
                        // MARK: - Marriott Group Offers and Marketing
                        Group {
                            marriottGroupOffersAndMarketing
                            if viewModel.current?.groupOffersEmail != nil {
                                ListSwitch(isOn: Binding(
                                    get: { settings.groupOffersEmail?.subscribed ?? false },
                                    set: { viewModel.current?.groupOffersEmail?.subscribed = $0 }
                                ), heading: Localizable.emailToggleLabel)
                                .textStyle(.subtitleLarge)
                                .accessibilityElement(children: .contain)
                                .accessibilityIdentifier("emailToggle")
                                HorizontalDivider()
                            }
                            if viewModel.current?.groupOffersSMS != nil {
                                ListSwitch(isOn: Binding(
                                    get: { settings.groupOffersSMS?.subscribed ?? false },
                                    set: { viewModel.current?.groupOffersSMS?.subscribed = $0 }
                                ), heading: Localizable.smsToggleLabel )
                                .textStyle(.subtitleLarge)
                                .accessibilityElement(children: .contain)
                                .accessibilityIdentifier("marketingSmsToggle")
                                HorizontalDivider()
                            }
                            if viewModel.current?.groupOffersPostal != nil {
                                ListSwitch(isOn: Binding(
                                    get: { settings.groupOffersPostal?.subscribed ?? false },
                                    set: { viewModel.current?.groupOffersPostal?.subscribed = $0 }
                                ), heading: Localizable.postalMailToggleLabel)
                                .textStyle(.subtitleLarge)
                                .accessibilityElement(children: .contain)
                                .accessibilityIdentifier("postalMailToggle")
                                HorizontalDivider()
                            }
                            if viewModel.current?.groupOffersPush != nil {
                                ListSwitch(isOn: Binding(
                                    get: { settings.groupOffersPush?.subscribed ?? false },
                                    set: { viewModel.current?.groupOffersPush?.subscribed = $0 }
                                ), heading: Localizable.pushNotificationsToggleLabel)
                                .textStyle(.subtitleLarge)
                                .accessibilityElement(children: .contain)
                                .accessibilityIdentifier("marketingPnsToggle")
                            }
                        }
                    }
                    .background(.theme.background.content)
                    .appMargin()
                    .padding(.vertical, SpaceToken.demiXLarge.size)
                    
                    VStack(alignment: .leading, space: .spaceLarge) {
                        if viewModel.current?.miscAuthorizedLicenseEmail != nil {
                            ListSwitch(isOn: Binding(
                                get: { settings.miscAuthorizedLicenseEmail?.subscribed ?? false },
                                set: { viewModel.current?.miscAuthorizedLicenseEmail?.subscribed = $0 }
                            ), heading: Localizable.miscAuthorizedLicenseTitle, bodyText: Localizable.miscAuthorizedLicenseDescription)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("authorizedLicenseEmailToggle")
                        }
                        if viewModel.current?.miscTargetedAdvertising != nil {
                            ListSwitch(isOn: Binding(
                                get: { settings.miscTargetedAdvertising ?? false },
                                set: { viewModel.current?.miscTargetedAdvertising = $0 }
                            ), heading: Localizable.miscTargetedAdvertisingTitle, bodyText: Localizable.miscTargetedAdvertisingDescription)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("targetedAdvertisingToggle")
                        }
                        if viewModel.current?.miscShareOpinion != nil {
                            ListSwitch(isOn: Binding(
                                get: { settings.miscShareOpinion?.subscribed ?? false },
                                set: { viewModel.current?.miscShareOpinion?.subscribed = $0 }
                            ), heading: Localizable.miscShareOpinionTitle, bodyText: Localizable.miscShareOpinionDescription)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("shareOpinionToggle")
                        }
                        if viewModel.current?.miscPersonalization != nil {
                            ListSwitch(isOn: Binding(
                                get: { !(settings.miscPersonalization ?? true) },
                                set: { viewModel.current?.miscPersonalization = !$0 }
                            ), heading: Localizable.miscPersonalizationTitle, bodyText: Localizable.miscPersonalizationDescription)
                            .accessibilityElement(children: .contain)
                            .accessibilityIdentifier("personalizationToggle")
                        }
                    }
                    .padding(.vertical, SpaceToken.demiXLarge.size)
                    .background(.theme.background.base)
                    .appMargin()
                }
            }
        }
        .tint(.primary)
        .frame(maxWidth: .infinity)
        .bottomActionOverlay(PreferencesRadioSelectionScreen.Localizable.saveButton, isLoading: viewModel.isLoading || viewModel.isCTALoading) {
            Task {
                do {
                    try await viewModel.save()
                    navControl.pop()
                } catch {
                    snackbar.show(message: String(localized: Localizable.defaultAPIError), icon: Icon.system(type: .alert), style: .error, duration: .interactive, actions: [.dismiss])
                }
            }
        }
        .hideBonvoyTabBar()
        .task {
            try? await viewModel.load()
        }
    }
    
    // MARK: - View Builders
    
    @ViewBuilder
    var accountTripNotifications: some View {
        VStack(alignment: .leading, space: .spaceMedium) {
            Text(String(localized: Localizable.accountNotificationsTitle))
                .textStyle(.overline)
                .textCase(.uppercase)
                .foregroundStyle(.theme.text.alternate)
                .accessibilityIdentifier("accountTripNotificationsTitle")
            
            Text(String(localized: Localizable.accountNotificationsBody))
                .textStyle(.bodySmall)
                .fixedSize(horizontal: false, vertical: true)
                .accessibilityIdentifier("accountTripNotificationsBody")
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
    
    @ViewBuilder
    var marriottGroupOffersAndMarketing: some View {
        VStack(alignment: .leading, space: .spaceMedium) {
            Text(String(localized: Localizable.marriottGroupOffersTitle))
                .textStyle(.overline)
                .textCase(.uppercase)
                .foregroundStyle(.theme.text.alternate)
                .accessibilityIdentifier("marriottGroupOffersTitle")
            
            Text(String(localized: Localizable.marriottGroupOffersBody))
                .textStyle(.bodySmall)
                .fixedSize(horizontal: false, vertical: true)
                .accessibilityIdentifier("marriottGroupOffersBody")
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
    
    @ViewBuilder
    var skeletonLoader: some View {
        VStack(space: .demiXLarge) {
            accountTripNotifications
            SkeletonText(length: .full)
            HorizontalDivider()
            SkeletonText(length: .full)
            marriottGroupOffersAndMarketing
            ForEach(0..<6) { index in
                SkeletonText(length: .full)
                if index < 6 {
                    HorizontalDivider()
                }
            }
        }
        .padding(.vertical, SpaceToken.demiXLarge.size)
        .appMargin()
    }
    
    struct Localizable {
        
        static var communicationPreferencesTitle: LocalizedStringResource {
            .init(
                "communication_preferencse_title",
                defaultValue: "Communication Preferences",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Sms label"
            )
        }
        
        static var smsToggleLabel: LocalizedStringResource {
            .init(
                "communication_sms_label",
                defaultValue: "SMS/Text Message",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Sms label"
            )
        }
        
        static var pushNotificationsToggleLabel: LocalizedStringResource {
            .init(
                "communication_push_notifications_label",
                defaultValue: "Push Notifications",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Push Notifications label"
            )
        }
        
        static var emailToggleLabel: LocalizedStringResource {
            .init(
                "communication_email_label",
                defaultValue: "Email",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Email label"
            )
        }
        
        static var postalMailToggleLabel: LocalizedStringResource {
            .init(
                "communication_postal_mail_label",
                defaultValue: "Postal Mail",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Postal Mail label"
            )
        }
        
        static var shareYourOpinionTitle: LocalizedStringResource {
            .init(
                "communication_share_your_opinion_title",
                defaultValue: "Share Your Opinion",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Share Your Opinion title"
            )
        }
        
        static var shareYourOpinionBody: LocalizedStringResource {
            .init(
                "communication_share_your_opinion_body",
                defaultValue: "Help shape our future. Share your opinion on existing new initiatives (excludes satisfaction surveys about hotel stays and events).",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Share Your Opinion body"
            )
        }
        
        static var personalizedStayTitle: LocalizedStringResource {
            .init(
                "communication_personalized_stay_title",
                defaultValue: "Personalized Stays",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Personalized Stays title"
            )
        }
        
        static var personalizedStayBody: LocalizedStringResource {
            .init(
                "communication_personalized_stay_body",
                defaultValue: "Consent for Marriott Group to use my preferences for personalized services.",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Personalized Stays body"
            )
        }
        
        static var languagePreferenceInput: LocalizedStringResource {
            .init(
                "communication_language_pref_input",
                defaultValue: "Language Preference",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Language Preference input"
            )
        }
        
        static var languagePreferenceBody: LocalizedStringResource {
            .init(
                "communication_language_pref_body",
                defaultValue: "We’ll do our best to honor your preferences, but you may occassionally hear from us in English.",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Language Preference body"
            )
        }
        
        static var accountNotificationsTitle: LocalizedStringResource {
            .init(
                "communication_account_notifications_title",
                defaultValue: "Account & Trip Notifications",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Account & Trip Notifications title"
            )
        }
        
        static var accountNotificationsBody: LocalizedStringResource {
            .init(
                "communication_account_notification_body",
                defaultValue: "Receive account notifications and trip alerts, including points earned, room readiness, check-in/out, and more, alongside email notifications.",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Account & Trip Notifications body"
            )
        }
        
        static var marriottGroupOffersTitle: LocalizedStringResource {
            .init(
                "communication_marriott_group_offers_title",
                defaultValue: "Marriott group offers and marketing",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Marriott group offers and marketing title"
            )
        }
        
        static var marriottGroupOffersBody: LocalizedStringResource {
            .init(
                "communication_marriott_group_offers_body",
                defaultValue: "Receive personalized communications, including offers, details about promotions, and travel-related products.",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Account & Trip Notifications body"
            )
        }
        
        static var miscAuthorizedLicenseTitle: LocalizedStringResource {
            .init(
                "communication_marriott_misc_auth_licenses_title",
                defaultValue: "Select Authorized Licensees Offers and Marketing",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Authorized Licenses Title"
            )
        }
        
        static var miscAuthorizedLicenseDescription: LocalizedStringResource {
            .init(
                "communication_marriott_misc_auth_licenses_description",
                defaultValue: "The Marriott Group can share my personal data with Select Authorized Licensees, as defined in the Global Privacy Statement, so I may receive offers and marketing.",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Authorized Licenses Description"
            )
        }
        
        static var miscTargetedAdvertisingTitle: LocalizedStringResource {
            .init(
                "communication_marriott_misc_targeted_advertising_title",
                defaultValue: "Interest-Based Ads",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Targeted Advertising Title"
            )
        }
        
        static var miscTargetedAdvertisingDescription: LocalizedStringResource {
            .init(
                "communication_marriott_misc_targeted_advertising_description",
                defaultValue: "Interest-based ads from Marriott and Advertising Partners on Marriott channels and Advertising Partners' platforms.",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Targeted Advertising Description"
            )
        }
        
        static var miscShareOpinionTitle: LocalizedStringResource {
            .init(
                "communication_marriott_misc_share_opinion_title",
                defaultValue: "Share Your Opinion",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Share Opinion"
            )
        }
        
        static var miscShareOpinionDescription: LocalizedStringResource {
            .init(
                "communication_marriott_misc_share_opinion_description",
                defaultValue: "Help shape our future. Share your opinion on exciting new initiatives (excludes satisfaction surveys about hotels stays and events).",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Share Opinion"
            )
        }
        
        static var miscPersonalizationTitle: LocalizedStringResource {
            .init(
                "communication_marriott_misc_personalization_title",
                defaultValue: "Personalized Stay Experience",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Personalization"
            )
        }
        
        static var miscPersonalizationDescription: LocalizedStringResource {
            .init(
                "communication_marriott_misc_personalization_description",
                defaultValue: "The Marriott Group can use my preference information to provide personalized services.",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - Personalization"
            )
        }
        
        static var defaultAPIError: LocalizedStringResource {
            .init(
                "communication_marriott_default_api_error",
                defaultValue: "This service is temporarily unavailable, but we're on it. Please try again later.",
                table: "Preferences",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Communications Preference - API Error Message"
            )
        }
    }
}

#Preview(traits: .english, .loyalty) {
    NavigationStack {
        CommunicationPreferencesScreenContent(vm: CommunicationOptionsFormModel(service: MockPreferencesService()))
    }
}
