//
//  NetworkPathTests.swift
//  CommonTests
//

import Testing
@testable import Common

@Suite("NetworkPath snapshot tests")
struct NetworkPathTests {
    @Test("Snapshot isSatisfied reflects status")
    func isSatisfied() {
        let online = NetworkPath.Snapshot(
            status: .satisfied,
            interfaces: [.wifi],
            isExpensive: false,
            isConstrained: false
        )
        #expect(online.isSatisfied)
        #expect(online.usesWiFi)
        #expect(!online.usesCellular)

        let offline = NetworkPath.Snapshot(
            status: .unsatisfied(.cellularDenied),
            interfaces: [],
            isExpensive: false,
            isConstrained: false
        )
        #expect(!offline.isSatisfied)
    }

    @Test("logAttributes includes path fields when snapshot is available")
    func logAttributes() {
        let snapshot = NetworkPath.Snapshot(
            status: .satisfied,
            interfaces: [.wifi, .cellular],
            isExpensive: true,
            isConstrained: false
        )

        let attributes = NetworkPath.logAttributes(from: snapshot)
        #expect(attributes["network_status"] as? String == "satisfied")
        #expect(attributes["network_interfaces"] as? String == "wifi,cellular")
        #expect(attributes["network_is_expensive"] as? Bool == true)
        #expect(attributes["network_is_constrained"] as? Bool == false)
    }

    @Test("logAttributes reports path_not_ready when snapshot is nil")
    func logAttributesWhenNil() {
        let attributes = NetworkPath.logAttributes(from: nil)
        #expect(attributes["network_status"] as? String == "unknown")
        #expect(attributes["network_status_reason"] as? String == "path_not_ready")
    }
}
