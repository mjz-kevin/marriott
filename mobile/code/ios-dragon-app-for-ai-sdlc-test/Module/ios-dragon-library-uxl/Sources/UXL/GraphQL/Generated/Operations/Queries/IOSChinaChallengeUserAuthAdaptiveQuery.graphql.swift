// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaChallengeUserAuthAdaptiveQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaChallengeUserAuthAdaptiveQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaChallengeUserAuthAdaptiveQuery($input: ChallengeUserAdaptiveInput!) { challengeUserAdaptive(input: $input) { __typename sessionId status { __typename ...iOSChinaUXLResponseStatusFragment } } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var input: ChallengeUserAdaptiveInput

    public init(input: ChallengeUserAdaptiveInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("challengeUserAdaptive", ChallengeUserAdaptive.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaChallengeUserAuthAdaptiveQuery.Data.self
      ] }

      /// Generate and Send OTP to either phone number or email address
      public var challengeUserAdaptive: ChallengeUserAdaptive { __data["challengeUserAdaptive"] }

      public init(
        challengeUserAdaptive: ChallengeUserAdaptive
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Query.typename,
          "challengeUserAdaptive": challengeUserAdaptive._fieldData,
        ])
      }

      /// ChallengeUserAdaptive
      ///
      /// Parent Type: `ChallengeUserAdaptiveResponse`
      nonisolated public struct ChallengeUserAdaptive: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.ChallengeUserAdaptiveResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("sessionId", String?.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaChallengeUserAuthAdaptiveQuery.Data.ChallengeUserAdaptive.self
        ] }

        /// Session id Identifier from ForgeRock
        public var sessionId: String? { __data["sessionId"] }
        /// Response Status
        public var status: [Status?]? { __data["status"] }

        public init(
          sessionId: String? = nil,
          status: [Status?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.ChallengeUserAdaptiveResponse.typename,
            "sessionId": sessionId,
            "status": status._fieldData,
          ])
        }

        /// ChallengeUserAdaptive.Status
        ///
        /// Parent Type: `ChallengeUserAdaptivepResponseStatus`
        nonisolated public struct Status: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.ChallengeUserAdaptivepResponseStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaChallengeUserAuthAdaptiveQuery.Data.ChallengeUserAdaptive.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          public init(
            __typename: String
          ) {
            self.init(unsafelyWithData: [
              "__typename": __typename,
            ])
          }

          /// ChallengeUserAdaptive.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaChallengeUserAuthAdaptiveQuery.Data.ChallengeUserAdaptive.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaUXLResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaChallengeUserAuthAdaptiveQuery.Data.ChallengeUserAdaptive.Status.self,
              IOSChinaChallengeUserAuthAdaptiveQuery.Data.ChallengeUserAdaptive.Status.AsResponseStatus.self,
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