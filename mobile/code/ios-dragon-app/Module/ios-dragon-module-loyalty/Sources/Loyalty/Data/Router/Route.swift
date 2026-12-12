//
//  Route.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/22/24.
//

import SwiftUI
import Common

enum Route: String, Hashable {
    case profileScreen
    
    
    public enum ProfileScreen {
        case personalInformation
        case wallet
        case preferences
    }
}

enum MyProfileNavigation: String, CaseIterable, Hashable {
    case personalInformation = "Personal Information"
    case wallet = "Wallet"
    case preferences = "Preferences"
    case verifiedSpecialRate = "Verified Special Rate"
    
    
    var label: some View {
        Label(title: {
            Text(labelText)
                .accessibilityIdentifier("navItem")
        }, icon: {
            icon
        })
        
    }
    
    var labelText: LocalizedStringResource {
        switch self {
        case .personalInformation: return LocalizedStringResource.Settings.settingsPersonalInformation
        case .wallet: return LocalizedStringResource.Settings.settingsWallet
        case .preferences: return LocalizedStringResource.Settings.settingsPreferences
        case .verifiedSpecialRate: return LocalizedStringResource.Settings.settingsVerifiedSpecialRate
        }
    }
    
    @ViewBuilder
    var view: some View {
        switch self {
        case .wallet:
            WalletScreen()
        case .preferences:
            PreferencesScreen()
        case .personalInformation:
            PersonalInfoScreen()
        case .verifiedSpecialRate:
            VerifiedSpecialRateScreen()
        }
    }

    @ViewBuilder
    var icon: some View {
        switch self {
        case .personalInformation:
            Image(icon: .system(type: .sign_in))
                .resizable()
                .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                .accessibilityIdentifier("personIcon")
        case .wallet:
            Image(icon: .loyalty(type: .points_wallet))
                .resizable()
                .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                .accessibilityIdentifier("memberIcon")
        case .preferences:
            Image(icon: .system(type: .heart_outline))
                .resizable()
                .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                .accessibilityIdentifier("preferenceIcon")
        case .verifiedSpecialRate:
            Image("VerifiedRates", bundle: .module)
                .resizable()
                .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                .accessibilityIdentifier("verifiedRateIcon")
        @unknown default:
            Image(systemName: "x")
        }
    }
}

enum Settings: String, CaseIterable, Hashable {
    case security = "Security"
    case memberSupport = "Member Support"
    case collectedPersonalInfo = "Collected Personal Information"
    case thirdPartyData = "Information Shared With Third Parties"
    case privacy = "Privacy & Account Management"
    case signOut = "Sign Out"
    case changePassword = "Change Password"
    
    static let profileScreenMenuOptions: [Settings] = [
        .security,
        .memberSupport,
        .collectedPersonalInfo,
        .thirdPartyData,
        .privacy,
        .signOut
    ]
    
    var labelText: LocalizedStringResource {
        switch self {
        case .security:
            return Localizable.security
        case .changePassword:
            return Localizable.changePassword
        case .memberSupport:
            return Localizable.memberSupport
        case .collectedPersonalInfo:
            return Localizable.collectedPersonalInfo
        case .thirdPartyData:
            return Localizable.thirdPartyData
        case .privacy:
            return Localizable.privacyAccountManagement
        case .signOut:
            return Localizable.signOut
        }
    }
    
    var urlItem: AppLinkName? {
        switch self {
        case .collectedPersonalInfo:
            return .legalCollectedPersonalInformationUrl
        case .thirdPartyData:
            return .legalThirdPartyInformationUrl
        default:
            return nil
        }
    }
    
    struct Localizable {
        static var paymentMethods: LocalizedStringResource {
            .init(
                "settings_payment_methods",
                defaultValue: "Payment Methods",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Settings - Payment Methods"
            )
        }
        
        static var security: LocalizedStringResource {
            .init(
                "settings_security",
                defaultValue: "Security",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Settings - Security"
            )
        }
        
        static var changePassword: LocalizedStringResource {
            .init(
                "settings_change_password",
                defaultValue: "Change Password",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Settings - Change Password"
            )
        }
        
        static var memberSupport: LocalizedStringResource {
            .init(
                "settings_member_support",
                defaultValue: "Member Support",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Settings - Member Support"
            )
        }
        
        static var collectedPersonalInfo: LocalizedStringResource {
            .init(
                "settings_page_collected_personal_info",
                defaultValue: "Collected Personal Information",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Settings - Collected Personal Information section label"
            )
        }
        
        static var thirdPartyData: LocalizedStringResource {
            .init(
                "settings_page_thirty_party_info",
                defaultValue: "Information Shared With Third Parties",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Settings - Information Shared With Third Parties section label"
            )
        }
        
        static var privacyAccountManagement: LocalizedStringResource {
            .init(
                "settings_privacy_account_management",
                defaultValue: "Privacy & Account Management",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Settings - Privacy & Account Management"
            )
        }
        
        static var signOut: LocalizedStringResource {
            .init(
                "settings_sign_out",
                defaultValue: "Sign Out",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Settings - Sign Out"
            )
        }
    }
}
