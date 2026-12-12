import Testing
@testable import UXL
import Foundation

struct EAPITests {

    @Test("Trying a default connection")
    func makeURLRequest() async throws {
        print("Sample Test")
    }

    @Test func postWithBodyReturnsInsteadOfRecursing() async throws {
        let service = try EAPIService(graphURL: "https://example.invalid", interceptors: [])
        let body = ["isRedemption": "false"]

        let post: Result<UXLEmptyResponse, EAPIError> = await service.request(
            method: .POST,
            path: "/firstcopy/resv",
            headers: nil,
            params: nil,
            body: body
        )
        let security: Result<UXLEmptyResponse, EAPIError> = await service.requestSecurity(
            method: .POST,
            path: "/firstcopy/resv",
            headers: nil,
            params: nil,
            body: Optional(body)
        )

        // Recursion would never return. Network failure is expected for this host.
        #expect(Self.isTerminal(post))
        #expect(Self.isTerminal(security))
    }

    private static func isTerminal<T>(_ result: Result<T, EAPIError>) -> Bool {
        switch result {
        case .success, .failure: true
        }
    }
}

