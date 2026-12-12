//
//  QuickTrackingScreen.swift
//  DragonApp
//
//  Created by Tao on 2026/8/19.
//  

import SwiftUI
import QTCommon
import Common

struct QuickTrackingScreen: View {
    @AppStorage(QTTrackingProvider.isLogEnabledKey)
    var isLogEnabled = false
    
    var body: some View {
        List {
            Toggle("Enable Log", isOn: $isLogEnabled)
                .onChange(of: isLogEnabled) { oldValue, newValue in
                    QTTrackingProvider.shared.setLogEnable(newValue)
                }
            
            Section("点击复制") {
                Button(
                    action: {
                        UIPasteboard.general.string = QTTrackingProvider.shared.deviceID()
                    },
                    label: {
                        LabeledContent("QT Device ID", value: QTTrackingProvider.shared.deviceID())
                    }
                )
            }
        }
    }
}
