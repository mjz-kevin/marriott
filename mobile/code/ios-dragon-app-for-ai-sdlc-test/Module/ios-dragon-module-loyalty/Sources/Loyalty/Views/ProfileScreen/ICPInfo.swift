//
//  ICPInfo.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/20/24.
//

import SwiftUI
import CommonUI

struct ICPInfo: View {
    @Environment(\.appConfig) var appConfig
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @Environment(\.dismiss) var dismiss
    var body: some View {
        VStack {
            HorizontalDivider()
                .padding(.bottom, .space.large)
            VStack(alignment: .leading) {
                Text(Localizable.specialDisclaimerBody)
                    .textStyle(.bodySmall)
                    .accessibilityIdentifier("disclaimerBody")
                TertiaryButton(Localizable.faqLink, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                    dismiss()
                    if let urlString: String = appConfig.link(for: .contactMemberSupportUrl, locale: "zh"),
                       let url: URL = .init(string: urlString) {
                        loyaltyEnvironment.navigateToWrapperWebView(url: url)
                    }
                }
                .accessibilityIdentifier("disclaimerFAQ")
                TertiaryButton(Localizable.viewICPLink, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                    dismiss()
                    if let urlString: String = appConfig.link(for: .icpSystemUrl, locale: "zh"),
                       let url: URL = .init(string: urlString) {
                        loyaltyEnvironment.navigateToWrapperWebView(url: url)
                    }
                }
                .accessibilityIdentifier("disclaimerICPLink")
            }
            .appMargin()
        }
        .scaffold(title: Localizable.specialDisclaimerTitle.toString())
        .presentationDragIndicator(.visible)
        .presentationCornerRadius(36)
        .presentationDetents([.fraction(0.5)])
    }
}

extension ICPInfo {
    struct Localizable {
        static var specialDisclaimerTitle: LocalizedStringResource {
            .init(
                "settings_special_disclaimer_title",
                defaultValue: "Special Disclaimer",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Settings - Special Disclaimer Title"
            )
        }
        
        static var specialDisclaimerBody: LocalizedStringResource {
            .init(
                "settings_special_disclaimer_body",
                defaultValue: """
SHANGHAI GINGERROOT HOTEL MANAGEMENT CO., LTD., a subsidiary of Marriott International, Inc. in China, is the subject of ICP filing for Marriott Chinese App, but does not provide any of the consumer-oriented services displayed in the App. These services, as appropriate, are provided by hotels under the Marriott International or by Marriott International or its subsidiaries. For example, services related to the Marriott Bonvoy® Loyalty Program are provided by Marriott Rewards LLC, a subsidiary of Marriott International. Customer service for transactions generated on the Marriott Chinese App is handled by Guangzhou Starwood Customer Contact Centre Co., Ltd.
""",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Settings - Special Disclaimer Body"
            )
        }
        
        static var faqLink: LocalizedStringResource {
            .init(
                "settings_faq_link",
                defaultValue: "FAQ",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Settings - FAQ Link"
            )
        }

        static var viewICPLink: LocalizedStringResource {
            .init(
                "settings_view_icp_link",
                defaultValue: "View ICP",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Settings - View ICP Link"
            )
        }
    }
}

#Preview {
    ICPInfo()
        .previewLocale()
}
