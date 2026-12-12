//
//  APIEnvironmentStore.swift
//  DragonApp
//  Created by mai092 on 2026/5/19.

#if DEBUG

import Foundation
import MarriottKeys

enum APIEnvironment: String, Codable, Identifiable {
    case tst1
    case stage
    case perf
    case cbdtStage
    case cbdtPerf

    var id: String { rawValue }

    static let presetCases: [APIEnvironment] = [.tst1, .stage, .perf, .cbdtStage, .cbdtPerf]

    var displayName: String {
        switch self {
        case .tst1: "TST1"
        case .stage: "Stage"
        case .perf: "Perf"
        case .cbdtStage: "CBDT Stage"
        case .cbdtPerf: "CBDT Perf"
        }
    }

    var presetKeys: APIKeys {
        switch self {
        case .tst1: .tst1
        case .stage: .stage
        case .perf: .perf
        case .cbdtStage: .cbdtStage
        case .cbdtPerf: .cbdtPerf
        }
    }
}

enum APIClientIDOption: String, Codable, CaseIterable, Identifiable {
    case marriott_ios
    case cn_marriott_ios

    var id: String { rawValue }

    var decodedValue: String {
        switch self {
        case .marriott_ios: APIKeySecrets.ClientID.marriottIOS
        case .cn_marriott_ios: APIKeySecrets.ClientID.cnMarriottIOS
        }
    }
}

struct CustomAPIEnvironmentConfig: Codable, Equatable {
    var baseUrlEnvironment: APIEnvironment = .tst1
    var apiClientId: APIClientIDOption = .cn_marriott_ios

    static let `default` = CustomAPIEnvironmentConfig()

    func resolvedKeys() -> APIKeys {
        APIKeys(
            apiClientId: apiClientId.decodedValue,
            apiClientSecret: APIKeySecrets.customClientSecret(
                clientId: apiClientId.decodedValue,
                baseUrlIsPerf: baseUrlEnvironment == .perf || baseUrlEnvironment == .cbdtPerf
            ),
            baseUrl: baseUrlEnvironment.presetKeys.baseUrl
        )
    }
}

struct ImportedAPIEnvironmentConfig: Codable, Equatable {
    let apiClientId: String
    let apiClientSecret: String
    let baseUrl: String

    func resolvedKeys() -> APIKeys {
        APIKeys(
            apiClientId: apiClientId.trimmingCharacters(in: .whitespacesAndNewlines),
            apiClientSecret: apiClientSecret.trimmingCharacters(in: .whitespacesAndNewlines),
            baseUrl: baseUrl.trimmingCharacters(in: .whitespacesAndNewlines)
        )
    }

    var isValid: Bool {
        let keys = resolvedKeys()
        guard !keys.apiClientId.isEmpty, !keys.apiClientSecret.isEmpty else { return false }
        guard let url = URL(string: keys.baseUrl),
              let scheme = url.scheme,
              scheme == "http" || scheme == "https" else {
            return false
        }
        return true
    }

    static func decode(from data: Data) throws -> ImportedAPIEnvironmentConfig {
        let config = try JSONDecoder().decode(ImportedAPIEnvironmentConfig.self, from: data)
        guard config.isValid else {
            throw ImportedAPIEnvironmentError.invalidFields
        }
        return config
    }

    func prettyJSONString() -> String {
        let encoder = JSONEncoder()
        encoder.outputFormatting = [.prettyPrinted, .sortedKeys]
        guard let data = try? encoder.encode(self),
              let string = String(data: data, encoding: .utf8) else {
            return ""
        }
        return string
    }
}

enum ImportedAPIEnvironmentError: LocalizedError {
    case invalidFields

    var errorDescription: String? {
        switch self {
        case .invalidFields:
            "JSON 需包含非空的 apiClientId、apiClientSecret，以及有效的 baseUrl（http/https）。"
        }
    }
}

struct StoredAPIEnvironment: Codable, Equatable {
    var presets: CustomAPIEnvironmentConfig = .default
    var imported: ImportedAPIEnvironmentConfig?

    static let `default` = StoredAPIEnvironment()

    var usesImported: Bool { imported != nil }

    var keys: Keys {
        if let imported {
            return imported.resolvedKeys()
        }
        return presets.resolvedKeys()
    }
}

enum APIEnvironmentStore {
    private static let storageKey = "com.marriott.apiEnvironment"
    static let customClientIDStorageKey = "isCustomClientID"

    /// `@AppStorage` default is `true` and is not written until the value changes.
    /// Treat a missing key as custom so a fresh install matches the environment screen.
    static var usesCustomClientID: Bool {
        UserDefaults.standard.object(forKey: customClientIDStorageKey) as? Bool ?? true
    }

    static var selection: StoredAPIEnvironment {
        get { loadSelection() }
        set { saveSelection(newValue) }
    }

    static var currentKeys: Keys {
        selection.keys
    }

    static func setPresets(_ config: CustomAPIEnvironmentConfig) {
        var stored = selection
        stored.presets = sanitize(config)
        stored.imported = nil
        selection = stored
    }

    static func setImported(_ config: ImportedAPIEnvironmentConfig) {
        guard config.isValid else { return }
        var stored = selection
        stored.imported = config
        selection = stored
    }

    static func clearImported() {
        var stored = selection
        stored.imported = nil
        selection = stored
    }

    private static func sanitize(_ config: CustomAPIEnvironmentConfig) -> CustomAPIEnvironmentConfig {
        var sanitized = config
        if !APIEnvironment.presetCases.contains(sanitized.baseUrlEnvironment) {
            sanitized.baseUrlEnvironment = .tst1
        }
        return sanitized
    }

    private static func loadSelection() -> StoredAPIEnvironment {
        guard let data = UserDefaults.standard.data(forKey: storageKey),
              let selection = try? JSONDecoder().decode(StoredAPIEnvironment.self, from: data) else {
            return .default
        }
        return selection
    }

    private static func saveSelection(_ selection: StoredAPIEnvironment) {
        guard let data = try? JSONEncoder().encode(selection) else { return }
        UserDefaults.standard.set(data, forKey: storageKey)
    }
}

#endif
