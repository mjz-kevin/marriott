//
//  MboxManager.swift
//  MBoxes
//
//  Created by Ethan on 2025/8/28.
//

import Foundation
import AEPTarget
import Common

public protocol MboxComponent: Codable, Sendable {}

public final actor Mbox {
    
    public static let shared: Mbox = Mbox()
    
    public static func configure(with delegate: MboxDelegate) {
        Task { await Mbox.shared.setDelegate(delegate) }
    }
    
    private weak var delegate: MboxDelegate?
    
    private func setDelegate(_ delegate: MboxDelegate) {
        self.delegate = delegate
    }
}

public extension Mbox {
    
    func fetchMBox<T: MboxComponent>(with request: Request) async throws -> T {
        let name = request.name.rawValue
        
        let targetParameters = TargetParameters(
            parameters: ((delegate?.defaultParameter ?? [:]) + request.parameters).reduce(into: [String: String](), { result, next in
                result[next.key.rawValue] = next.value
            })
        )
        
        let defaultContent = request.defaultContent ?? ""
        
        return try await withCheckedThrowingContinuation { continuation in
            let request = TargetRequest(mboxName: name, defaultContent: defaultContent) {
                if $0 == defaultContent {
                    /*
                     A one-time retry mechanism is designed to handle occasional network issues on one hand,
                     and more importantly, to address failures that may occur during the first API request
                     after Adobe Target's initial initialization, due to the incomplete initialization process.

                     The handling of Global iOS is simpler and more straightforward.
                     They intentionally delay the first API request by 0.05 seconds.
                     However, after testing, I found that this delay almost never resolves the issue.
                     To ensure the first API request succeeds, a delay of at least 1 second is required,
                     which is unacceptable.
                     */
                    let retryRequest = TargetRequest(mboxName: name, defaultContent: defaultContent) {
                        do {
                            let model: T = try JSONDecoder.decode(from: $0)
                            continuation.resume(returning: model)
                        } catch {
                            continuation.resume(throwing: DecodingError
                                .typeMismatch(T.self, .init(codingPath: [],
                                                            debugDescription: "DecodingError")))
                        }
                    }
                    Target.retrieveLocationContent([retryRequest], with: targetParameters)
                } else {
                    do {
                        let model: T = try JSONDecoder.decode(from: $0)
                        continuation.resume(returning: model)
                    } catch {
                        continuation.resume(throwing: DecodingError
                            .typeMismatch(T.self, .init(codingPath: [],
                                                        debugDescription: "DecodingError")))
                    }
                }
            }
            Target.retrieveLocationContent([request], with: targetParameters)
        }
    }
    
    func fetchMBoxes(with requests: [TypedRequest]) async throws -> [Mbox.Name: MboxComponent] {
        let coordinator = RequestCoordinator()
        await coordinator.prepareRequests(for: requests, defaultParameters: delegate?.defaultParameter ?? [:])
        
        return try await withThrowingTaskGroup(of: (Mbox.Name, MboxComponent?).self) { group in
            
            for request in requests {
                group.addTask { [request] in
                    let data = try await withCheckedThrowingContinuation { continuation in
                        Task {
                            await coordinator.registerContinuation(for: request.name, continuation: continuation)
                        }
                    }
                    return (request.name, data)
                }
            }
            
            await coordinator.executeRequests()
            
            var results = [Mbox.Name: MboxComponent]()
            for try await (name, data) in group {
                results[name] = data
            }
            return results
        }
    }
}

private extension Mbox {
    
    actor RequestCoordinator {
        var continuations = [Mbox.Name: CheckedContinuation<MboxComponent?, Error>]()
        var targetRequests = [TargetRequest]()
        
        var dataReceived = [Mbox.Name: Bool]()
        var firstDataReceived: Bool = false
        
        fileprivate func prepareRequests(for requests: [TypedRequest], defaultParameters: [Parameter: String]) {
            dataReceived = requests.reduce(into: [Mbox.Name: Bool]()) { result, next in
                result[next.name] = false
            }
            for request in requests {
                let defaultContent = request.defaultContent ?? ""
                let targetParameters = TargetParameters(
                    parameters: (defaultParameters + request.parameters).reduce(into: [String: String](), { result, next in
                        result[next.key.rawValue] = next.value
                    })
                )
                let targetRequest = TargetRequest(mboxName: request.name.rawValue, defaultContent: defaultContent, targetParameters: targetParameters) { [weak self] json in
                    guard let self else { return }
                    Task {
                        if json == defaultContent {
                            /*
                             A one-time retry mechanism is designed to handle occasional network issues on one hand,
                             and more importantly, to address failures that may occur during the first API request
                             after Adobe Target's initial initialization, due to the incomplete initialization process.

                             The handling of Global iOS is simpler and more straightforward.
                             They intentionally delay the first API request by 0.05 seconds.
                             However, after testing, I found that this delay almost never resolves the issue.
                             To ensure the first API request succeeds, a delay of at least 1 second is required,
                             which is unacceptable.
                             */
                            if await !firstDataReceived {
                                await executeRequests()
                            } else {
                                if await dataReceived[request.name] == true {
                                    await handleResponse(for: request, json: json)
                                }
                            }
                        } else {
                            await handleResponse(for: request, json: json)
                        }
                        await markReceived(name: request.name)
                        await markFirstDataReceived()
                    }
                }
                targetRequests.append(targetRequest)
            }
        }
        
        fileprivate func registerContinuation(for name: Mbox.Name, continuation: CheckedContinuation<MboxComponent?, Error>) {
            continuations[name] = continuation
        }
        
        fileprivate func executeRequests() {
            Target.retrieveLocationContent(targetRequests, with: nil)
        }
        
        private func handleResponse(for request: TypedRequest, json: String?) {
            let model = try? request.responseType.decode(from: json)
            continuations[request.name]?.resume(returning: model)
            continuations[request.name] = nil
        }
        
        private func markFirstDataReceived() {
            firstDataReceived = true
        }
        
        private func markReceived(name: Mbox.Name) {
            dataReceived[name] = true
        }
    }
}
