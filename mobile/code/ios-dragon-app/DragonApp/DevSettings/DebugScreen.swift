//
//  DebugScreen.swift
//  DragonApp
//
//  Created by Tao on 2026/4/10.
//  

#if DEBUG

import Foundation
import SwiftUI
import Common
import EmbraceIO
import QTCommon

enum DebugSettingsType: String, Codable, Sendable, Hashable, CaseIterable {
    case featureFlag = "功能开关"
    case codeGuards = "代码保护"
    case apiEnvironment = "API 环境"
    case localCMS = "本地 CMS"
    case files = "文件管理"
    case storageStats = "存储统计"
    case mobileConfig = "配置文件"
    case pushNotifications = "推送消息"
    case quickTracking = "QuickTracking"
    case abTest = "ABTest/Experiment"
    
    var label: String { rawValue }
    
    @ViewBuilder
    var view: some View {
        switch self {
        case .featureFlag:
            FeatureFlagsScreen()
        case .codeGuards:
            CodeGuardsScreen()
        case .apiEnvironment:
            EnvironmentScreen()
        case .localCMS:
            LocalCMSScreen()
        case .files:
            FilesScreen(URL(filePath: NSHomeDirectory()))
        case .storageStats:
            StorageStatsScreen()
        case .mobileConfig:
            MobileConfigScreen()
        case .pushNotifications:
            PushNotificationDebugScreen()
        case .quickTracking:
            QuickTrackingScreen()
        case .abTest:
            ExperimentDebugScreen()
        }
    }
}

struct DebugSettingsScreen: View {
    
    var debugSettings: [DebugSettingsType] {
        DebugSettingsType.allCases
    }
    
    var body: some View {
        NavigationStack {
            List {
                Section {
                    ForEach(debugSettings, id: \.label) { type in
                        NavigationLink(type.label, value: type)
                    }
                }
                
                Section("点击复制") {
                    Button(
                        action: {
                            UIPasteboard.general.string = Embrace.client?.metadata.userIdentifier
                        },
                        label: {
                            LabeledContent(
                                content: {
                                    Text(Embrace.client?.metadata.userIdentifier ?? "")
                                },
                                label: {
                                    Text("Embrace User ID:")
                                }
                            )
                        }
                    )
                    
                    Button(
                        action: {
                            UIPasteboard.general.string = Embrace.client?.currentDeviceId()
                        },
                        label: {
                            LabeledContent(
                                content: {
                                    Text(Embrace.client?.currentDeviceId() ?? "")
                                },
                                label: {
                                    Text("Embrace Device ID:")
                                }
                            )
                        }
                    )
                }
                
                Section("修改子页面设置后，返回此页点击「应用并重启」生效。") {
                    Button("应用并重启") {
                        UserDefaults.standard.synchronize()
                        exit(0)
                    }
                }
            }
            .navigationTitle("调试工具")
            .navigationDestination(for: DebugSettingsType.self) { $0.view }
        }
    }
}

#endif
