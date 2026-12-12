//
//  ContentView.swift
//  MobileKeyHarnessApp
//
//  Created by Bain Kennedy on 10/24/25.
//

import CommonUI
import SwiftUI
import MarriottMobileKey
import UXL

struct ContentView: View {
    @Environment(MainEnvironment.self) private var mainEnvironment

    var body: some View {
        @Bindable var environment = mainEnvironment

        BonvoyTabView(selection: $environment.selectedTab) {
            KeyManagementView()
                .tag(MobileKeyHarnessTabItem.keys)

            PluginStatusView()
                .tag(MobileKeyHarnessTabItem.status)

            ModuleIntegrationView()
                .tag(MobileKeyHarnessTabItem.moduleIntegration)

            OnityFrameworkView()
                .tag(MobileKeyHarnessTabItem.onityFramework)

            VingFrameworkView()
                .tag(MobileKeyHarnessTabItem.vingFramework)

            SaflokFrameworkView()
                .tag(MobileKeyHarnessTabItem.saflokFramework)

        }
        .authEnvironment(mainEnvironment.authEnvironment)
    }
}

#Preview {
    ContentView()
        .environment(MainEnvironment())
}
