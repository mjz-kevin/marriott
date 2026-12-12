//
//  CustomerSupportSummaryView.swift
//  Loyalty
//
//  Created by mhou516 on 5/13/26.
//

import SwiftUI
import Common
import CommonUI

struct CustomerSupportSummaryView: View {
    @Environment(\.appConfig) var appConfig
    @Environment(\.analytics) var analytics
    
    @State private var showPhoneAlert: Bool = false
    
    private var customerSupportPhone: String {
        appConfig.phoneNumber(for: .rewardsLoginHelp, locale: LoyaltyUXLConstants.chineseCountryCode)?.nilIfBlank() ?? "400 688 9889"
    }
    
    var body: some View {
        Button {
            showPhoneAlert.toggle()
            analytics.track(event: LoyaltyAnalytics.AccountLanding.customerSupportCTA)
        } label: {
            LinkListItem(
                type: .medium,
                headline: QuickAction.Localizable.quickActionCustomerSupport,
                secondary: customerSupportPhone.formatted(.phoneNumber(countryCode: "CN")).localizedStringResource,
                leadingIcon: .system(type: .customer_support),
                noDivider: true
            )
            .appMargin()
            .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .phoneNumberCallDialog(
            Text(LocalizedStringResource.Loyalty.quickAccessCallPhone(customerSupportPhone.formatted(.phoneNumber(countryCode: "CN"))).toString()),
            isPresented: $showPhoneAlert,
            phoneNumbers: [customerSupportPhone],
            countryCode: "CN"
        )
        .padding(.bottom, with: .demiXLarge)
        .accessibilityIdentifier("customerSupportSummaryButton")
    }
}

#Preview(traits: .chinese, .loyalty) {
    CustomerSupportSummaryView()
}
