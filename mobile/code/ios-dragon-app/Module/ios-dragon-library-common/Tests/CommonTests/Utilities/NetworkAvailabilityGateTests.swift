//
//  NetworkAvailabilityGateTests.swift
//  CommonTests
//

import Testing
@testable import Common

@Suite("NetworkAvailabilityGate tests")
@MainActor
struct NetworkAvailabilityGateTests {
    @Test("requestValidation sets shouldValidate")
    func requestValidation() async {
        let gate = NetworkAvailabilityGate()
        #expect(!gate.shouldValidate)

        gate.requestValidation()
        #expect(gate.shouldValidate)

        _ = await gate.validate()
        #expect(!gate.shouldValidate)
    }

    @Test("performValidationIfRequested returns nil when not requested")
    func skippedValidation() async {
        let gate = NetworkAvailabilityGate()
        let result = await gate.performValidationIfRequested()
        #expect(result == nil)
        #expect(gate.validationState == .idle)
    }

    @Test("reset clears gate state")
    func reset() async {
        let gate = NetworkAvailabilityGate()
        gate.requestValidation()
        _ = await gate.validate()

        gate.reset()
        #expect(gate.validationState == .idle)
        #expect(!gate.shouldValidate)
        #expect(gate.lastSnapshot == nil)
    }
}
