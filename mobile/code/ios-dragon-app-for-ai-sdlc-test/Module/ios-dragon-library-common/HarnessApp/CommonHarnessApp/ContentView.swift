//
//  ContentView.swift
//  CommonHarnessApp
//
//  Created by Nobel on 2025/11/4.
//

import SwiftUI
import Common

struct ContentView: View {
    @Environment(\.mobileConfig) var mobileConfig
    var body: some View {
        List {
            
        }
        .navigationTitle("Common")
        .onAppear {
            print(mobileConfig.rewardsAccountRequiredLevelRevenue)
            print(mobileConfig.countryRegions.map { $0.description })
        }
    }
}

#Preview {
    ContentView()
}
