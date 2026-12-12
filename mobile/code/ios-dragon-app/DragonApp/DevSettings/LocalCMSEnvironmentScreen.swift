//
//  LocalCMSScreen.swift
//  DragonApp
//
//  Created by Ethan on 2026/5/13.
//

#if DEBUG

import Common
import CommonUI
import SwiftUI

struct LocalCMSScreen: View {
    
    enum LocalCMSEnvironment: String, CaseIterable {
        case dev = "dxp-dev.marriott.com.cn"
        case test = "dxp-test.marriott.com.cn"
        case tstg = "dxp-stg.marriott.com.cn"
        case perf = "dxp-perf.marriott.com.cn"
        case live = "dxp.marriott.com.cn"
    }
    
    @State private var selectedEnvironment: LocalCMSEnvironment = .dev
    @State private var text = "master"
    
    var body: some View {
        List {
            Section {
                LabeledContent("路径标识") {
                    TextField(text, text: $text)
                        .multilineTextAlignment(.trailing)
                }
                Button("应用") {
                    UserDefaults.standard.set(text, forKey: "com.marriott.localCMSSlug")
                }
            }
            Section("环境") {
                Picker("环境", selection: $selectedEnvironment) {
                    ForEach(LocalCMSEnvironment.allCases, id: \.self) { environment in
                        Text(environment.rawValue.isEmpty ? String(describing: environment) : environment.rawValue)
                            .tag(environment)
                    }
                }
                .pickerStyle(.inline)
                .labelsHidden()
            }
            .onChange(of: selectedEnvironment) { _, newValue in
                UserDefaults.standard.set(newValue.rawValue, forKey: "com.marriott.localCMSEnvironment")
            }
        }
        .navigationTitle(DebugSettingsType.localCMS.label)
    }
}

#Preview {
    LocalCMSScreen()
}

#endif
