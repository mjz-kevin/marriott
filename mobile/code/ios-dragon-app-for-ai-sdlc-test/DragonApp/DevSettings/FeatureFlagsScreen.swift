//
//  FeatureFlagsScreen.swift
//  DragonApp
//
//  Created by iwang632 on 2026/3/16.
//

#if DEBUG

import CommonUI
import SwiftUI
import Common

protocol OptionalListItem: Sendable, Hashable {
    var id: String { get }
    var title: String { get }
    var originalSelected: Bool { get }
}

struct FeatureFlagSelectOption: OptionalListItem {
    let id: String
    let title: String
    var isSelected: Bool = false
    let originalSelected: Bool

    init(id: String = UUID().uuidString, title: String, isSelected: Bool = false, originalSelected: Bool = false) {
        self.id = id
        self.title = title
        self.isSelected = isSelected
        self.originalSelected = originalSelected
    }
}

struct FeatureFlagsScreen: View {
    @Environment(\.featureFlags) var featureFlags
    @State var cachedFeatures: [String: Bool] = [:]
    @State private var searchText = ""

    private var registryFeatureKeys: [String] {
        FeatureFlagKey.allCases.map(\.propertyName)
    }

    private var filteredFeatureKeys: [String] {
        let query = searchText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !query.isEmpty else { return registryFeatureKeys }

        return FeatureFlagKey.allCases
            .filter { key in
                key.propertyName.localizedStandardContains(query)
                    || key.rawValue.localizedStandardContains(query)
            }
            .map(\.propertyName)
    }

    var options: [FeatureFlagSelectOption] {
        registryFeatureKeys
            .compactMap { flag in
                    .init(
                        title: flag,
                        isSelected: cachedFeatures[flag] ?? false,
                        originalSelected: featureFlags.remoteValue(for: flag)
                    )
            }
    }
    
    var body: some View {
        List {
            if filteredFeatureKeys.isEmpty {
                LabeledContent("无结果", value: searchText)
            } else {
                ForEach(filteredFeatureKeys, id: \.self) { featureKey in
                    Section {
                        LabeledContent("线上") {
                            let isOn: Binding<Bool> = .init {
                                featureFlags.remoteValue(for: featureKey)
                            } set: { _ in }
                            Toggle("线上", isOn: isOn)
                                .labelsHidden()
                                .disabled(true)
                        }
                        LabeledContent("本地") {
                            let isOn: Binding<Bool> = .init {
                                cachedFeatures[featureKey] ?? false
                            } set: { newValue in
                                cachedFeatures[featureKey] = newValue
                            }
                            Toggle("本地", isOn: isOn)
                                .labelsHidden()
                        }
                    } header: {
                        Text(featureKey)
                            .fontDesign(.monospaced)
                            .textCase(nil)
                    }
                }
            }
        }
        .navigationTitle(DebugSettingsType.featureFlag.label)
        .searchable(
            text: $searchText,
            placement: .navigationBarDrawer(displayMode: .always),
            prompt: "搜索功能开关"
        )
        .task {
            cachedFeatures = featureFlags.cachedOrRemoteFeatures
        }
        .onDisappear {
            FeatureFlags(dict: cachedFeatures).saveToCache()
        }
    }
}

#endif
