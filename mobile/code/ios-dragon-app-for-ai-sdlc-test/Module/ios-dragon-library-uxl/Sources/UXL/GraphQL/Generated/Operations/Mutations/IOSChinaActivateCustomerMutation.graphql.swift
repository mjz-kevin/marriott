// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaActivateCustomerMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaActivateCustomerMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaActivateCustomerMutation($activateCustomerInput: ActivateCustomerInput!) { activateCustomer(input: $activateCustomerInput) { __typename rewardsNumber status { __typename ...iOSChinaUXLResponseStatusFragment } } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var activateCustomerInput: ActivateCustomerInput

    public init(activateCustomerInput: ActivateCustomerInput) {
      self.activateCustomerInput = activateCustomerInput
    }

    @_spi(Unsafe) public var __variables: Variables? { ["activateCustomerInput": activateCustomerInput] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("activateCustomer", ActivateCustomer?.self, arguments: ["input": .variable("activateCustomerInput")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaActivateCustomerMutation.Data.self
      ] }

      /// Activate an existing customer profile
      public var activateCustomer: ActivateCustomer? { __data["activateCustomer"] }

      public init(
        activateCustomer: ActivateCustomer? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Mutation.typename,
          "activateCustomer": activateCustomer._fieldData,
        ])
      }

      /// ActivateCustomer
      ///
      /// Parent Type: `ActivateCustomerResponse`
      nonisolated public struct ActivateCustomer: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.ActivateCustomerResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("rewardsNumber", String?.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaActivateCustomerMutation.Data.ActivateCustomer.self
        ] }

        /// Generated loyalty rewards number
        public var rewardsNumber: String? { __data["rewardsNumber"] }
        /// Error or success status
        public var status: [Status?]? { __data["status"] }

        public init(
          rewardsNumber: String? = nil,
          status: [Status?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.ActivateCustomerResponse.typename,
            "rewardsNumber": rewardsNumber,
            "status": status._fieldData,
          ])
        }

        /// ActivateCustomer.Status
        ///
        /// Parent Type: `EnrollAndActivateCustomerStatus`
        nonisolated public struct Status: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.EnrollAndActivateCustomerStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaActivateCustomerMutation.Data.ActivateCustomer.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          public init(
            __typename: String
          ) {
            self.init(unsafelyWithData: [
              "__typename": __typename,
            ])
          }

          /// ActivateCustomer.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaActivateCustomerMutation.Data.ActivateCustomer.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaUXLResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaActivateCustomerMutation.Data.ActivateCustomer.Status.self,
              IOSChinaActivateCustomerMutation.Data.ActivateCustomer.Status.AsResponseStatus.self,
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

}