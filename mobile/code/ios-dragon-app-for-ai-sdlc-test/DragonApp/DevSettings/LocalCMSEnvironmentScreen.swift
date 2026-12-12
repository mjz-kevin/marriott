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

    private enum StorageKey {
        static let slug = "com.marriott.localCMSSlug"
        static let environment = "com.marriott.localCMSEnvironment"
    }

    enum LocalCMSEnvironment: String, CaseIterable {
        case dev = "dxp-dev.marriott.com.cn"
        case test = "dxp-test.marriott.com.cn"
        case tstg = "dxp-stg.marriott.com.cn"
        case perf = "dxp-perf.marriott.com.cn"
        case live = "dxp.marriott.com.cn"
    }

    @AppStorage(StorageKey.slug) private var slug = "master"
    @AppStorage(StorageKey.environment) private var selectedEnvironment = LocalCMSEnvironment.test

    var body: some View {
        List {
            Section {
                LabeledContent("路径标识") {
                    TextField(slug, text: $slug)
                        .multilineTextAlignment(.trailing)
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
        }
        .navigationTitle(DebugSettingsType.localCMS.label)
    }
}

#Preview {
    LocalCMSScreen()
}

#endif
