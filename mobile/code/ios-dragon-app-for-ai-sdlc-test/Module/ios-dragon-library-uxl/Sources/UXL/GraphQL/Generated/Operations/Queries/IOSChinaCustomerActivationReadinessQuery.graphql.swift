// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaCustomerActivationReadinessQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaCustomerActivationReadinessQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaCustomerActivationReadinessQuery($customerActivationReadinessInput: CustomerActivationReadinessInput!) { customerActivationReadiness(input: $customerActivationReadinessInput) { __typename email number programs { __typename code description } status { __typename ...iOSChinaUXLResponseStatusFragment } } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var customerActivationReadinessInput: CustomerActivationReadinessInput

    public init(customerActivationReadinessInput: CustomerActivationReadinessInput) {
      self.customerActivationReadinessInput = customerActivationReadinessInput
    }

    @_spi(Unsafe) public var __variables: Variables? { ["customerActivationReadinessInput": customerActivationReadinessInput] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customerActivationReadiness", CustomerActivationReadiness?.self, arguments: ["input": .variable("customerActivationReadinessInput")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCustomerActivationReadinessQuery.Data.self
      ] }

      /// Check customer's activation readiness
      public var customerActivationReadiness: CustomerActivationReadiness? { __data["customerActivationReadiness"] }

      public init(
        customerActivationReadiness: CustomerActivationReadiness? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Query.typename,
          "customerActivationReadiness": customerActivationReadiness._fieldData,
        ])
      }

      /// CustomerActivationReadiness
      ///
      /// Parent Type: `CustomerActivationReadinessResponse`
      nonisolated public struct CustomerActivationReadiness: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.CustomerActivationReadinessResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("email", String?.self),
          .field("number", String?.self),
          .field("programs", [Program?]?.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCustomerActivationReadinessQuery.Data.CustomerActivationReadiness.self
        ] }

        public var email: String? { __data["email"] }
        public var number: String? { __data["number"] }
        public var programs: [Program?]? { __data["programs"] }
        public var status: [Status?]? { __data["status"] }

        public init(
          email: String? = nil,
          number: String? = nil,
          programs: [Program?]? = nil,
          status: [Status?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.CustomerActivationReadinessResponse.typename,
            "email": email,
            "number": number,
            "programs": programs._fieldData,
            "status": status._fieldData,
          ])
        }

        /// CustomerActivationReadiness.Program
        ///
        /// Parent Type: `Lookup`
        nonisolated public struct Program: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String.self),
            .field("description", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCustomerActivationReadinessQuery.Data.CustomerActivationReadiness.Program.self
          ] }

          /// Unique language-independent identifier
          public var code: String { __data["code"] }
          /// In-language description
          public var description: String? { __data["description"] }

          public init(
            code: String,
            description: String? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": UXLGraph.Objects.Lookup.typename,
              "code": code,
              "description": description,
            ])
          }
        }

        /// CustomerActivationReadiness.Status
        ///
        /// Parent Type: `ResponseStatus`
        nonisolated public struct Status: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .fragment(IOSChinaUXLResponseStatusFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCustomerActivationReadinessQuery.Data.CustomerActivationReadiness.Status.self,
            IOSChinaUXLResponseStatusFragment.self
          ] }

          /// Name of the status - Not found, Unprocessable entity
          public var code: String { __data["code"] }
          /// httpStatus code like 422, 412
          public var httpStatus: Int? { __data["httpStatus"] }
          /// Response message from API response
          public var messages: [Message] { __data["messages"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaUXLResponseStatusFragment: IOSChinaUXLResponseStatusFragment { _toFragment() }
          }

          public init(
            __typename: String,
            code: String,
            httpStatus: Int? = nil,
            messages: [Message]
          ) {
            self.init(unsafelyWithData: [
              "__typename": __typename,
              "code": code,
              "httpStatus": httpStatus,
              "messages": messages._fieldData,
            ])
          }

          public typealias Message = IOSChinaUXLResponseStatusFragment.Message
        }
      }
    }
  }

}