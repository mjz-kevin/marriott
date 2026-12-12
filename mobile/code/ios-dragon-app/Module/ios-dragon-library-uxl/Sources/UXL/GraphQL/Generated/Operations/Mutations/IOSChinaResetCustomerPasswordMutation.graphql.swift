// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaResetCustomerPasswordMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaResetCustomerPasswordMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaResetCustomerPasswordMutation($input: ResetCustomerPasswordInput!) { resetCustomerPassword(input: $input) { __typename email phone token transactionId isEmailExists isPhoneExists status { __typename ...iOSChinaUXLResponseStatusFragment } } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var input: ResetCustomerPasswordInput

    public init(input: ResetCustomerPasswordInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("resetCustomerPassword", ResetCustomerPassword?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaResetCustomerPasswordMutation.Data.self
      ] }

      /// Reset a customer's password
      public var resetCustomerPassword: ResetCustomerPassword? { __data["resetCustomerPassword"] }

      public init(
        resetCustomerPassword: ResetCustomerPassword? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Mutation.typename,
          "resetCustomerPassword": resetCustomerPassword._fieldData,
        ])
      }

      /// ResetCustomerPassword
      ///
      /// Parent Type: `ResetCustomerPasswordResponse`
      nonisolated public struct ResetCustomerPassword: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.ResetCustomerPasswordResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("email", String?.self),
          .field("phone", String?.self),
          .field("token", String?.self),
          .field("transactionId", String?.self),
          .field("isEmailExists", Bool?.self),
          .field("isPhoneExists", Bool?.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaResetCustomerPasswordMutation.Data.ResetCustomerPassword.self
        ] }

        /// Email, if used for reset
        public var email: String? { __data["email"] }
        /// Phone, if used for reset
        public var phone: String? { __data["phone"] }
        /// Reset token, if OTP used over SMS
        public var token: String? { __data["token"] }
        /// Transaction ID, if OTP used
        public var transactionId: String? { __data["transactionId"] }
        /// Indicates whether the email was exist or not
        public var isEmailExists: Bool? { __data["isEmailExists"] }
        /// Indicates whether the phone was exist or not
        public var isPhoneExists: Bool? { __data["isPhoneExists"] }
        /// Error or success status
        public var status: [Status?]? { __data["status"] }

        public init(
          email: String? = nil,
          phone: String? = nil,
          token: String? = nil,
          transactionId: String? = nil,
          isEmailExists: Bool? = nil,
          isPhoneExists: Bool? = nil,
          status: [Status?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.ResetCustomerPasswordResponse.typename,
            "email": email,
            "phone": phone,
            "token": token,
            "transactionId": transactionId,
            "isEmailExists": isEmailExists,
            "isPhoneExists": isPhoneExists,
            "status": status._fieldData,
          ])
        }

        /// ResetCustomerPassword.Status
        ///
        /// Parent Type: `ResetCustomerPasswordStatus`
        nonisolated public struct Status: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.ResetCustomerPasswordStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaResetCustomerPasswordMutation.Data.ResetCustomerPassword.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          public init(
            __typename: String
          ) {
            self.init(unsafelyWithData: [
              "__typename": __typename,
            ])
          }

          /// ResetCustomerPassword.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaResetCustomerPasswordMutation.Data.ResetCustomerPassword.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaUXLResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaResetCustomerPasswordMutation.Data.ResetCustomerPassword.Status.self,
              IOSChinaResetCustomerPasswordMutation.Data.ResetCustomerPassword.Status.AsResponseStatus.self,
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