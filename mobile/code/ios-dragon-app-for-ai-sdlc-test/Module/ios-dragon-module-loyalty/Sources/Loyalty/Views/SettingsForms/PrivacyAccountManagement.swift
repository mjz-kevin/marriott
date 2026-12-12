//
//  PrivacyAccountManagement.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/16/25.
//

import SwiftUI
import CommonUI


enum PrivacyAccountManagementRoutes: Hashable, NavigationDestination {
    case termsAndConditions
    case cancelOrDeleteAccount
    case personalizedRecommendation
    case privacyStatement
    
    var view: some View {
        switch self {
        case .termsAndConditions:
            TermsAndConditionsScreen()
        case .cancelOrDeleteAccount:
            CancelOrDeleteAccountScreen()
        case .personalizedRecommendation:
            PersonalizedRecommendationScreen()
        case .privacyStatement:
            PrivacyStatementScreen()
        }
    }
}

struct PrivacyAccountManagementScreen: View {
    @Environment(LoyaltyEnvironment.self) var environment
    @Environment(\.appConfig) var appConfig
    
    @State var dataPrivacyCenterUrl: URL? = nil
    @AppStorage("dataPrivacyCenterVisited") var dataPrivacyCenterVisited: Bool = false
    
    var body: some View {
        TrackableScrollView(title: Settings.Localizable.privacyAccountManagement) {
            VStack(alignment: .leading, spacing: 0) {
                privacyContents
                privacyCenterContents
                termsAndConditions
                cancelOrDeleteAccount
                personalizedRecommendation
            }
            .allowsTightening(true)
            .buttonStyle(.navStyle)
            .padding(.top, with: .spaceLarge)
            .appMargin()
            .navigationDestination(for: PrivacyAccountManagementRoutes.self) { $0.view }
        }
        .hideBonvoyTabBar()
    }
    
    var privacyContents: some View {
        NavigationLink(value: PrivacyAccountManagementRoutes.privacyStatement) {
            LinkListItem(headline: Localizable.privacyStatement)
        }
        .accessibilityIdentifier("privacyStatement")
    }
    
    var privacyCenterContents: some View {
        Button(action: {
            dataPrivacyCenterVisited = true
            environment.navigationControl.push(WebNav.externalWebView(url: appConfig.link(for: .regionChinaPrivacyExcludeCNUrl) ?? ""))
        }) {
            LinkListItem(headline: Localizable.dataPrivacyCenter, showMarker: !dataPrivacyCenterVisited)
        }
        .accessibilityIdentifier("privacyCenter")
    }
    
    var termsAndConditions: some View {
        NavigationLink(value: PrivacyAccountManagementRoutes.termsAndConditions) {
            LinkListItem(headline: Localizable.termsAndConditions)
        }
        .accessibilityIdentifier("termsAndConditions")
    }
    
    var cancelOrDeleteAccount: some View {
        NavigationLink(value: PrivacyAccountManagementRoutes.cancelOrDeleteAccount) {
            LinkListItem(headline: Localizable.cancelOrDeleteAccount)
        }
        .accessibilityIdentifier("cancelOrDeleteAccount")
    }
    
    var personalizedRecommendation: some View {
        NavigationLink(value: PrivacyAccountManagementRoutes.personalizedRecommendation) {
            LinkListItem(headline: Localizable.personalizedRecommendation, noDivider: true)
        }
        .accessibilityIdentifier("personalizedRecommendation")
    }
}

extension PrivacyAccountManagementScreen {
    
    struct Localizable {
        
        static var privacyStatement: LocalizedStringResource {
            .init(
                "privacy_your_privacy_statement",
                defaultValue: "Abstract of Chinese Mainland Privacy Statement",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Privacy Management - Privacy Statement"
            )
        }
        
        static var dataPrivacyCenter: LocalizedStringResource {
            .init(
                "privacy_data_privacy_center_label",
                defaultValue: "Data Privacy Center",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Privacy Management Data Privacy Center label"
            )
        }
        
        static var termsAndConditions: LocalizedStringResource {
            .init(
                "privacy_terms_and_conditions_label",
                defaultValue: "Terms & Conditions",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Privacy Management Terms & Conditions label"
            )
        }
        
        static var cancelOrDeleteAccount: LocalizedStringResource {
            .init(
                "privacy_cancel_or_delete_account_label",
                defaultValue: "Cancel or Delete Account",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Privacy Management Cancel or Delete Account label"
            )
        }
        
        static var personalizedRecommendation: LocalizedStringResource {
            .init(
                "privacy_personalized_recommendation_label",
                defaultValue: "Personalized Recommendation",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Privacy Management Personalized Recommendation label"
            )
        }
    }
}

#Preview("Privacy & Account Managment", traits: .loyalty, .english) {
    NavigationStack {
        PrivacyAccountManagementScreen()
            .navigationDestination(for: WebNav.self) { $0.view }
    }
}



