// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaSignInAdaptiveQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaSignInAdaptiveQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaSignInAdaptiveQuery($input: SignInUserAdaptiveInput!) { signInUserAdaptive(input: $input) { __typename customerId alternateCustomerId accessToken idToken refreshToken tokenType scope expiresIn status { __typename ...iOSChinaUXLResponseStatusFragment } } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var input: SignInUserAdaptiveInput

    public init(input: SignInUserAdaptiveInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("signInUserAdaptive", SignInUserAdaptive.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSignInAdaptiveQuery.Data.self
      ] }

      /// Validate OTP, Authorize and Sign In User
      public var signInUserAdaptive: SignInUserAdaptive { __data["signInUserAdaptive"] }

      public init(
        signInUserAdaptive: SignInUserAdaptive
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Query.typename,
          "signInUserAdaptive": signInUserAdaptive._fieldData,
        ])
      }

      /// SignInUserAdaptive
      ///
      /// Parent Type: `AuthenticatedUser`
      nonisolated public struct SignInUserAdaptive: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.AuthenticatedUser }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("customerId", String?.self),
          .field("alternateCustomerId", String?.self),
          .field("accessToken", String?.self),
          .field("idToken", String?.self),
          .field("refreshToken", String?.self),
          .field("tokenType", String?.self),
          .field("scope", String?.self),
          .field("expiresIn", Int?.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaSignInAdaptiveQuery.Data.SignInUserAdaptive.self
        ] }

        /// Customer id
        public var customerId: String? { __data["customerId"] }
        /// User identifiers using alternate customer id
        public var alternateCustomerId: String? { __data["alternateCustomerId"] }
        /// Access Token - provided to the server with each request to show that this user is logged in. It typically has a short lifetime, such as 30 minutes, and refreshed using a refresh token.
        public var accessToken: String? { __data["accessToken"] }
        /// Id Token
        public var idToken: String? { __data["idToken"] }
        /// Refresh Token - it is provided to the server for the sole purpose of getting a fresh access token for the same session.A refresh token typically has a lifetime of 45 days.
        public var refreshToken: String? { __data["refreshToken"] }
        /// Token Type
        public var tokenType: String? { __data["tokenType"] }
        /// Scope
        public var scope: String? { __data["scope"] }
        /// Expiration Duration
        public var expiresIn: Int? { __data["expiresIn"] }
        /// Response Status
        public var status: [Status?]? { __data["status"] }

        public init(
          customerId: String? = nil,
          alternateCustomerId: String? = nil,
          accessToken: String? = nil,
          idToken: String? = nil,
          refreshToken: String? = nil,
          tokenType: String? = nil,
          scope: String? = nil,
          expiresIn: Int? = nil,
          status: [Status?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.AuthenticatedUser.typename,
            "customerId": customerId,
            "alternateCustomerId": alternateCustomerId,
            "accessToken": accessToken,
            "idToken": idToken,
            "refreshToken": refreshToken,
            "tokenType": tokenType,
            "scope": scope,
            "expiresIn": expiresIn,
            "status": status._fieldData,
          ])
        }

        /// SignInUserAdaptive.Status
        ///
        /// Parent Type: `SignInUserStatus`
        nonisolated public struct Status: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.SignInUserStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaSignInAdaptiveQuery.Data.SignInUserAdaptive.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          public init(
            __typename: String
          ) {
            self.init(unsafelyWithData: [
              "__typename": __typename,
            ])
          }

          /// SignInUserAdaptive.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaSignInAdaptiveQuery.Data.SignInUserAdaptive.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaUXLResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaSignInAdaptiveQuery.Data.SignInUserAdaptive.Status.self,
              IOSChinaSignInAdaptiveQuery.Data.SignInUserAdaptive.Status.AsResponseStatus.self,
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