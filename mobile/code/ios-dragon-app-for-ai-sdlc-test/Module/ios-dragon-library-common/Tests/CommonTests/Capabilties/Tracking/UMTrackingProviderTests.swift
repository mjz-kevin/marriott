//
//  UMTrackingProviderTests.swift
//  CommonTests
//

import Foundation
import Testing
@testable import Common

@Suite("UMTrackingProvider install deeplink")
struct UMTrackingProviderTests {

    @Test
    func makeInstallDeeplinkConcatenatesParams() {
        let url = UMTrackingProvider.makeInstallDeeplink(from: [
            "install_params": [
                "fid": "discover",
                "tab": "ins"
            ]
        ])

        #expect(url?.scheme == "marriottcn")
        #expect(url?.host == "mobile")
        #expect(url?.compactQueryParameters == [
            "fid": "discover",
            "tab": "ins"
        ])
    }

    @Test
    func makeInstallDeeplinkUsesNestedInstallParams() {
        let url = UMTrackingProvider.makeInstallDeeplink(from: [
            "install_params": [
                "fid": "HI",
                "m": "SHAJW"
            ]
        ])

        #expect(url?.compactQueryParameters == [
            "fid": "HI",
            "m": "SHAJW"
        ])
    }

    @Test
    func makeInstallDeeplinkSkipsEmptyAndNonScalarValues() {
        let url = UMTrackingProvider.makeInstallDeeplink(from: [
            "install_params": [
                "fid": "sr",
                "empty": "",
                "nested": ["k": "v"],
                "list": ["a"],
                "null": NSNull()
            ]
        ])

        #expect(url?.compactQueryParameters == ["fid": "sr"])
    }

    @Test
    func makeInstallDeeplinkReturnsNilWhenParamsAreEmpty() {
        #expect(UMTrackingProvider.makeInstallDeeplink(from: [:]) == nil)
        #expect(UMTrackingProvider.makeInstallDeeplink(from: ["install_params": [:]]) == nil)
    }

    @Test
    func makeInstallDeeplinkIgnoresTopLevelKeysWithoutInstallParams() {
        #expect(UMTrackingProvider.makeInstallDeeplink(from: [
            "fid": "discover",
            "tab": "ins"
        ]) == nil)
    }

    @Test
    func installTrackingParamsPrefersNestedInstallParams() {
        let nested: [AnyHashable: Any] = ["campaign_code": "spring_sale"]
        let params: [AnyHashable: Any] = [
            "install_params": nested,
            "ignored": "value"
        ]

        let trackingParams = UMTrackingProvider.installTrackingParams(from: params)
        #expect(trackingParams["campaign_code"] as? String == "spring_sale")
        #expect(trackingParams["ignored"] == nil)
        #expect(UMTrackingProvider.installTrackingParams(from: ["fid": "discover"]).isEmpty)
    }
}
