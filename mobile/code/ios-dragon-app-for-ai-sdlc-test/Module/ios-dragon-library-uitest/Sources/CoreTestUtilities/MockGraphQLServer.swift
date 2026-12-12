//
//  MockGraphQLServer.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 4/15/25.
//

import Foundation
import Swifter

/// Represents a GraphQL request with its operation name and optional variables.
///
/// Use this structure to register mock responses that match specific GraphQL operations
/// with or without variable matching.
///
/// Example:
/// ```swift
/// let request = GraphQLRequest(
///     operationName: "iOSChinaGuestProfileQuery",
///     variables: ["memberNumber": "526964228"]
/// )
/// ```
public struct GraphQLRequest {
    /// The name of the GraphQL operation (e.g., "iOSChinaGuestProfileQuery", "iOSChinaSignInUserQuery")
    public let operationName: String

    /// Optional variables dictionary for the GraphQL operation
    public let variables: [String: Any]?

    /// Creates a new GraphQL request.
    ///
    /// - Parameters:
    ///   - operationName: The GraphQL operation name
    ///   - variables: Optional dictionary of variables for the operation
    public init(operationName: String, variables: [String : Any]? = nil) {
        self.operationName = operationName
        self.variables = variables
    }
}

/// A local HTTP server for mocking GraphQL and REST endpoints in UI tests.
///
/// `MockGraphQLServer` uses the Swifter framework to create a local HTTP server that intercepts
/// network requests and returns predefined mock responses. This enables consistent, reliable UI testing
/// without requiring network connectivity or backend availability.
///
/// Features:
/// - GraphQL operation mocking with optional variable matching
/// - REST endpoint mocking with HTTP method and path matching
/// - Automatic mock file loading from bundle resources
/// - Fallback matching for partial variable matches
///
/// Example:
/// ```swift
/// let bundle = Bundle(for: MyUITests.self)
/// let server = MockGraphQLServer(bundle: bundle)
///
/// try server.start()
///
/// // Register a GraphQL mock
/// server.registerMockFile(named: "iOSChinaGuestProfileQuery")
///
/// // Register with variables
/// server.registerMockFile(
///     named: "iOSChinaSignInUserQuery",
///     variables: ["memberNumber": "526964228"]
/// )
///
/// // Use the server URL in your app
/// let graphQLURL = server.graphqlURL
/// ```
public class MockGraphQLServer {
    private let server = HttpServer()
    private var mockResponses: [(request: GraphQLRequest, data: Data)] = []
    private var mockRestResponses: [String: Data] = [:]
    private var availableMockFiles: [String: URL] = [:]
    private var availableRestMockFiles: [String: URL] = [:]
    private let bundle: Bundle
    private var assignedPort: in_port_t?

    /// Creates a new mock GraphQL server.
    ///
    /// - Parameter bundle: The bundle containing mock JSON files
    public init(bundle: Bundle) {
        self.bundle = bundle
    }

    /// Starts the mock HTTP server on a random available port.
    ///
    /// The server automatically configures:
    /// - GraphQL endpoint: `/v1/graph/ci/query/:operationName`
    /// - REST fallback handler for all other paths
    /// - Health check endpoint: `/health`
    ///
    /// - Parameter skipLoadingMocks: If `true`, skips automatic loading of JSON files from the bundle. Default is `false`.
    /// - Throws: An error if the server fails to start
    public func start(skipLoadingMocks: Bool = false) throws {
        /// Load mocks from provided bundle
        if !skipLoadingMocks {
            loadMocks()
        }

        /// Set up GraphQL
        server["v1/graph/ci/query/:operationName"] = { [weak self] request in
            guard let self = self else {
                return .internalServerError
            }
            
            /// Get Operation Names
            guard let operationName = request.params[":operationName"] else {
                return .badRequest(.text("Missing operationName"))
            }
            
            /// Handle requests
            var variables: [String: Any]? = nil
            let bodyData = Data(request.body)
            
            if !bodyData.isEmpty,
               let json = try? JSONSerialization.jsonObject(with: bodyData) as? [String: Any],
               let vars = json["variables"] as? [String: Any] {
                variables = vars
            }
            
            if let mockResponse = self.findMockResponse(operationName: operationName, variables: variables) {
                print("there's a mock for \(operationName)")
                return .raw(
                    200,
                    "OK",
                    [
                        "Content-Type": "application/json",
//                        "Cache-Control":
//                            "no-cache, no-store, must-revalidate",
//                        "Pragma": "no-cache",
//                        "Expires": "0",
                    ]
                ) { writer in
                    do {
                        try writer.write(mockResponse)
                    } catch {
                        print("Error with response \(error)")
                    }
                }
            } else {
                print("no mock found for \(operationName)")
            }

            let errorResponse = """
                {
                    "errors": [{
                        "message": "No mock response found."
                    }]
                }
                """.data(using: .utf8) ?? Data()

            return .raw(200, "OK", ["Content-Type": "application/json"]) {
                writer in
                do {
                    try writer.write(errorResponse)
                } catch {
                    print("Error with response \(error)")
                }
            }
        }

        /// Set up Rest
        server.notFoundHandler = { [weak self] request in
            guard let self = self else {
                return .internalServerError
            }

            if request.path.hasPrefix("/graph/") {
                return .notFound
            }

            print(
                "REST request recieved: \(request.method.uppercased()) \(request.path)"
            )

            let endpoint = "\(request.method.uppercased()) \(request.path)"
            let fullEndpoint = "\(request.method.uppercased()) \(request.path)"
            let pathComponents = request.path.components(separatedBy: "/")
            let lastComponent = pathComponents.last ?? ""
            let shortEndpoint =
                "\(request.method.uppercased()) /\(lastComponent)"

            if let mockResponse = self.mockRestResponses[endpoint] {
                print("Found Mock REST mock for: \(endpoint)")
                return .ok(.data(mockResponse, contentType: "application/json"))
            }

            if let mockResponse = self.mockRestResponses[fullEndpoint] {
                print("Found Mock REST mock for: \(fullEndpoint)")
                return .ok(.data(mockResponse, contentType: "application/json"))
            }

            if let mockResponse = self.mockRestResponses[shortEndpoint] {
                print("Found Mock REST mock for: \(shortEndpoint)")
                return .ok(.data(mockResponse, contentType: "application/json"))
            }

            let errorResponse = """
                {
                    "error": "No matching REST mock found for: \(endpoint)" 
                }
                """.data(using: .utf8) ?? Data()

            return .ok(.data(errorResponse, contentType: "application/json"))
        }

        try server.start(0, forceIPv4: true, priority: .default)
        print("Mock server started on port \(try server.port())")

        server["/health"] = { _ in
            return .ok(.text("Server is healthy"))
        }
    }

    /// Stops the mock HTTP server.
    ///
    /// Call this method in your test teardown to clean up server resources.
    public func stop() {
        server.stop()
    }

    // MARK: - GraphQL Mock Registration

    /// Registers a mock response for a GraphQL operation without variables.
    ///
    /// - Parameters:
    ///   - mockResponse: The JSON response data to return
    ///   - operationName: The GraphQL operation name (e.g., "iOSChinaGuestProfileQuery")
    public func register(mockResponse: Data, for operationName: String) {
        let request = GraphQLRequest(operationName: operationName, variables: nil)
        mockResponses.append((request: request, data: mockResponse))
    }

    /// Registers a mock response for a GraphQL operation with specific variables.
    ///
    /// This mock will only match requests with exactly matching variables.
    ///
    /// - Parameters:
    ///   - mockResponse: The JSON response data to return
    ///   - operationName: The GraphQL operation name (e.g., "iOSChinaSignInUserQuery")
    ///   - variables: The variables that must match for this mock to be used
    public func register(mockResponse: Data, for operationName: String, variables: [String: Any]) {
        let request = GraphQLRequest(operationName: operationName, variables: variables)
        mockResponses.append((request: request, data: mockResponse))
    }

    /// Registers a mock response for a GraphQL operation, converting a dictionary to JSON data.
    ///
    /// - Parameters:
    ///   - mockResponse: The dictionary to convert to JSON response data
    ///   - operationName: The GraphQL operation name
    ///   - variables: Optional variables that must match for this mock to be used
    public func register(mockResponse: Data, for operationName: String, variables: [String: Any]? = nil) {
        if let data = try? JSONSerialization.data(withJSONObject: mockResponse) {
            if let vars = variables {
                register(mockResponse: data, for: operationName, variables: vars)
            } else {
                register(mockResponse: data, for: operationName)
            }
        }
    }

    /// Registers a mock from a JSON file in the bundle.
    ///
    /// The file name (without extension) is used as the operation name.
    ///
    /// Example:
    /// ```swift
    /// // Loads "iOSChinaGuestProfileQuery.json" from the bundle
    /// server.registerMockFile(named: "iOSChinaGuestProfileQuery")
    /// ```
    ///
    /// - Parameters:
    ///   - fileName: The name of the JSON file (without extension)
    ///   - subdirectory: The subdirectory containing the mock file. Default is "GraphQLMocks".
    /// - Returns: `true` if the mock was successfully registered, `false` otherwise
    @discardableResult
    public func registerMockFile(
        named fileName: String,
        subdirectory: String = "GraphQLMocks"
    ) -> Bool {

        print("Looking for mock \(fileName)")

        if let url = availableMockFiles[fileName] {
            if let data = try? Data(contentsOf: url) {
                register(mockResponse: data, for: fileName)
                return true
            }
        }
        print("Couldn't load mock for \(fileName)")
        return false
    }

    /// Registers a mock from a JSON file in the bundle with specific variables.
    ///
    /// The file name (without extension) is used as the operation name. This mock will
    /// only match requests with the specified variables.
    ///
    /// Example:
    /// ```swift
    /// server.registerMockFile(
    ///     named: "iOSChinaSignInUserQuery",
    ///     variables: ["memberNumber": "526964228"]
    /// )
    /// ```
    ///
    /// - Parameters:
    ///   - fileName: The name of the JSON file (without extension)
    ///   - variables: The variables that must match for this mock to be used
    ///   - subdirectory: The subdirectory containing the mock file. Default is "GraphQLMocks".
    /// - Returns: `true` if the mock was successfully registered, `false` otherwise
    @discardableResult
    public func registerMockFile(
        named fileName: String,
        variables: [String: Any],
        subdirectory: String = "GraphQLMocks"
    ) -> Bool {

        print("Looking for mock \(fileName)")

        if let url = availableMockFiles[fileName] {
            if let data = try? Data(contentsOf: url) {
                register(mockResponse: data, for: fileName, variables: variables)
                return true
            }
        }
        print("Couldn't load mock for \(fileName)")
        return false
    }

    // MARK: - REST Mock Registration

    /// Registers a mock response for a REST endpoint.
    ///
    /// The endpoint should include the HTTP method and path.
    ///
    /// Example:
    /// ```swift
    /// server.registerRest(
    ///     mockResponse: jsonData,
    ///     for: "GET /api/hotels/123"
    /// )
    /// ```
    ///
    /// - Parameters:
    ///   - mockResponse: The JSON response data to return
    ///   - endpoint: The endpoint identifier in the format "METHOD /path" (e.g., "GET /api/hotels")
    public func registerRest(mockResponse: Data, for endpoint: String) {
        mockRestResponses[endpoint] = mockResponse
    }

    /// Registers an empty 200 OK response for a REST endpoint.
    ///
    /// Useful for mocking successful operations that return no content.
    ///
    /// - Parameter endpoint: The endpoint identifier in the format "METHOD /path"
    public func registerRestEmpty200(for endpoint: String) {
        let empty = Data()
        mockRestResponses[endpoint] = empty
    }

    /// Registers a REST mock from a JSON file in the bundle.
    ///
    /// The file name should follow the pattern: `METHOD_path_segments.json`
    /// For example: `GET_api_hotels.json` maps to `GET /api/hotels`
    ///
    /// - Parameters:
    ///   - fileName: The name of the JSON file (without extension)
    ///   - subdirectory: The subdirectory containing the mock file. Default is "RestMocks".
    /// - Returns: `true` if the mock was successfully registered, `false` otherwise
    @discardableResult
    public func registerRestMockFile(
        named fileName: String,
        subdirectory: String = "RestMocks"
    ) -> Bool {

        print("Looking for REST mock \(fileName)")

        if let url = availableRestMockFiles[fileName] {
            if let data = try? Data(contentsOf: url) {
                registerRest(mockResponse: data, for: fileName)
                return true
            }
        }
        print("Couldn't load mock for \(fileName)")
        return false
    }

    private func loadMocks() {
        /// Search for mocks in the GraphQLMocks directory
        var availableMocks: [String: URL] = [:]

        let allJsonPaths = bundle.paths(
            forResourcesOfType: "json",
            inDirectory: nil
        )

        for path in allJsonPaths {
            let url = URL(fileURLWithPath: path)
            let fileName = url.lastPathComponent
            let operationName = url.deletingPathExtension().lastPathComponent

            print("Found json \(fileName) for operation \(operationName)")

            availableMockFiles = availableMocks

            if !operationName.hasPrefix("GET_")
                && !operationName.hasPrefix("POST_")
                && !operationName.hasPrefix("PUT_")
                && !operationName.hasPrefix("DELETE_")
                && !operationName.hasPrefix("PATCH_")
            {
                availableMocks[operationName] = url
                availableMocks[operationName.lowercased()] = url

                for (operationName, url) in availableMocks {
                    if let data = try? Data(contentsOf: url) {
                        register(mockResponse: data, for: operationName)
                    }
                }
            } else {
                availableRestMockFiles[operationName] = url
                availableRestMockFiles[operationName.lowercased()] = url

                let endpoint = convertFileNameToEndpoint(operationName)
                if let data = try? Data(contentsOf: url) {
                    registerRest(mockResponse: data, for: endpoint)

                }
            }
        }
    }

    private func convertFileNameToEndpoint(_ filename: String) -> String {
        let parts = filename.components(separatedBy: "_")
        guard parts.count >= 2 else { return filename }

        let method = parts[0].uppercased()
        let pathParts = Array(parts[1...])
        let path = pathParts.joined(separator: "/")

        return "\(method) /\(path)"
    }

    // MARK: - Mock Management

    /// Removes all registered GraphQL mocks.
    ///
    /// Use this to reset the server state between tests or test scenarios.
    public func removeAllmocks() {
        mockResponses.removeAll()
    }

    // MARK: - Server URLs

    /// The base URL for GraphQL requests.
    ///
    /// Use this URL to configure your app's GraphQL client during testing.
    ///
    /// Example:
    /// ```swift
    /// if let url = server.graphqlURL {
    ///     // Configure your GraphQL client with this URL
    ///     apolloClient = ApolloClient(url: url)
    /// }
    /// ```
    ///
    /// - Returns: The GraphQL endpoint URL, or `nil` if the server is not running
    public var graphqlURL: URL? {
        do {
            let port = try server.port()
            return URL(string: "http://localhost:\(port)/v1/graph/ci")
        } catch {
            print("Can't get port going \(error)")
            return nil
        }
    }

    /// The base URL for REST requests.
    ///
    /// Use this URL to configure your app's REST client during testing.
    ///
    /// - Returns: The REST endpoint base URL, or `nil` if the server is not running
    public var restURL: URL? {
        do {
            let port = try server.port()
            return URL(string: "http://localhost:\(port)")
        } catch {
            print("Can't get port going \(error)")
            return nil
        }
    }
    
    // Find Matching Mock GraphQL Responses
    private func findMockResponse(operationName: String, variables: [String: Any]?) -> Data? {
        if let variables = variables {
            for stub in mockResponses.reversed() {
                if stub.request.operationName == operationName,
                   let stubVariables = stub.request.variables,
                   Self.variablesMatch(stubVariables, variables) {
                    return stub.data
                }
            }
            
            for stub in mockResponses.reversed() {
                if stub.request.operationName == operationName,
                   let stubVariables = stub.request.variables,
                   Self.variablesMatchPartial(stubVariables, variables) {
                    return stub.data
                }
            }
        }
        
        for stub in mockResponses.reversed() {
            if stub.request.operationName == operationName && stub.request.variables == nil {
                return stub.data
            }
        }
        
        return nil
    }
    
    internal static func variablesMatch(_ stub: [String: Any], _ incoming: [String: Any]) -> Bool {
        guard stub.keys.count == incoming.keys.count else { return false }
        
        for key in stub.keys {
            guard let stubValue = stub[key] else { return false }
            guard let incomingValue = incoming[key] else { return false }
            
            if !valuesMatch(stubValue, incomingValue) {
                return false
            }
        }
        
        return true
    }
    
    internal static func variablesMatchPartial(_ stub: [String: Any], _ incoming: [String: Any]) -> Bool {
        
        for (key, stubValue) in stub {
            guard let incomingValue = incoming[key] else { return false }
            
            if !valuesMatch(stubValue, incomingValue) {
                return false
            }
        }
        
        return true
    }
    
    private static func valuesMatch(_ v1: Any, _ v2: Any) -> Bool {
        // Handle Strings
        if let s1 = v1 as? String, let s2 = v2 as? String {
            return s1 == s2
        }
        
        // Handle numbers
        if let n1 = v1 as? NSNumber, let n2 = v2 as? NSNumber {
            return n1 == n2
        }
        
        // Handle Bools
        if let b1 = v1 as? Bool, let b2 = v2 as? Bool {
            return b1 == b2
        }
        
        // Handle Arrays
        if let a1 = v1 as? [Any], let a2 = v2 as? [Any] {
            guard a1.count == a2.count else { return false }
            for (idx, elem) in a1.enumerated() {
                if !valuesMatch(elem, a2[idx]) {
                    return false
                }
            }
        }
        
        // Handle Dictionaries
        if let d1 = v1 as? [String: Any], let d2 = v2 as? [String: Any] {
            return valuesMatch(d1, d2)
        }
        
        return false
    }
}
