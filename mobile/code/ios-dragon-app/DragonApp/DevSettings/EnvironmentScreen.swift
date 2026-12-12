//
//  EnvironmentScreen.swift
//  DragonApp
//
//  Created by mai092 on 2026/5/19.
//

#if DEBUG

import Common
import CommonUI
import MarriottKeys
import SwiftUI

struct EnvironmentScreen: View {
    private static let jsonPlaceholder = """
    {
      "apiClientId": "marriott_ios",
      "apiClientSecret": "your_secret",
      "baseUrl": "https://your-environment.example.com"
    }
    """

    @Environment(\.isSceneCaptured) private var isSceneCaptured
    @AppStorage(APIEnvironmentStore.customClientIDStorageKey) var isCustomClientID = true
    
    @State private var presetsConfig: CustomAPIEnvironmentConfig = .default
    @State private var importedConfig: ImportedAPIEnvironmentConfig?
    @State private var importErrorMessage: String?

    private var usesImported: Bool { importedConfig != nil }

    private var previewKeys: APIKeys {
        importedConfig?.resolvedKeys() ?? presetsConfig.resolvedKeys()
    }

    var body: some View {
        List {
            Group {
                Section("服务器地址") {
                    Picker("服务器地址", selection: $presetsConfig.baseUrlEnvironment) {
                        ForEach(APIEnvironment.presetCases) { environment in
                            Text(environment.displayName)
                                .tag(environment)
                        }
                    }
                }
                
                Section {
                    Picker("", selection: $isCustomClientID) {
                        Text("自定义").tag(true)
                        Text("基于FeatureFlag").tag(false)
                    }
                    .pickerStyle(.segmented)
                    
                    if isCustomClientID {
                        Picker("客户端 ID", selection: $presetsConfig.apiClientId) {
                            ForEach(APIClientIDOption.allCases) { option in
                                Text(option.rawValue)
                                    .tag(option)
                            }
                        }
                        .labelsHidden()
                    } else {
                        let option: APIClientIDOption = APIClientIDOption(
                            rawValue: KeyRing.getEnabledKeys().apiClientId
                        )!
                        
                        LabeledContent(option.id) {
                            Text("当前配置基于 mMRTGlobalClientIDEnabled.")
                                .textStyle(.labelSmall)
                        }
                        .onAppear {
                            presetsConfig.apiClientId = option
                        }
                    }
                } header: {
                    Text("客户端 ID")
                } footer: {
                    if isCustomClientID == false {
                        Text("""
                    当前客户端密钥是否支持 perf 环境取决于:
                           +----------------------+
                           | build from pipeline? |
                           +-----------+----------+
                                       |        +-----+
                                +- Y --+-- N -> | YES |
                                |               +-----+
                                v                     
                       +--------+-------+  
                       | perf base url? |  
                       +-------+--------+    
                               |
                        +- Y <-+-> N -+
                        |             |
                        v             v
                     +-----+        +----+
                     | YES |        | NO |
                     +-----+        +----+
                    
                    """
                        )
                        .font(.system(.caption, design: .monospaced))
                        .textStyle(.labelExtraSmall)
                    }
                }
            }
            .pickerStyle(.inline)
            .disabled(usesImported)

            Section {
                LabeledContent("JSON 配置") {
                    if usesImported {
                        Button("清除") {
                            importedConfig = nil
                        }
                        .buttonStyle(.borderless)
                    } else {
                        PasteButton(payloadType: String.self) { payload in
                            applyConfirg(from: payload[0])
                        }
                    }
                }
            } header: {
                Text("自定义")
            } footer: {
                if let importErrorMessage {
                    Text(importErrorMessage)
                }
            }

            Section {
                LabeledContent("服务器地址", value: previewKeys.baseUrl)
                LabeledContent("客户端 ID", value: previewKeys.apiClientId)
                if !isSceneCaptured {
                    LabeledContent("客户端密钥", value: previewKeys.apiClientSecret.maskingMiddle(prefix: 10))
                }
            } header: {
                Text("预览")
            } footer: {
                Text("修改后请返回调试设置，点击「应用并重启」后生效。")
            }
        }
        .navigationTitle(DebugSettingsType.apiEnvironment.label)
        .onAppear {
            reloadFromStore()
        }
        .onDisappear {
            persistSelection()
        }
        .onChange(of: presetsConfig) { _, _ in
            guard !usesImported else { return }
            APIEnvironmentStore.setPresets(presetsConfig)
        }
    }

    private func applyConfirg(from jsonText: String) {
        guard let data = jsonText.data(using: .utf8) else {
            importErrorMessage = "无效的 JSON"
            return
        }
        do {
            let imported = try ImportedAPIEnvironmentConfig.decode(from: data)
            importedConfig = imported
            APIEnvironmentStore.setImported(imported)
            importErrorMessage = nil
        } catch {
            importErrorMessage = error.localizedDescription
        }
    }

    private func persistSelection() {
        if let importedConfig {
            APIEnvironmentStore.setImported(importedConfig)
        } else {
            APIEnvironmentStore.setPresets(presetsConfig)
        }
    }

    private func reloadFromStore() {
        let stored = APIEnvironmentStore.selection
        presetsConfig = stored.presets
        importedConfig = stored.imported
    }
}

private extension Font {
    static let jsonEditor = Font.system(.footnote, design: .monospaced)
}

#Preview {
    EnvironmentScreen()
}

#endif
