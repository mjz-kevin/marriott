// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaRefreshAccessTokenQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaRefreshAccessTokenQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaRefreshAccessTokenQuery($input: RefreshAccessTokenInput!) { refreshAccessToken(input: $input) { __typename accessToken scope idToken tokenType expiresIn status { __typename ...iOSChinaUXLResponseStatusFragment } } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var input: RefreshAccessTokenInput

    public init(input: RefreshAccessTokenInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("refreshAccessToken", RefreshAccessToken?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaRefreshAccessTokenQuery.Data.self
      ] }

      /// To refresh the Access tokens based on refresh token
      public var refreshAccessToken: RefreshAccessToken? { __data["refreshAccessToken"] }

      public init(
        refreshAccessToken: RefreshAccessToken? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Query.typename,
          "refreshAccessToken": refreshAccessToken._fieldData,
        ])
      }

      /// RefreshAccessToken
      ///
      /// Parent Type: `RefreshAccessTokenResponse`
      nonisolated public struct RefreshAccessToken: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.RefreshAccessTokenResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("accessToken", String?.self),
          .field("scope", String?.self),
          .field("idToken", String?.self),
          .field("tokenType", String?.self),
          .field("expiresIn", Int?.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaRefreshAccessTokenQuery.Data.RefreshAccessToken.self
        ] }

        /// Access Token - provided to the server with each request to show that this user is logged in. It typically has a short lifetime, such as 30 minutes, and refreshed using a refresh token.
        public var accessToken: String? { __data["accessToken"] }
        /// Scope
        public var scope: String? { __data["scope"] }
        /// Id Token
        public var idToken: String? { __data["idToken"] }
        /// Token Type
        public var tokenType: String? { __data["tokenType"] }
        /// Expiration Duration
        public var expiresIn: Int? { __data["expiresIn"] }
        /// Response Status
        public var status: [Status?]? { __data["status"] }

        public init(
          accessToken: String? = nil,
          scope: String? = nil,
          idToken: String? = nil,
          tokenType: String? = nil,
          expiresIn: Int? = nil,
          status: [Status?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.RefreshAccessTokenResponse.typename,
            "accessToken": accessToken,
            "scope": scope,
            "idToken": idToken,
            "tokenType": tokenType,
            "expiresIn": expiresIn,
            "status": status._fieldData,
          ])
        }

        /// RefreshAccessToken.Status
        ///
        /// Parent Type: `RefreshAccessTokenStatus`
        nonisolated public struct Status: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.RefreshAccessTokenStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaRefreshAccessTokenQuery.Data.RefreshAccessToken.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          public init(
            __typename: String
          ) {
            self.init(unsafelyWithData: [
              "__typename": __typename,
            ])
          }

          /// RefreshAccessToken.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaRefreshAccessTokenQuery.Data.RefreshAccessToken.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaUXLResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaRefreshAccessTokenQuery.Data.RefreshAccessToken.Status.self,
              IOSChinaRefreshAccessTokenQuery.Data.RefreshAccessToken.Status.AsResponseStatus.self,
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