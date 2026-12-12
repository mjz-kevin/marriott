//
//  FeatureFlags.swift
//  Common
//
//  Created by mhou516 on 2026/2/2.
//

import Foundation

extension CodingUserInfoKey {
    static let featureFlagAppVersion = CodingUserInfoKey(rawValue: "featureFlagAppVersion")!
}

enum FeatureFlagJSONValue: Codable, Sendable {
    case bool(Bool)
    case condition(String)

    init(from decoder: Decoder) throws {
        let container = try decoder.singleValueContainer()

        if let value = try? container.decode(Bool.self) {
            self = .bool(value)
            return
        }

        if let value = try? container.decode(String.self) {
            self = .condition(value)
            return
        }

        throw DecodingError.typeMismatch(
            FeatureFlagJSONValue.self,
            DecodingError.Context(
                codingPath: decoder.codingPath,
                debugDescription: "Expected a Bool or version condition String."
            )
        )
    }

    func encode(to encoder: Encoder) throws {
        var container = encoder.singleValueContainer()

        switch self {
        case .bool(let value):
            try container.encode(value)
        case .condition(let value):
            try container.encode(value)
        }
    }
}

enum FeatureFlagConditionEvaluator {
    static func resolve(
        _ value: FeatureFlagJSONValue?,
        defaultValue: Bool,
        appVersion: String
    ) -> Bool {
        guard let value else { return defaultValue }

        switch value {
        case .bool(let boolValue):
            return boolValue
        case .condition(let condition):
            return evaluate(condition, appVersion: appVersion) ?? defaultValue
        }
    }

    private static func evaluate(_ condition: String, appVersion: String) -> Bool? {
        let trimmedCondition = condition.trimmingCharacters(in: .whitespacesAndNewlines)
        let operators = [">=", "<=", ">", "<", "="]

        guard let operatorValue = operators.first(where: { trimmedCondition.hasPrefix($0) }) else {
            return nil
        }

        let version = trimmedCondition
            .dropFirst(operatorValue.count)
            .trimmingCharacters(in: .whitespacesAndNewlines)

        guard let comparison = VersionComparator.compare(appVersion, version) else {
            return nil
        }

        switch operatorValue {
        case ">=":
            return comparison >= 0
        case "<=":
            return comparison <= 0
        case ">":
            return comparison > 0
        case "<":
            return comparison < 0
        case "=":
            return comparison == 0
        default:
            return nil
        }
    }
}

// MARK: - Feature Flag Registry

public enum FeatureFlagKey: String, CaseIterable, Sendable {
    case exploreRateCodeEnabled = "exploreRateCodeEnabled"
    case mRTQRVAssociateRateFeature = "MRTQRVAssociateRateFeature"
    case mRTLoyaltyQualifiedRateValidation = "MRTLoyaltyQualifiedRateValidation"
    case mRTLoyaltyCorporateQualifiedRateValidation = "MRTLoyaltyCorporateQualifiedRateValidation"
    case mRTQRVCorporateRateFeature = "MRTQRVCorporateRateFeature"
    case mRTDiscoverLoyaltySubTabCMS = "MRTDiscoverLoyaltySubTabCMS"
    case mRTSearchQuickAccessFilter = "MRTSearchQuickAccessFilter"
    case mMRTDynamicHostFeature = "MRTDynamicHostFeature"
    case mMRTCNClientIDEnabled = "MRTCNClientIDEnabled"
    case mMRTLoyaltyDidiFeatureEnabled = "MRTLoyaltyDidiFeatureEnabled"
    case mRTOnePageRLM = "MRTOnePageRLM"
    case mRTBearWithUsMessagingP1Feature = "MRTBearWithUsMessagingP1Feature"

    public var propertyName: String {
        String(describing: self)
    }

    var defaultValue: Bool {
        switch self {
        case .exploreRateCodeEnabled,
             .mRTQRVAssociateRateFeature,
             .mRTLoyaltyQualifiedRateValidation:
            return true
        case .mRTLoyaltyCorporateQualifiedRateValidation,
             .mRTQRVCorporateRateFeature,
             .mRTDiscoverLoyaltySubTabCMS,
             .mRTSearchQuickAccessFilter,
             .mMRTDynamicHostFeature,
             .mMRTCNClientIDEnabled,
             .mMRTLoyaltyDidiFeatureEnabled,
             .mRTOnePageRLM,
             .mRTBearWithUsMessagingP1Feature:
            return false
        }
    }

    static func key(forPropertyName name: String) -> FeatureFlagKey? {
        allCases.first { $0.propertyName == name }
    }
}

// MARK: - Feature Flag Configuration

public struct FeatureFlagConfiguration: Codable, Sendable {
    private var appVersion: String
    private var rawValues: [String: FeatureFlagJSONValue]

    public static let cachedKey: String = "cached_feature_flags_v2"

    public init(appVersion: String = Bundle.main.appShortVersion ?? "0.0.0") {
        self.appVersion = appVersion
        self.rawValues = [:]
    }

    public init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: RegistryCodingKey.self)
        appVersion = decoder.userInfo[.featureFlagAppVersion] as? String ?? Bundle.main.appShortVersion ?? "0.0.0"

        var rawValues: [String: FeatureFlagJSONValue] = [:]
        for key in FeatureFlagKey.allCases {
            let codingKey = RegistryCodingKey(stringValue: key.rawValue)
            guard container.contains(codingKey) else { continue }

            do {
                if let value = try container.decodeIfPresent(FeatureFlagJSONValue.self, forKey: codingKey) {
                    rawValues[key.rawValue] = value
                }
            } catch {
                continue
            }
        }
        self.rawValues = rawValues
    }

    public func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: RegistryCodingKey.self)
        for key in FeatureFlagKey.allCases {
            guard let value = rawValues[key.rawValue] else { continue }
            try container.encode(value, forKey: RegistryCodingKey(stringValue: key.rawValue))
        }
    }

    func resolvedValue(for key: FeatureFlagKey) -> Bool {
        FeatureFlagConditionEvaluator.resolve(
            rawValues[key.rawValue],
            defaultValue: key.defaultValue,
            appVersion: appVersion
        )
    }

    public var featureFlags: FeatureFlags {
        .init(with: self)
    }

    private struct RegistryCodingKey: CodingKey {
        var stringValue: String
        var intValue: Int?

        init(stringValue: String) {
            self.stringValue = stringValue
        }

        init?(intValue: Int) {
            nil
        }
    }
}

// MARK: - Feature Flags

public struct FeatureFlags: Codable, Sendable {
    public static let cachedKey: String = "cached_feature_flags_model"
    private var features: [String: Bool] = [:]

    private var cachedFeatures: [String: Bool] {
        guard let data = UserDefaults.standard.data(forKey: Self.cachedKey) else { return [:] }
        return (try? JSONDecoder().decode(FeatureFlags.self, from: data).features) ?? [:]
    }

    public var cachedOrRemoteFeatures: [String: Bool] {
        var merged = features
        for key in FeatureFlagKey.allCases {
            merged[key.propertyName] = merged[key.propertyName] ?? key.defaultValue
        }
        for (key, value) in cachedFeatures {
            merged[key] = value
        }
        return merged
    }

    public var exploreRateCodeEnabled: Bool { value(for: .exploreRateCodeEnabled) }
    public var mRTQRVAssociateRateFeature: Bool { value(for: .mRTQRVAssociateRateFeature) }
    public var mRTLoyaltyQualifiedRateValidation: Bool { value(for: .mRTLoyaltyQualifiedRateValidation) }
    public var mRTLoyaltyCorporateQualifiedRateValidation: Bool { value(for: .mRTLoyaltyCorporateQualifiedRateValidation) }
    public var mRTQRVCorporateRateFeature: Bool { value(for: .mRTQRVCorporateRateFeature) }
    public var mRTDiscoverLoyaltySubTabCMS: Bool { value(for: .mRTDiscoverLoyaltySubTabCMS) }
    public var mRTSearchQuickAccessFilter: Bool { value(for: .mRTSearchQuickAccessFilter) }
    public var mMRTDynamicHostFeature: Bool { value(for: .mMRTDynamicHostFeature) }
    public var mMRTCNClientIDEnabled: Bool { value(for: .mMRTCNClientIDEnabled) }
    public var mMRTLoyaltyDidiFeatureEnabled: Bool { value(for: .mMRTLoyaltyDidiFeatureEnabled) }
    public var mRTOnePageRLM: Bool { value(for: .mRTOnePageRLM) }
    public var mRTBearWithUsMessagingP1Feature: Bool { value(for: .mRTBearWithUsMessagingP1Feature) }

    public init() {
        self.init(with: FeatureFlagConfiguration())
    }

    public init(with configuration: FeatureFlagConfiguration) {
        self.features = FeatureFlagKey.allCases.reduce(into: [:]) { result, key in
            result[key.propertyName] = configuration.resolvedValue(for: key)
        }
    }

    public init(dict: [String: Bool]) {
        self.features = dict
    }

    public func saveToCache() {
        if let data = try? JSONEncoder().encode(self) {
            UserDefaults.standard.set(data, forKey: Self.cachedKey)
        }
    }

    public func remoteValue(for key: String) -> Bool {
        if let flagKey = FeatureFlagKey.key(forPropertyName: key) {
            return features[flagKey.propertyName] ?? flagKey.defaultValue
        }
        return features[key] ?? false
    }

    private func value(for key: FeatureFlagKey) -> Bool {
        cachedOrRemoteFeatures[key.propertyName] ?? key.defaultValue
    }
}
