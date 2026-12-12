//
//  RemoteConfigurationManagerTests.swift
//  Common
//
//  Created by Cursor on 2026/7/9.
//

import Foundation
import Testing
@testable import Common

@Suite(.serialized)
struct RemoteConfigurationManagerTests {
    @Test("Retries remote configuration fetch once after failure", .tags(.currentWorkSet))
    func retriesRemoteConfigurationFetchOnceAfterFailure() async {
        let cacheKey = "remote_configuration_retry_success"
        UserDefaults.standard.removeObject(forKey: cacheKey)
        let responseData = Data(#"{"value":"remote"}"#.utf8)
        let url = URL(string: "https://example.com/mobileconfig_cn.json")!
        let session = MockURLSession(results: [
            .failure(URLError(.timedOut)),
            .success((responseData, Self.httpResponse(url: url, statusCode: 200)))
        ])
        let manager = RemoteConfigurationManager<TestConfiguration>(
            defaultValue: TestConfiguration(value: "default"),
            remoteURL: url,
            cacheKey: cacheKey,
            urlSession: session,
            remoteFetchRetryDelay: .milliseconds(0)
        )

        await manager.waitForLoad()

        #expect(manager.configuration.value == "remote")
        #expect(session.requestCount == 2)
        #expect(session.requests.allSatisfy { $0.cachePolicy == .reloadIgnoringLocalCacheData })
    }

    @Test("Stops retrying after one retry failure", .tags(.currentWorkSet))
    func stopsRetryingAfterOneRetryFailure() async {
        let cacheKey = "remote_configuration_retry_failure"
        UserDefaults.standard.removeObject(forKey: cacheKey)
        let url = URL(string: "https://example.com/featureflags_ios_cn_v2.json")!
        let session = MockURLSession(results: [
            .failure(URLError(.timedOut)),
            .failure(URLError(.networkConnectionLost))
        ])
        let manager = RemoteConfigurationManager<TestConfiguration>(
            defaultValue: TestConfiguration(value: "default"),
            remoteURL: url,
            cacheKey: cacheKey,
            urlSession: session,
            remoteFetchRetryDelay: .milliseconds(0)
        )

        await manager.waitForLoad()

        #expect(manager.configuration.value == "default")
        #expect(session.requestCount == 2)
    }

    private static func httpResponse(url: URL, statusCode: Int) -> HTTPURLResponse {
        HTTPURLResponse(
            url: url,
            statusCode: statusCode,
            httpVersion: nil,
            headerFields: nil
        )!
    }
}

private struct TestConfiguration: Codable, Sendable {
    let value: String
}

private final class MockURLSession: RemoteConfigurationURLSessionProtocol, @unchecked Sendable {
    private let lock = NSLock()
    private var results: [Result<(Data, URLResponse), Error>]
    private var capturedRequests: [URLRequest] = []

    var requestCount: Int {
        lock.withLock { capturedRequests.count }
    }

    var requests: [URLRequest] {
        lock.withLock { capturedRequests }
    }

    init(results: [Result<(Data, URLResponse), Error>]) {
        self.results = results
    }

    func data(for request: URLRequest) async throws -> (Data, URLResponse) {
        let result = lock.withLock {
            capturedRequests.append(request)
            return results.isEmpty ? .failure(URLError(.unknown)) : results.removeFirst()
        }

        return try result.get()
    }
}
