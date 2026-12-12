//
//  EdgeOneInterceptor.swift
//  DragonApp
//
//  Created by mai092 on 2026/3/26.
//

import UXL
import Apollo
import Foundation
import ClientAttestation

private let attestTokenKey = "EO-Attest-Token"
private let attestChallengeKey = "EO-Attest-Challenge".lowercased()

final class EdgeOneInterceptor {
    private let attestationCoordinator = AttestationCoordinator()

    init() {}
    
    private func callSDKAttestation(challengeId: String) async throws -> String {
        guard let clientAttestation = ClientAttestation.sharedInstance() else {
            throw AttestationError.noClientAttestation
        }
        return try await withCheckedThrowingContinuation { continuation in
            let attestParams = AttestParams()
            attestParams.attestId = challengeId
            
            clientAttestation.attest(with: attestParams) { token, error in
                if let token {
                    continuation.resume(returning: token)
                } else {
                    continuation.resume(throwing: error ?? AttestationError.unexpectedError(error))
                }
            }
        }
    }
    
    func addingAttestToken(_ request: inout URLRequest) async {
        let token = await ClientAttestation.sharedInstance()?.token() ?? ""
        request.setValue(token, forHTTPHeaderField: attestTokenKey)
    }
    
    func performAttestation(_ challengeId: String, request: inout URLRequest) async throws {
        let newToken = try await attestationCoordinator.performAttestation() { [weak self] in
            guard let self else { throw AttestationError.interceptorDeallocated }
            return try await self.callSDKAttestation(challengeId: challengeId)
        }
        request.setValue(newToken, forHTTPHeaderField: attestTokenKey)
    }
    
    func challengeId(in response: HTTPURLResponse) -> String? {
        func getChallengeId(_ allHeaderFields: [AnyHashable : Any]) -> String? {
            allHeaderFields.first { (key, _) in (key.base as? String)?.lowercased() == attestChallengeKey }?.value as? String
        }
        
        guard response.statusCode == 428, let challengeId = getChallengeId(response.allHeaderFields) else {
            return nil
        }
        return challengeId
    }
}

extension EdgeOneInterceptor: UXLHTTPInterceptor {
    func intercept(
        request: URLRequest,
        next: @Sendable (URLRequest) async throws -> Apollo.HTTPResponse
    ) async throws -> Apollo.HTTPResponse {

        var modifiedRequest = request
        await addingAttestToken(&modifiedRequest)

        let response = try await next(modifiedRequest)
        guard let challengeId = challengeId(in: response.response) else {
            return response
        }
        
        var retryRequest = request
        try await performAttestation(challengeId, request: &retryRequest)
        return try await next(retryRequest)
    }
}

extension EdgeOneInterceptor: EAPIInterceptor {
    func interceptRequest(_ request: URLRequest) async throws -> URLRequest {
        var modifiedRequest = request
        await addingAttestToken(&modifiedRequest)
        return modifiedRequest
    }

    func interceptResponse(
        request: URLRequest,
        response: HTTPURLResponse,
        data: Data,
        retryWith: @Sendable (URLRequest) async throws -> (Data, HTTPURLResponse)
    ) async throws -> (Data, HTTPURLResponse) {
        guard let challengeId = challengeId(in: response) else {
            return (data, response)
        }
        
        var retryRequest = request
        try await performAttestation(challengeId, request: &retryRequest)
        return try await retryWith(retryRequest)
    }
}

private actor AttestationCoordinator {

    private var ongoingTask: Task<String, Error>?

    func performAttestation(
        performer: @escaping @Sendable () async throws -> String
    ) async throws -> String {

        if let existing = ongoingTask {
            return try await existing.value
        }

        let task = Task { try await performer() }
        ongoingTask = task

        defer { ongoingTask = nil }

        return try await task.value
    }
}

private enum AttestationError: Error {
    case interceptorDeallocated
    case noClientAttestation
    case unexpectedError(Swift.Error?)
}
