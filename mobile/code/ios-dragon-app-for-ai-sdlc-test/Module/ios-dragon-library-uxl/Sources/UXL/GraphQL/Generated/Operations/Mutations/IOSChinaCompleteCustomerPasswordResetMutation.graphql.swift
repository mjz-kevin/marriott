// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaCompleteCustomerPasswordResetMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaCompleteCustomerPasswordResetMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaCompleteCustomerPasswordResetMutation($input: CompleteCustomerPasswordResetInput!) { completeCustomerPasswordReset(input: $input) { __typename email status { __typename ...iOSChinaUXLResponseStatusFragment } } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var input: CompleteCustomerPasswordResetInput

    public init(input: CompleteCustomerPasswordResetInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("completeCustomerPasswordReset", CompleteCustomerPasswordReset?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCompleteCustomerPasswordResetMutation.Data.self
      ] }

      /// Complete password reset
      public var completeCustomerPasswordReset: CompleteCustomerPasswordReset? { __data["completeCustomerPasswordReset"] }

      public init(
        completeCustomerPasswordReset: CompleteCustomerPasswordReset? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Mutation.typename,
          "completeCustomerPasswordReset": completeCustomerPasswordReset._fieldData,
        ])
      }

      /// CompleteCustomerPasswordReset
      ///
      /// Parent Type: `UpdateCustomerPasswordResponse`
      nonisolated public struct CompleteCustomerPasswordReset: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.UpdateCustomerPasswordResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("email", String?.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCompleteCustomerPasswordResetMutation.Data.CompleteCustomerPasswordReset.self
        ] }

        /// Email address used for reset
        public var email: String? { __data["email"] }
        /// Error or success status
        public var status: [Status?]? { __data["status"] }

        public init(
          email: String? = nil,
          status: [Status?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.UpdateCustomerPasswordResponse.typename,
            "email": email,
            "status": status._fieldData,
          ])
        }

        /// CompleteCustomerPasswordReset.Status
        ///
        /// Parent Type: `UpdateCustomerPasswordStatus`
        nonisolated public struct Status: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.UpdateCustomerPasswordStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaCompleteCustomerPasswordResetMutation.Data.CompleteCustomerPasswordReset.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          public init(
            __typename: String
          ) {
            self.init(unsafelyWithData: [
              "__typename": __typename,
            ])
          }

          /// CompleteCustomerPasswordReset.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaCompleteCustomerPasswordResetMutation.Data.CompleteCustomerPasswordReset.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaUXLResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaCompleteCustomerPasswordResetMutation.Data.CompleteCustomerPasswordReset.Status.self,
              IOSChinaCompleteCustomerPasswordResetMutation.Data.CompleteCustomerPasswordReset.Status.AsResponseStatus.self,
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