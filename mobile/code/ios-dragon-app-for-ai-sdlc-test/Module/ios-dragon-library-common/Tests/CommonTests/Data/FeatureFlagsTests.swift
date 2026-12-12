//
//  FeatureFlagsTests.swift
//  Common
//
//  Created by Cursor on 2026/7/7.
//

import Foundation
import Testing
@testable import Common

@Suite(.serialized)
struct FeatureFlagsTests {
    @Test("Decodes bool and version condition feature flags", .tags(.currentWorkSet))
    func decodesBoolAndVersionConditionFeatureFlags() throws {
        let json = """
        {
            "exploreRateCodeEnabled": false,
            "MRTQRVAssociateRateFeature": ">=26.5.0",
            "MRTLoyaltyQualifiedRateValidation": "<=26.5.0",
            "MRTLoyaltyCorporateQualifiedRateValidation": "=26.5.0",
            "MRTQRVCorporateRateFeature": ">26.5.0",
            "MRTDiscoverLoyaltySubTabCMS": "<26.5.0",
            "MRTLoyaltyDidiFeatureEnabled": ">=26.5.0"
        }
        """

        let configuration = try decodeConfiguration(json, appVersion: "26.5.0")

        #expect(configuration.resolvedValue(for: .exploreRateCodeEnabled) == false)
        #expect(configuration.resolvedValue(for: .mRTQRVAssociateRateFeature) == true)
        #expect(configuration.resolvedValue(for: .mRTLoyaltyQualifiedRateValidation) == true)
        #expect(configuration.resolvedValue(for: .mRTLoyaltyCorporateQualifiedRateValidation) == true)
        #expect(configuration.resolvedValue(for: .mRTQRVCorporateRateFeature) == false)
        #expect(configuration.resolvedValue(for: .mRTDiscoverLoyaltySubTabCMS) == false)
        #expect(configuration.resolvedValue(for: .mMRTLoyaltyDidiFeatureEnabled) == true)
    }

    @Test("Evaluates exclusive version condition boundaries", .tags(.currentWorkSet))
    func evaluatesExclusiveVersionConditionBoundaries() throws {
        let json = """
        {
            "MRTQRVCorporateRateFeature": ">26.5.0",
            "MRTDiscoverLoyaltySubTabCMS": "<26.5.0"
        }
        """

        let laterConfiguration = try decodeConfiguration(json, appVersion: "26.5.1")
        let earlierConfiguration = try decodeConfiguration(json, appVersion: "26.4.9")

        #expect(laterConfiguration.resolvedValue(for: .mRTQRVCorporateRateFeature) == true)
        #expect(laterConfiguration.resolvedValue(for: .mRTDiscoverLoyaltySubTabCMS) == false)
        #expect(earlierConfiguration.resolvedValue(for: .mRTQRVCorporateRateFeature) == false)
        #expect(earlierConfiguration.resolvedValue(for: .mRTDiscoverLoyaltySubTabCMS) == true)
    }

    @Test("Treats missing and invalid conditions as defaults", .tags(.currentWorkSet))
    func treatsMissingAndInvalidConditionsAsDefaults() throws {
        let json = """
        {
            "MRTQRVAssociateRateFeature": "26.5.0",
            "MRTQRVCorporateRateFeature": "==26.5.0",
            "MRTDynamicHostFeature": 1
        }
        """

        let configuration = try decodeConfiguration(json, appVersion: "26.5.0")

        #expect(configuration.resolvedValue(for: .mRTQRVAssociateRateFeature) == true)
        #expect(configuration.resolvedValue(for: .mRTQRVCorporateRateFeature) == false)
        #expect(configuration.resolvedValue(for: .mMRTDynamicHostFeature) == false)
        #expect(configuration.resolvedValue(for: .mRTSearchQuickAccessFilter) == false)
    }

    @Test("Compares version parts numerically", .tags(.currentWorkSet))
    func comparesVersionPartsNumerically() {
        #expect(VersionComparator.compare("26.5", "26.5.0") == 0)
        #expect(VersionComparator.compare("26.5.1", "26.5.0") == 1)
        #expect(VersionComparator.compare("26.10.0", "26.5.0") == 1)
        #expect(VersionComparator.compare("26.4.9", "26.5.0") == -1)
        #expect(VersionComparator.compare("26.5.beta", "26.5.0") == nil)
    }

    @Test("Builds FeatureFlags accessors from decoded configuration", .tags(.currentWorkSet))
    func buildsFeatureFlagsAccessorsFromDecodedConfiguration() throws {
        let json = """
        {
            "MRTQRVAssociateRateFeature": ">=26.5.0",
            "MRTLoyaltyQualifiedRateValidation": "<26.5.0",
            "MRTLoyaltyDidiFeatureEnabled": ">=26.5.0"
        }
        """

        let configuration = try decodeConfiguration(json, appVersion: "26.5.0")
        let flags = FeatureFlags(with: configuration)

        #expect(flags.mRTQRVAssociateRateFeature == true)
        #expect(flags.mRTLoyaltyQualifiedRateValidation == false)
        #expect(flags.mMRTLoyaltyDidiFeatureEnabled == true)
    }

    @Test("Preserves raw version conditions when encoding cache", .tags(.currentWorkSet))
    func preservesRawVersionConditionsWhenEncodingCache() throws {
        let json = """
        {
            "MRTQRVAssociateRateFeature": ">=26.5.0",
            "MRTLoyaltyDidiFeatureEnabled": ">=26.5.0"
        }
        """

        let oldVersionConfiguration = try decodeConfiguration(json, appVersion: "26.4.9")
        #expect(oldVersionConfiguration.resolvedValue(for: .mRTQRVAssociateRateFeature) == false)
        #expect(oldVersionConfiguration.resolvedValue(for: .mMRTLoyaltyDidiFeatureEnabled) == false)

        let encodedCache = try JSONEncoder().encode(oldVersionConfiguration)
        let refreshedConfiguration = try decodeConfiguration(encodedCache, appVersion: "26.5.0")

        #expect(refreshedConfiguration.resolvedValue(for: .mRTQRVAssociateRateFeature) == true)
        #expect(refreshedConfiguration.resolvedValue(for: .mMRTLoyaltyDidiFeatureEnabled) == true)
        #expect(String(data: encodedCache, encoding: .utf8)?.contains("\">=26.5.0\"") == true)
        #expect(String(data: encodedCache, encoding: .utf8)?.contains("\"MRTLoyaltyDidiFeatureEnabled\"") == true)
    }

    @Test("Ignores unknown JSON keys", .tags(.currentWorkSet))
    func ignoresUnknownJSONKeys() throws {
        let json = """
        {
            "MRTQRVAssociateRateFeature": ">=26.5.0",
            "UnknownFutureFlag": true
        }
        """

        let configuration = try decodeConfiguration(json, appVersion: "26.5.0")
        let encodedCache = try JSONEncoder().encode(configuration)

        #expect(configuration.resolvedValue(for: .mRTQRVAssociateRateFeature) == true)
        #expect(String(data: encodedCache, encoding: .utf8)?.contains("UnknownFutureFlag") == false)
    }

    @Test("Registry covers all bundle fallback keys", .tags(.currentWorkSet))
    func registryCoversAllBundleFallbackKeys() throws {
        let bundleURL = try #require(
            Bundle.module.url(forResource: "featureflags_ios_cn_v2", withExtension: "json")
        )
        let bundleData = try Data(contentsOf: bundleURL)
        let bundleObject = try #require(JSONSerialization.jsonObject(with: bundleData) as? [String: Any])

        for key in bundleObject.keys {
            #expect(FeatureFlagKey(rawValue: key) != nil)
        }
    }

    private func decodeConfiguration(_ json: String, appVersion: String) throws -> FeatureFlagConfiguration {
        try decodeConfiguration(Data(json.utf8), appVersion: appVersion)
    }

    private func decodeConfiguration(_ data: Data, appVersion: String) throws -> FeatureFlagConfiguration {
        let decoder = JSONDecoder()
        decoder.userInfo[.featureFlagAppVersion] = appVersion

        return try decoder.decode(FeatureFlagConfiguration.self, from: data)
    }
}
