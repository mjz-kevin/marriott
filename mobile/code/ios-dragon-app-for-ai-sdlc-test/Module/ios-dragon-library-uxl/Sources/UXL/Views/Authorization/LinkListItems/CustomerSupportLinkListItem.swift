//
//  SwiftUIView.swift
//  UXL
//
//  Created by Sebastian Dombrowski on 9/15/25.
//

import SwiftUI
import CommonUI
import Common

struct CustomerSupportLinListItem: View {
    @Environment(\.appConfig) var appConfig
    @State var showPhoneAlert: Bool = false
    var showDivider: Bool = true
    var customerSupportPhone: String {
        appConfig.phoneNumber(for: .rewardsLoginHelp, locale: "CN") ?? ""
    }
    
    var body: some View {
        Button(action: {
            showPhoneAlert.toggle()
        }, label: {
            LinkListItem(type: .large,
                         headline: .SignIn.customerSupport,
                         showNavLink: false,
                         trailingIcon: Icon.system(type: .phone),
                         noDivider: !showDivider)
        })
        .phoneNumberCallDialog(
            Text(LocalizedStringResource.NeedHelp.callPhoneNumberAlertTitle(customerSupportPhone.formatted(.phoneNumber(countryCode: "CN"))).toString()),
            isPresented: $showPhoneAlert,
            phoneNumbers: [customerSupportPhone],
            countryCode: "CN"
        )
    }
}

#Preview {
    CustomerSupportLinListItem()
}
