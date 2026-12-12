//
//  MobileConfigScreen.swift
//  DragonApp
//

#if DEBUG

import Common
import SwiftUI

struct MobileConfigScreen: View {
    @State private var root: [String: JSONValue]?
    @State private var isLoading = false
    @State private var errorMessage: String?
    @State private var lastUpdated: Date?
    @State private var searchText = ""

    private let manager = MobileConfigManager.shared
    
    private var filteredKeys: [String] {
        guard let root else { return [] }
        let keys = root.keys.sorted()
        guard !searchText.isEmpty else { return keys }
        return keys.filter { $0.lowercased().contains(searchText.lowercased()) }
    }

    private var sortedKeys: [String] {
        root?.keys.sorted() ?? []
    }

    var body: some View {
        List {
            sourceSection

            if let root {
                if filteredKeys.isEmpty {
                    LabeledContent("无结果", value: searchText)
                } else {
                    ForEach(filteredKeys, id: \.self) { key in
                        JSONValueRow(
                            key: key,
                            value: root[key] ?? .null,
                            path: key
                        )
                    }
                    .font(.system(size: 13, design: .monospaced))
                }
            }

            if let errorMessage {
                Section {
                    Text(errorMessage)
                        .foregroundStyle(.red)
                    Button("重试") {
                        Task { await loadRemote() }
                    }
                }
            }
        }
        .navigationTitle(DebugSettingsType.mobileConfig.label)
        .searchable(text: $searchText, prompt: "搜索配置项")
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button("刷新") {
                    Task { await loadRemote() }
                }
                .disabled(isLoading)
            }
        }
        .overlay {
            if isLoading, root == nil {
                ProgressView("加载中…")
            }
        }
        .task {
            await loadRemote()
        }
    }

    @ViewBuilder
    private var sourceSection: some View {
        Section("来源") {
            LabeledContent("远程地址") {
                Link(
                    manager.remoteURL.absoluteString,
                    destination: manager.remoteURL
                )
                .fontDesign(.monospaced)
                .multilineTextAlignment(.trailing)
            }

            LabeledContent("状态", value: statusText)

            if let lastUpdated {
                LabeledContent("更新时间") {
                    Text(lastUpdated.formatted(date: .abbreviated, time: .standard))
                }
            }
        }
    }

    private var statusText: String {
        if isLoading {
            return "加载中"
        }
        if errorMessage != nil {
            return "失败"
        }
        if root != nil {
            return "已加载"
        }
        return "未加载"
    }

    @MainActor
    private func loadRemote() async {
        isLoading = true
        errorMessage = nil

        do {
            let data = try await manager.fetchRawConfigurationData()
            root = try JSONValue.parseRootObject(from: data)
            lastUpdated = .now
        } catch {
            errorMessage = error.localizedDescription
        }

        isLoading = false
    }
}

#endif
