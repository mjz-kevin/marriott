//
//  SwiftUIView.swift
//  UXL
//
//  Created by Sebastian Dombrowski on 9/15/25.
//

import SwiftUI
import CommonUI

struct DataPrivacyCenterLinListItem: View {
    @Environment(\.appConfig) var appConfig
    @State private var showWebView = false
    var showDivider: Bool = false
    
    var body: some View {
        if let url = appConfig.link(for: .aboutPrivacyUrl) {
            NavigationLink(value: SignInNavOptions.webView(url: url)) {
                LinkListItem(type: .large, headline: .SignIn.dataPrivacyCenter, noDivider: !showDivider)
            }
        }
    }
}

#Preview {
    DataPrivacyCenterLinListItem()
}
