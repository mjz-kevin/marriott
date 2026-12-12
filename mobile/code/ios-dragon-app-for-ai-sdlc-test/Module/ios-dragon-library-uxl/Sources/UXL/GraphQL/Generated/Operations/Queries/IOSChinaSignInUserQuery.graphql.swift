// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaSignInUserQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaSignInUserQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaSignInUserQuery($input: SignInUserInput!) { signInUser(input: $input) { __typename ... on ForcePasswordChangeResponse { alternateCustomerId forcePasswordChange otpRequired sessionId } ... on AuthenticatedUser { customerId alternateCustomerId idToken accessToken refreshToken scope tokenType expiresIn status { __typename ...iOSChinaUXLResponseStatusFragment } } ... on OneTimePasswordRequiredResponse { alternateCustomerId emailAddress mfaOptions phones { __typename number { __typename areaCityCode countryCode number original } } sessionId } } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var input: SignInUserInput

    public init(input: SignInUserInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("signInUser", SignInUser?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaSignInUserQuery.Data.self
      ] }

      /// Sign in user
      public var signInUser: SignInUser? { __data["signInUser"] }

      public init(
        signInUser: SignInUser? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Query.typename,
          "signInUser": signInUser._fieldData,
        ])
      }

      /// SignInUser
      ///
      /// Parent Type: `SignInUserResponse`
      nonisolated public struct SignInUser: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.SignInUserResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsForcePasswordChangeResponse.self),
          .inlineFragment(AsAuthenticatedUser.self),
          .inlineFragment(AsOneTimePasswordRequiredResponse.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaSignInUserQuery.Data.SignInUser.self
        ] }

        public var asForcePasswordChangeResponse: AsForcePasswordChangeResponse? { _asInlineFragment() }
        public var asAuthenticatedUser: AsAuthenticatedUser? { _asInlineFragment() }
        public var asOneTimePasswordRequiredResponse: AsOneTimePasswordRequiredResponse? { _asInlineFragment() }

        public init(
          __typename: String
        ) {
          self.init(unsafelyWithData: [
            "__typename": __typename,
          ])
        }

        /// SignInUser.AsForcePasswordChangeResponse
        ///
        /// Parent Type: `ForcePasswordChangeResponse`
        nonisolated public struct AsForcePasswordChangeResponse: UXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaSignInUserQuery.Data.SignInUser
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.ForcePasswordChangeResponse }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("alternateCustomerId", String?.self),
            .field("forcePasswordChange", Bool?.self),
            .field("otpRequired", Bool.self),
            .field("sessionId", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaSignInUserQuery.Data.SignInUser.self,
            IOSChinaSignInUserQuery.Data.SignInUser.AsForcePasswordChangeResponse.self
          ] }

          /// User identifiers using alternate customer id
          public var alternateCustomerId: String? { __data["alternateCustomerId"] }
          public var forcePasswordChange: Bool? { __data["forcePasswordChange"] }
          public var otpRequired: Bool { __data["otpRequired"] }
          /// Session id Identifier from ForgeRock. This is provided by the EAA server and is used during the sign-in process to get to the step where the access and refresh tokens are obtained
          public var sessionId: String? { __data["sessionId"] }

          public init(
            alternateCustomerId: String? = nil,
            forcePasswordChange: Bool? = nil,
            otpRequired: Bool,
            sessionId: String? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": UXLGraph.Objects.ForcePasswordChangeResponse.typename,
              "alternateCustomerId": alternateCustomerId,
              "forcePasswordChange": forcePasswordChange,
              "otpRequired": otpRequired,
              "sessionId": sessionId,
            ])
          }
        }

        /// SignInUser.AsAuthenticatedUser
        ///
        /// Parent Type: `AuthenticatedUser`
        nonisolated public struct AsAuthenticatedUser: UXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaSignInUserQuery.Data.SignInUser
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.AuthenticatedUser }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("customerId", String?.self),
            .field("alternateCustomerId", String?.self),
            .field("idToken", String?.self),
            .field("accessToken", String?.self),
            .field("refreshToken", String?.self),
            .field("scope", String?.self),
            .field("tokenType", String?.self),
            .field("expiresIn", Int?.self),
            .field("status", [Status?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaSignInUserQuery.Data.SignInUser.self,
            IOSChinaSignInUserQuery.Data.SignInUser.AsAuthenticatedUser.self
          ] }

          /// Customer id
          public var customerId: String? { __data["customerId"] }
          /// User identifiers using alternate customer id
          public var alternateCustomerId: String? { __data["alternateCustomerId"] }
          /// Id Token
          public var idToken: String? { __data["idToken"] }
          /// Access Token - provided to the server with each request to show that this user is logged in. It typically has a short lifetime, such as 30 minutes, and refreshed using a refresh token.
          public var accessToken: String? { __data["accessToken"] }
          /// Refresh Token - it is provided to the server for the sole purpose of getting a fresh access token for the same session.A refresh token typically has a lifetime of 45 days.
          public var refreshToken: String? { __data["refreshToken"] }
          /// Scope
          public var scope: String? { __data["scope"] }
          /// Token Type
          public var tokenType: String? { __data["tokenType"] }
          /// Expiration Duration
          public var expiresIn: Int? { __data["expiresIn"] }
          /// Response Status
          public var status: [Status?]? { __data["status"] }

          public init(
            customerId: String? = nil,
            alternateCustomerId: String? = nil,
            idToken: String? = nil,
            accessToken: String? = nil,
            refreshToken: String? = nil,
            scope: String? = nil,
            tokenType: String? = nil,
            expiresIn: Int? = nil,
            status: [Status?]? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": UXLGraph.Objects.AuthenticatedUser.typename,
              "customerId": customerId,
              "alternateCustomerId": alternateCustomerId,
              "idToken": idToken,
              "accessToken": accessToken,
              "refreshToken": refreshToken,
              "scope": scope,
              "tokenType": tokenType,
              "expiresIn": expiresIn,
              "status": status._fieldData,
            ])
          }

          /// SignInUser.AsAuthenticatedUser.Status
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
              IOSChinaSignInUserQuery.Data.SignInUser.AsAuthenticatedUser.Status.self
            ] }

            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// SignInUser.AsAuthenticatedUser.Status.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaSignInUserQuery.Data.SignInUser.AsAuthenticatedUser.Status
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaUXLResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaSignInUserQuery.Data.SignInUser.AsAuthenticatedUser.Status.self,
                IOSChinaSignInUserQuery.Data.SignInUser.AsAuthenticatedUser.Status.AsResponseStatus.self,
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

        /// SignInUser.AsOneTimePasswordRequiredResponse
        ///
        /// Parent Type: `OneTimePasswordRequiredResponse`
        nonisolated public struct AsOneTimePasswordRequiredResponse: UXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaSignInUserQuery.Data.SignInUser
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.OneTimePasswordRequiredResponse }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("alternateCustomerId", String?.self),
            .field("emailAddress", String?.self),
            .field("mfaOptions", [String?]?.self),
            .field("phones", [Phone?]?.self),
            .field("sessionId", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaSignInUserQuery.Data.SignInUser.self,
            IOSChinaSignInUserQuery.Data.SignInUser.AsOneTimePasswordRequiredResponse.self
          ] }

          /// User identifiers using alternate customer id
          public var alternateCustomerId: String? { __data["alternateCustomerId"] }
          /// Customer mailAddress
          public var emailAddress: String? { __data["emailAddress"] }
          /// Type of credentials for authentication
          public var mfaOptions: [String?]? { __data["mfaOptions"] }
          /// Customer Phone Numbers
          public var phones: [Phone?]? { __data["phones"] }
          /// Session id Identifier from ForgeRock. This is provided by the EAA server and is used during the sign-in process to get to the step where the access and refresh tokens are obtained
          public var sessionId: String? { __data["sessionId"] }

          public init(
            alternateCustomerId: String? = nil,
            emailAddress: String? = nil,
            mfaOptions: [String?]? = nil,
            phones: [Phone?]? = nil,
            sessionId: String? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": UXLGraph.Objects.OneTimePasswordRequiredResponse.typename,
              "alternateCustomerId": alternateCustomerId,
              "emailAddress": emailAddress,
              "mfaOptions": mfaOptions,
              "phones": phones._fieldData,
              "sessionId": sessionId,
            ])
          }

          /// SignInUser.AsOneTimePasswordRequiredResponse.Phone
          ///
          /// Parent Type: `Phone`
          nonisolated public struct Phone: UXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Phone }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("number", Number?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaSignInUserQuery.Data.SignInUser.AsOneTimePasswordRequiredResponse.Phone.self
            ] }

            /// Phone number
            public var number: Number? { __data["number"] }

            public init(
              number: Number? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.Phone.typename,
                "number": number._fieldData,
              ])
            }

            /// SignInUser.AsOneTimePasswordRequiredResponse.Phone.Number
            ///
            /// Parent Type: `PhoneNumber`
            nonisolated public struct Number: UXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.PhoneNumber }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("areaCityCode", String?.self),
                .field("countryCode", String?.self),
                .field("number", String?.self),
                .field("original", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaSignInUserQuery.Data.SignInUser.AsOneTimePasswordRequiredResponse.Phone.Number.self
              ] }

              /// area city code for the number
              public var areaCityCode: String? { __data["areaCityCode"] }
              /// Country calling code, like +1 for US, +91 for IN
              public var countryCode: String? { __data["countryCode"] }
              /// number without countrycode, area city code and extention
              public var number: String? { __data["number"] }
              /// Original Phone number
              public var original: String? { __data["original"] }

              public init(
                areaCityCode: String? = nil,
                countryCode: String? = nil,
                number: String? = nil,
                original: String? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": UXLGraph.Objects.PhoneNumber.typename,
                  "areaCityCode": areaCityCode,
                  "countryCode": countryCode,
                  "number": number,
                  "original": original,
                ])
              }
            }
          }
        }
      }
    }
  }

}