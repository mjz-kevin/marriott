//
//  SwiftUIView.swift
//  UXL
//
//  Created by Sebastian Dombrowski on 9/15/25.
//

import SwiftUI
import CommonUI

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
        .alert(LocalizedStringResource.NeedHelp.callPhoneNumberAlertTitle(customerSupportPhone).toString(), isPresented: $showPhoneAlert) {
            Button(LocalizedStringResource.NeedHelp.cancelActionTitle) {}
            Button(LocalizedStringResource.NeedHelp.formSignInCallActionTitle) {
                UXLUtility.call(with: appConfig, type: .rewardsLoginHelp, locale: "CN")
            }
        }
    }
}

#Preview {
    CustomerSupportLinListItem()
}
