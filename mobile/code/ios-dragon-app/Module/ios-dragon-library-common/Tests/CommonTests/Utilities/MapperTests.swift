//
//  MapperTests.swift
//  Common
//
//  Created by Paul Kim on 1/21/25.
//

import Testing
import Foundation
@testable import Common

// MARK: - Test Models

struct Response {
    var id: String
    var name: String?
    var connections: [Connection?]?

    struct Connection: Equatable {
        var count: Int?
        var edges: [Edge?]?

        struct Edge: Equatable {
            var node: Node?

            struct Node: Equatable {
                var id: Int
                var title: String?
                var tags: [String?]?
                var status: Status?
                var code: String?
                var lookup: Lookup?

                enum Status: String {
                    case active
                    case inactive
                    case pending
                }
            }
        }
    }
    
    struct Lookup: Equatable {
        var code: String?
        var description: String?
    }
}

struct DomainModel {
    var id: String
    var name: String
    var count: Int
    var items: [Item]

    struct Item {
        var id: Int
        var title: String?
        var tags: [String]
        var status: Status
        var code: Code?

        enum Status: String {
            case active
            case inactive
            case pending
        }
        
        enum Code: String {
            case a
            case b
            case c
        }
    }
    
    struct Lookup: Equatable {
        var code: String
        var description: String?
    }
}

extension DomainModel.Lookup {
    init(from lookup: Response.Lookup) throws {
        guard let code = lookup.code else {
            throw NSError(domain: "", code: 0)
        }
        self.code = code
        self.description = lookup.description
    }
}

// MARK: - Test Fixtures

enum TestData {

    static let nodes: [Response.Connection.Edge.Node] = [
        Response.Connection.Edge.Node(
            id: 1,
            title: "First Node",
            tags: ["tag1", "tag2", nil],
            status: .active,
            code: "a",
            lookup: Response.Lookup(code: "CODE_1", description: "First lookup")
        ),
        Response.Connection.Edge.Node(
            id: 2,
            title: nil,
            tags: [nil, "tag3"],
            status: .inactive,
            code: nil,
            lookup: Response.Lookup(code: nil, description: "Second lookup")
        ),
        Response.Connection.Edge.Node(
            id: 3,
            title: "Third Node",
            tags: [],
            status: nil,
            code: "PENDING",
            lookup: nil
        )
    ]

    static let edges: [Response.Connection.Edge] = [
        Response.Connection.Edge(node: nodes[0]),
        Response.Connection.Edge(node: nodes[1]),
        Response.Connection.Edge(node: nodes[2])
    ]

    static let connections: [Response.Connection] = [
        Response.Connection(
            count: 2,
            edges: [edges[0], nil, edges[1]]
        ),
        Response.Connection(
            count: 1,
            edges: [edges[2], nil]
        )
    ]

    static var response: Response {
        .init(
            id: "response-1",
            name: "Test Response",
            connections: connections
        )
    }
}

// MARK: - Tests

struct MapperTests {

    // MARK: - Basic Property Access

    @Test func testNonOptionalPropertyAccess() throws {
        let mapper = Mapper(from: TestData.response)
        let id = try mapper.id.getValue()
        #expect(id == "response-1")
    }

    @Test func testOptionalPropertyUnwrapping() throws {
        let mapper = Mapper(from: TestData.response)
        let name = try mapper.name.getValue()
        #expect(name == "Test Response")
    }

    @Test func testMissingOptionalPropertyThrows() {
        var response = TestData.response
        response.name = nil
        let mapper = Mapper(from: response)

        #expect(throws: MapperError.self) {
            try mapper.name.getValue()
        }
    }

    // MARK: - Array Access

    @Test func testArrayPropertyAccess() {
        let mapper = Mapper(from: TestData.response)
        let connections = mapper    // Mapper<Response>
            .connections            // MapperSequence<Connection>
            .getValues()            // [Connection]
        #expect(connections == TestData.connections)
    }

    @Test func testOptionalArrayPropertyAccess() {
        let mapper = Mapper(from: TestData.response)
        let edges = mapper          // Mapper<Response>
            .connections            // MapperSequence<Connection>
            .edges                  // MapperSequence<[Edge]>
            .getValues()            // [[Edge]]
        #expect(edges == [
            [TestData.edges[0], TestData.edges[1]],
            [TestData.edges[2]]
        ])
    }

    @Test func testOptionalArrayPropertyAccessFlattened() {
        let mapper = Mapper(from: TestData.response)
        let edges = mapper          // Mapper<Response>
            .connections            // MapperSequence<Connection>
            .edges                  // MapperSequence<[Edge]>
            .flattened              // MapperSequence<Edge>
            .getValues()            // [Edge]
        #expect(edges == TestData.edges)
    }

    @Test func testArrayOfOptionalsAccess() {
        let mapper = Mapper(from: TestData.response)
        let nodes = mapper          // Mapper<Response>
            .connections            // MapperSequence<Connection>
            .edges                  // MapperSequence<[Edge]>
            .node                   // MapperSequence<[Node]>
            .getValues()            // [[Node]]
        #expect(nodes == [
            [TestData.nodes[0], TestData.nodes[1]],
            [TestData.nodes[2]]
        ])
    }

    @Test func testArrayOfOptionalsAccessFlattened() {
        let mapper = Mapper(from: TestData.response)
        let nodes = mapper          // Mapper<Response>
            .connections            // MapperSequence<Connection>
            .edges                  // MapperSequence<[Edge]>
            .flattened              // MapperSequence<Edge>
            .node                   // MapperSequence<Node>
            .getValues()            // [Node]
        #expect(nodes == TestData.nodes)
    }

    @Test func testNestedArrayAccess() {
        let mapper = Mapper(from: TestData.response)
        let tags = mapper           // Mapper<Response>
            .connections            // MapperSequence<Connection>
            .edges                  // MapperSequence<[Edge]>
            .node                   // MapperSequence<[Node]>
            .tags                   // MapperSequence<[[String]]>
            .getValues()            // [[[String]]]
        #expect(tags == [
            [["tag1", "tag2"], ["tag3"]],
            [[]]
        ])
    }

    @Test func testNestedArrayAccessWithSingleFlatten() {
        let mapper = Mapper(from: TestData.response)
        let tags = mapper           // Mapper<Response>
            .connections            // MapperSequence<Connection>
            .edges                  // MapperSequence<[Edge]>
            .node                   // MapperSequence<[Node]>
            .tags                   // MapperSequence<[[String]]>
            .flattened              // MapperSequence<[String]>
            .getValues()            // [[String]]
        #expect(tags == [
            ["tag1", "tag2"],
            ["tag3"],
            []
        ])
    }

    @Test func testNestedArrayAccessFullyFlattened() {
        let mapper = Mapper(from: TestData.response)
        let tags = mapper           // Mapper<Response>
            .connections            // MapperSequence<Connection>
            .edges                  // MapperSequence<[Edge]>
            .flattened              // MapperSequence<Edge>
            .node                   // MapperSequence<Node>
            .tags                   // MapperSequence<[String]>
            .flattened              // MapperSequence<String>
            .getValues()            // [String]
        #expect(tags == ["tag1", "tag2", "tag3"])
    }

    @Test func testOptionalArrayOfOptionalsAccess() {
        let mapper = Mapper(from: TestData.response)
        let nodes = mapper          // Mapper<Response>
            .connections            // MapperSequence<Connection>
            .first()                // Mapper<Connection>
            .edges                  // MapperSequence<Edge>
            .node                   // MapperSequence<Node>
            .getValues()            // [Node]
        #expect(nodes == [TestData.nodes[0], TestData.nodes[1]])
    }

    // MARK: - Transformations

    @Test func testMapWithThrowingTransform() throws {
        let mapper = Mapper(from: TestData.nodes[0])
        let domainLookup = try mapper       // Mapper<Node>
            .lookup                         // Mapper<Lookup>
            .map(DomainModel.Lookup.init)   // Mapper<DomainModel.Lookup>
            .getValue()                     // DomainModel.Lookup
        let expectedLookup = DomainModel.Lookup(
            code: "CODE_1",
            description: "First lookup"
        )
        #expect(domainLookup == expectedLookup)
    }

    @Test func testMapWithFailableTransform() throws {
        let mapper = Mapper(from: TestData.nodes[0])
        let domainStatus = try mapper           // Mapper<Node>
            .status                             // Mapper<Node.Status>
            .rawValue                           // Mapper<String>
            .map(DomainModel.Item.Status.init)  // Mapper<DomainModel.Item.Status>
            .getValue()                         // DomainModel.Item.Status
        #expect(domainStatus == .active)
    }

    @Test func testMapWithFailableTransformReturnsNil() {
        let mapper = Mapper(from: TestData.nodes[2])
        #expect(throws: MapperError.self) {
            let _ = try mapper                      // Mapper<Node>
                .code                               // Mapper<String>
                .map(DomainModel.Item.Code.init)    // Mapper<DomainModel.Item.Code>
                .getValue()                         // Code
        }
    }

    @Test func testMapReturningArray() {
        let mapper = Mapper(from: TestData.connections[0])
        let edges = mapper              // Mapper<Connection>
            .map { $0.edges ?? [] }     // MapperSequence<Edge>
            .getValues()                // [Edge]
        #expect(edges == [TestData.edges[0], TestData.edges[1]])
    }

    // MARK: - Validation

    @Test func testValidationSuccess() throws {
        let mapper = Mapper(from: TestData.nodes[0])
        let id = try mapper         // Mapper<Node>
            .id                     // Mapper<Int>
            .validate { $0 > 0 }    // Mapper<Int>
            .getValue()             // Int
        #expect(id == 1)
    }

    @Test func testValidationFailure() {
        let mapper = Mapper(from: TestData.nodes[0])
        #expect(throws: MapperError.self) {
            let _ = try mapper          // Mapper<Node>
                .id                     // Mapper<Int>
                .validate { $0 > 100 }  // Mapper<Int>
                .getValue()             // Int
        }
    }

    // MARK: - Error Propagation

    @Test func testErrorPropagationThroughChain() {
        let mapper = Mapper(from: TestData.nodes[1])
        #expect(throws: MapperError.self) {
            try mapper                      // Mapper<Node>
                .title                      // Mapper<String> (nil - error propagates)
                .map { $0.uppercased() }    // Mapper<String> (skipped)
                .validate { !$0.isEmpty }   // Mapper<String> (skipped)
                .getValue()                 // String
        }
    }

    @Test func testErrorPropagationThroughMap() {
        let mapper = Mapper(from: TestData.nodes[1])
        #expect(throws: Error.self) {
            try mapper                          // Mapper<Node>
                .lookup                         // Mapper<Lookup>
                .map(DomainModel.Lookup.init)   // Mapper<DomainModel.Lookup> (throws)
                .getValue()                     // DomainModel.Lookup
        }
    }

    @Test func testErrorPropagationThroughValidation() {
        let mapper = Mapper(from: TestData.nodes[0])
        #expect(throws: MapperError.self) {
            try mapper                  // Mapper<Node>
                .id                     // Mapper<Int>
                .validate { $0 < 0 }    // Mapper<Int> (fails - error propagates)
                .map { $0 * 2 }         // Mapper<Int> (skipped)
                .getValue()             // Int
        }
    }

    // MARK: - Terminal Operations

    @Test func testGetValue() throws {
        let mapper = Mapper(from: TestData.response)
        let id = try mapper     // Mapper<Response>
            .id                 // Mapper<String>
            .getValue()         // String
        #expect(id == "response-1")
    }

    @Test func testGetValueThrows() {
        let mapper = Mapper(from: TestData.nodes[1])
        #expect(throws: MapperError.self) {
            try mapper          // Mapper<Node>
                .title          // Mapper<String> (nil - throws)
                .getValue()     // String
        }
    }

    @Test func testGetOptionalValue() {
        let mapper = Mapper(from: TestData.nodes[1])
        let title = mapper              // Mapper<Node>
            .title                      // Mapper<String> (nil - error)
            .getOptionalValue()         // String?
        #expect(title == nil)
    }

    @Test func testGetValueWithFallback() {
        let mapper = Mapper(from: TestData.nodes[1])
        let title = mapper              // Mapper<Node>
            .title                      // Mapper<String> (nil - error)
            .getValue(or: "Default")    // String
        #expect(title == "Default")
    }

    // MARK: - Complex Chaining

    @Test func testNestedPropertyAccess() throws {
        let mapper = Mapper(from: TestData.response)
        let lookupCode = try mapper         // Mapper<Response>
            .connections                    // MapperSequence<Connection>
            .first()                        // Mapper<Connection>
            .edges                          // MapperSequence<Edge>
            .first()                        // Mapper<Edge>
            .node                           // Mapper<Node>
            .lookup                         // Mapper<Lookup>
            .code                           // Mapper<String>
            .getValue()                     // String
        #expect(lookupCode == "CODE_1")
    }

    @Test func testChainedArrayAccess() {
        let mapper = Mapper(from: TestData.response)
        let allNodeIds = mapper             // Mapper<Response>
            .connections                    // MapperSequence<Connection>
            .edges                          // MapperSequence<[Edge]>
            .flattened                      // MapperSequence<Edge>
            .node                           // MapperSequence<Node>
            .id                             // MapperSequence<Int>
            .getValues()                    // [Int]
        #expect(allNodeIds == [1, 2, 3])
    }

    @Test func testChainedMapOperations() throws {
        let mapper = Mapper(from: TestData.nodes[0])
        let processedTitle = try mapper                             // Mapper<Node>
            .title                                                  // Mapper<String>
            .map { $0.lowercased() }                                // Mapper<String>
            .map { $0.replacingOccurrences(of: " ", with: "_") }    // Mapper<String>
            .validate { !$0.isEmpty }                               // Mapper<String>
            .getValue()                                             // String
        #expect(processedTitle == "first_node")
    }

    @Test func testMixedChainWithArraysAndMaps() {
        let mapper = Mapper(from: TestData.response)
        let uppercasedTitles = mapper       // Mapper<Response>
            .connections                    // MapperSequence<Connection>
            .edges                          // MapperSequence<[Edge]>
            .flattened                      // MapperSequence<Edge>
            .node                           // MapperSequence<Node>
            .title                          // MapperSequence<String>
            .map { $0.uppercased() }        // MapperSequence<String>
            .getValues()                    // [String]
        #expect(uppercasedTitles == ["FIRST NODE", "THIRD NODE"])
    }

    // MARK: - MapperSequence Operations

    @Test func testSequenceFilter() {
        let mapper = Mapper(from: TestData.response)
        let activeNodes = mapper                // Mapper<Response>
            .connections                        // MapperSequence<Connection>
            .edges                              // MapperSequence<[Edge]>
            .flattened                          // MapperSequence<Edge>
            .node                               // MapperSequence<Node>
            .filter { $0.status == .active }    // MapperSequence<Node>
            .getValues()                        // [Node]
        #expect(activeNodes == [TestData.nodes[0]])
    }

    @Test func testSequenceFilterWithNoMatches() {
        let mapper = Mapper(from: TestData.response)
        let pendingNodes = mapper               // Mapper<Response>
            .connections                        // MapperSequence<Connection>
            .edges                              // MapperSequence<[Edge]>
            .flattened                          // MapperSequence<Edge>
            .node                               // MapperSequence<Node>
            .filter { $0.status == .pending }   // MapperSequence<Node>
            .getValues()                        // [Node]
        #expect(pendingNodes == [])
    }

    @Test func testSequenceFirst() throws {
        let mapper = Mapper(from: TestData.response)
        let firstNode = try mapper      // Mapper<Response>
            .connections                // MapperSequence<Connection>
            .edges                      // MapperSequence<[Edge]>
            .flattened                  // MapperSequence<Edge>
            .node                       // MapperSequence<Node>
            .first()                    // Mapper<Node>
            .getValue()                 // Node
        #expect(firstNode == TestData.nodes[0])
    }

    @Test func testSequenceFirstOnEmptySequence() {
        let mapper = Mapper(from: TestData.response)
        #expect(throws: MapperError.self) {
            try mapper                              // Mapper<Response>
                .connections                        // MapperSequence<Connection>
                .edges                              // MapperSequence<[Edge]>
                .flattened                          // MapperSequence<Edge>
                .node                               // MapperSequence<Node>
                .filter { $0.status == .pending }   // MapperSequence<Node> (empty)
                .first()                            // Mapper<Node>
                .getValue()                         // Node
        }
    }

    @Test func testSequenceFirstWhere() throws {
        let mapper = Mapper(from: TestData.response)
        let inactiveNode = try mapper                   // Mapper<Response>
            .connections                                // MapperSequence<Connection>
            .edges                                      // MapperSequence<[Edge]>
            .flattened                                  // MapperSequence<Edge>
            .node                                       // MapperSequence<Node>
            .first(where: { $0.status == .inactive })   // Mapper<Node>
            .getValue()                                 // Node
        #expect(inactiveNode == TestData.nodes[1])
    }

    @Test func testSequenceFirstWhereNotFound() {
        let mapper = Mapper(from: TestData.response)
        #expect(throws: MapperError.self) {
            try mapper                                      // Mapper<Response>
                .connections                                // MapperSequence<Connection>
                .edges                                      // MapperSequence<[Edge]>
                .flattened                                  // MapperSequence<Edge>
                .node                                       // MapperSequence<Node>
                .first(where: { $0.status == .pending })    // Mapper<Node>
                .getValue()                                 // Node
        }
    }

    @Test func testSequenceSortedByKeyPath() {
        let mapper = Mapper(from: TestData.response)
        let sortedNodes = mapper        // Mapper<Response>
            .connections                // MapperSequence<Connection>
            .edges                      // MapperSequence<[Edge]>
            .flattened                  // MapperSequence<Edge>
            .node                       // MapperSequence<Node>
            .sorted(by: \.id)           // MapperSequence<Node>
            .getValues()                // [Node]
        #expect(sortedNodes == [TestData.nodes[0], TestData.nodes[1], TestData.nodes[2]])
    }

    @Test func testSequenceSortedByKeyPathWithComparator() {
        let mapper = Mapper(from: TestData.response)
        let sortedNodes = mapper        // Mapper<Response>
            .connections                // MapperSequence<Connection>
            .edges                      // MapperSequence<[Edge]>
            .flattened                  // MapperSequence<Edge>
            .node                       // MapperSequence<Node>
            .sorted(by: \.id, >)        // MapperSequence<Node>
            .getValues()                // [Node]
        #expect(sortedNodes == [TestData.nodes[2], TestData.nodes[1], TestData.nodes[0]])
    }

    @Test func testSequenceSortedWithCustomComparator() {
        let mapper = Mapper(from: TestData.response)
        let sortedConnections = mapper                  // Mapper<Response>
            .connections                                // MapperSequence<Connection>
            .sorted { $0.count ?? 0 > $1.count ?? 0 }   // MapperSequence<Connection>
            .getValues()                                // [Connection]
        #expect(sortedConnections == [TestData.connections[0], TestData.connections[1]])
    }

    @Test func testSequenceReduce() throws {
        let mapper = Mapper(from: TestData.response)
        let totalCount = try mapper             // Mapper<Response>
            .connections                        // MapperSequence<Connection>
            .reduce(0) { $0 + ($1.count ?? 0) } // Mapper<Int>
            .getValue()                         // Int
        #expect(totalCount == 3)
    }

    @Test func testSequenceMapWithSourceTransform() {
        let mapper = Mapper(from: TestData.response)
        let nodeIds = mapper                // Mapper<Response>
            .connections                    // MapperSequence<Connection>
            .edges                          // MapperSequence<[Edge]>
            .flattened                      // MapperSequence<Edge>
            .node                           // MapperSequence<Node>
            .map { $0.id * 10 }             // MapperSequence<Int>
            .getValues()                    // [Int]
        #expect(nodeIds == [10, 20, 30])
    }

//    @Test func testSequenceMapWithMapperTransform() throws {
//        let mapper = Mapper(from: TestData.response)
//        let lookupCodes = mapper            // Mapper<Response>
//            .connections                    // MapperSequence<Connection>
//            .edges                          // MapperSequence<[Edge]>
//            .flattened                      // MapperSequence<Edge>
//            .node                           // MapperSequence<Node>
//            .map { nodeMapper in            // MapperSequence<String>
//                try nodeMapper.lookup.code.getValue()
//            }
//            .getValues()                    // [String]
//        #expect(lookupCodes == ["CODE_1"])
//    }

    @Test func testSequenceCompactMapFilteringNils() {
        let mapper = Mapper(from: TestData.response)
        let activeIds = mapper              // Mapper<Response>
            .connections                    // MapperSequence<Connection>
            .edges                          // MapperSequence<[Edge]>
            .flattened                      // MapperSequence<Edge>
            .node                           // MapperSequence<Node>
            .compactMap { node in           // MapperSequence<Int>
                node.status == .active ? node.id : nil
            }
            .getValues()                    // [Int]
        #expect(activeIds == [1])
    }

    @Test func testSequenceCompactMapWithAllNils() {
        let mapper = Mapper(from: TestData.response)
        let pendingIds = mapper             // Mapper<Response>
            .connections                    // MapperSequence<Connection>
            .edges                          // MapperSequence<[Edge]>
            .flattened                      // MapperSequence<Edge>
            .node                           // MapperSequence<Node>
            .compactMap { node in           // MapperSequence<Int>
                node.status == .pending ? node.id : nil
            }
            .getValues()                    // [Int]
        #expect(pendingIds == [])
    }

    @Test func testSequenceCompactMapWithNoNils() {
        let mapper = Mapper(from: TestData.response)
        let allIds = mapper                 // Mapper<Response>
            .connections                    // MapperSequence<Connection>
            .edges                          // MapperSequence<[Edge]>
            .flattened                      // MapperSequence<Edge>
            .node                           // MapperSequence<Node>
            .compactMap { node in           // MapperSequence<Int>
                node.id * 10
            }
            .getValues()                    // [Int]
        #expect(allIds == [10, 20, 30])
    }

    @Test func testSequenceCompactMapWithOptionalChaining() {
        let mapper = Mapper(from: TestData.response)
        let titles = mapper                 // Mapper<Response>
            .connections                    // MapperSequence<Connection>
            .edges                          // MapperSequence<[Edge]>
            .flattened                      // MapperSequence<Edge>
            .node                           // MapperSequence<Node>
            .compactMap { $0.title }        // MapperSequence<String>
            .getValues()                    // [String]
        #expect(titles == ["First Node", "Third Node"])
    }

    @Test func testSequenceGetValues() {
        let mapper = Mapper(from: TestData.response)
        let allNodes = mapper               // Mapper<Response>
            .connections                    // MapperSequence<Connection>
            .edges                          // MapperSequence<[Edge]>
            .flattened                      // MapperSequence<Edge>
            .node                           // MapperSequence<Node>
            .getValues()                    // [Node]
        #expect(allNodes == TestData.nodes)
    }

    @Test func testSequenceGetValuesIgnoresErrors() {
        let mapper = Mapper(from: TestData.response)
        let titles = mapper                 // Mapper<Response>
            .connections                    // MapperSequence<Connection>
            .edges                          // MapperSequence<[Edge]>
            .flattened                      // MapperSequence<Edge>
            .node                           // MapperSequence<Node>
            .title                          // MapperSequence<String>
            .getValues()                    // [String]
        #expect(titles == ["First Node", "Third Node"])
    }
}
