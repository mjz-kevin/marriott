//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 8/1/25.
//

import SwiftUI
import CommonUI

struct TermsAndConditionsScreen: View {
    @Environment(LoyaltyEnvironment.self) var environment
    @Environment(\.appConfig) var appConfig
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.dismiss) var dismiss
    
    @State var navigationURL: URL? = nil
    
    var body: some View {
        TrackableScrollView(title: Localizable.title) {
            VStack(alignment: .leading, spacing: 0) {
                Text(Localizable.content)
                    .textStyle(.bodySmall)
                    .accessibilityIdentifier("termsContent")
                ForEach(bulletPoints.indices, id: \.self) { index in
                    HStack(alignment: .top, space: .spaceMedium) {
                        Circle()
                            .foregroundStyle(.theme.icon.default)
                            .frame(width: 4, height: 4)
                            .padding(.top, 6)
                        Text(bulletPoints[index])
                            .textStyle(.bodySmall)
                            .accessibilityIdentifier("bulletPoint\(index + 1)")
                    }
                    .padding(.bottom, with: .spaceMedium)
                }
                if let link = appConfig.link(for: .termsConditionPageTermsUrl, locale: "zh") {
                    TertiaryButton(Localizable.seeAll, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                        navigationURL = URL(string: link)
                    }
                    .accessibilityIdentifier("seeAllTermsButton")
                }
                
                if let link = appConfig.link(for: .termsConditionPageTermsOfUseUrl, locale: "zh") {
                    TertiaryButton(Localizable.seeOther, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                        navigationURL = URL(string: link)
                    }
                    .accessibilityIdentifier("seeOtherTermsButton")
                }
            }
            .navigationDestination(item: $navigationURL) { item in
                WrappedWebView(url: item)
            }
            .appMargin()
            .foregroundStyle(.theme.text.default)
        }
        .safeAreaInset(edge: .bottom) {
            VStack {
                HorizontalDivider()
                PrimaryButton(Localizable.cta) {
                    dismiss()
                }
                .accessibilityIdentifier("termsCTA")
                .padding([.top, .bottom], with: .spaceLarge)
                .appMargin()
            }
            .background {
                colorTheme.backgroundColor.contentBackground.colorValue.ignoresSafeArea(edges: .bottom)
            }
            .hideBonvoyTabBar()
        }
    }
    
    var bulletPoints: [LocalizedStringResource] {
        [Localizable.bullet1, Localizable.bullet2, Localizable.bullet3, Localizable.bullet4, Localizable.bullet5]
    }
    
    struct Localizable {
        static var title: LocalizedStringResource {
            .init(
                "terms_and_conditions_title",
                defaultValue: "Terms and Conditions",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Terms and Conditions - Title"
            )
        }
        
        static var content: LocalizedStringResource {
            .init(
                "terms_and_conditions_content",
                defaultValue: "Marriott Bonvoy™ Loyalty Program Membership and its benefits are offered at the discretion of Marriott International, Inc. Marriott and its Partner Programs have the right, without limitation, to change, limit, modify or cancel Program Rules, regulations, Awards, and Award levels at any time, with or without notice, even though such changes may affect the value of Points or Miles already accumulated, the ability to use accumulated Points or Miles, or the ability to obtain certain Awards. Marriott and its Partner Programs may, among other things:",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Terms and Conditions - Content"
            )
        }
        
        static var bullet1: LocalizedStringResource {
            .init(
                "terms_and_conditions_bullet1",
                defaultValue: "Increase or decrease the number of Points or Miles received for a stay or required for an Award;",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Terms and Conditions - Bullet1"
            )
        }
        
        static var bullet2: LocalizedStringResource {
            .init(
                "terms_and_conditions_bullet2",
                defaultValue: "Withdraw, limit, modify, or cancel any Award or category;",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Terms and Conditions - Bullet2"
            )
        }
        
        static var bullet3: LocalizedStringResource {
            .init(
                "terms_and_conditions_bullet3",
                defaultValue: "Add blackout dates, limit rooms available for Award Redemption at any Participating Property, change or restrict Participating Properties, or otherwise restrict the continued availability of Awards;",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Terms and Conditions - Bullet3"
            )
        }
        
        static var bullet4: LocalizedStringResource {
            .init(
                "terms_and_conditions_bullet4",
                defaultValue: "Change program benefits, travel partners, locations served by Marriott or its Partner Programs, conditions of participation, rules for earning, redeeming, retaining, or forfeiting Points or Miles, or rules governing the use of Awards;",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Terms and Conditions - Bullet4"
            )
        }
        
        static var bullet5: LocalizedStringResource {
            .init(
                "terms_and_conditions_bullet5",
                defaultValue: "Change or cancel its Partner Program awards. The accumulation of Points or Miles does not entitle Members to any vested rights with respect or Points, Miles, Awards, or program benefits. In accumulating Points or Miles, members may not rely upon the continued availability of any Award or Award level and category.",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Terms and Conditions - Bullet5"
            )
        }
        
        static var seeAll: LocalizedStringResource {
            .init(
                "terms_and_conditions_see_all",
                defaultValue: "See all Marriott Bonvoy Terms and Conditions",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Terms and Conditions - See All"
            )
        }
        
        static var seeOther: LocalizedStringResource {
            .init(
                "terms_and_conditions_see_other",
                defaultValue: "See other Terms and Conditions",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Terms and Conditions - See Other"
            )
        }
        
        static var cta: LocalizedStringResource {
            .init(
                "terms_and_conditions_cta",
                defaultValue: "Got it, thanks.",
                table: "Settings",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Terms and Conditions - CTA"
            )
        }
    }
}

#Preview(traits: .loyalty) {
    TermsAndConditionsScreen()
}
