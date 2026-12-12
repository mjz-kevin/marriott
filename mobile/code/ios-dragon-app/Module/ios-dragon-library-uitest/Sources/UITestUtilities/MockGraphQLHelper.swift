//
//  MockGraphQLHelper.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 4/15/25.
//

import CoreTestUtilities
import Foundation
import Swifter
import XCTest

@MainActor
public class MockGraphQLHelper {
    /// Create with bundle
    public static func create(withBundle bundle: Bundle) -> MockGraphQLHelper {
        return MockGraphQLHelper(bundle: bundle)
    }
    
    private let server: MockGraphQLServer
    
    private init(bundle: Bundle) {
        self.server = MockGraphQLServer(bundle: bundle)
    }
    
    public func setupServer(skipMockLoad: Bool = false) throws {
        try server.start(skipLoadingMocks: skipMockLoad)
    }
    
    public func tearDownServer() throws {
        server.removeAllmocks()
        server.stop()
    }
    
    @discardableResult
    public func loadMock(named fileName: String, subdirectory: String = "GraphQLMocks") -> Bool {
        return server.registerMockFile(named: fileName, subdirectory: subdirectory)
    }
    
    @discardableResult
    public func loadMock(named fileName: String, variables: [String: Any], subdirectory: String = "GraphQLMocks") -> Bool {
        return server.registerMockFile(named: fileName, variables: variables, subdirectory: subdirectory)
    }
    
    public func registerMock(data: [String: Any], for operationName: String) throws {
        let jsonData = try JSONSerialization.data(withJSONObject: data)
        server.register(mockResponse: jsonData, for: operationName)
    }
    
    public func registerMock(data: [String: Any], for operationName: String, variables: [String: Any]) throws {
        let jsonData = try JSONSerialization.data(withJSONObject: data)
        server.register(mockResponse: jsonData, for: operationName, variables: variables)
    }
    
    public func loadRestMock(named fileName: String, subdirectory: String = "RestMocks") -> Bool {
        return server.registerRestMockFile(named: fileName, subdirectory: subdirectory)
    }
    
    public func registerRestMock(data: [String: Any], for operationName: String) throws {
        let jsonData = try JSONSerialization.data(withJSONObject: data)
        server.registerRest(mockResponse: jsonData, for: operationName)        
    }
    
    public func registerRestMockEmpty200(for operationName: String) throws {        
        server.registerRestEmpty200(for: operationName)
    }
    
    public var graphQLEndpoint: URL {
        return server.graphqlURL!
    }
    
    public var restURL: URL {
        return server.restURL!
    }
    
    public func configureApp(_ app: XCUIApplication) {
        /// Set up Graph QL Endpoint
        app.launchEnvironment["GRAPHQL_START_SERVER"] = graphQLEndpoint.absoluteString
        app.launchEnvironment["REST_START_SERVER"] = restURL.absoluteString
        
    }
}
