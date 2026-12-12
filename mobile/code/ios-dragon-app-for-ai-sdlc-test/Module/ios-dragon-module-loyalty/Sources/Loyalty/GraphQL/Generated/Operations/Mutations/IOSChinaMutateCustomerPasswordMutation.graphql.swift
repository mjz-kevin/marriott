// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMutateCustomerPasswordMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMutateCustomerPasswordMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMutateCustomerPasswordMutation($input: HrtUpdateCustomerPasswordInput!) { highRiskTransaction { __typename updateCustomerPassword(input: $input) { __typename ... on HrtUpdateCustomerPasswordSuccessResponse { email } ...iOSChinaStatusFragment ...iOSChinaElevatedTokenRequiredErrorFragment } } }"#,
        fragments: [IOSChinaElevatedTokenRequiredErrorFragment.self, IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var input: HrtUpdateCustomerPasswordInput

    public init(input: HrtUpdateCustomerPasswordInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("highRiskTransaction", HighRiskTransaction?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMutateCustomerPasswordMutation.Data.self
      ] }

      /// High Risk Transaction
      public var highRiskTransaction: HighRiskTransaction? { __data["highRiskTransaction"] }

      /// HighRiskTransaction
      ///
      /// Parent Type: `HighRiskTransactionMutation`
      public struct HighRiskTransaction: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.HighRiskTransactionMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("updateCustomerPassword", UpdateCustomerPassword?.self, arguments: ["input": .variable("input")]),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMutateCustomerPasswordMutation.Data.HighRiskTransaction.self
        ] }

        /// Update customer password. These are new HRT endpoint
        public var updateCustomerPassword: UpdateCustomerPassword? { __data["updateCustomerPassword"] }

        /// HighRiskTransaction.UpdateCustomerPassword
        ///
        /// Parent Type: `HrtUpdateCustomerPasswordResponse`
        public struct UpdateCustomerPassword: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.HrtUpdateCustomerPasswordResponse }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsHrtUpdateCustomerPasswordSuccessResponse.self),
            .inlineFragment(AsResponseStatus.self),
            .inlineFragment(AsElevatedTokenRequiredError.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMutateCustomerPasswordMutation.Data.HighRiskTransaction.UpdateCustomerPassword.self
          ] }

          public var asHrtUpdateCustomerPasswordSuccessResponse: AsHrtUpdateCustomerPasswordSuccessResponse? { _asInlineFragment() }
          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }
          public var asElevatedTokenRequiredError: AsElevatedTokenRequiredError? { _asInlineFragment() }

          /// HighRiskTransaction.UpdateCustomerPassword.AsHrtUpdateCustomerPasswordSuccessResponse
          ///
          /// Parent Type: `HrtUpdateCustomerPasswordSuccessResponse`
          public struct AsHrtUpdateCustomerPasswordSuccessResponse: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateCustomerPasswordMutation.Data.HighRiskTransaction.UpdateCustomerPassword
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.HrtUpdateCustomerPasswordSuccessResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("email", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateCustomerPasswordMutation.Data.HighRiskTransaction.UpdateCustomerPassword.self,
              IOSChinaMutateCustomerPasswordMutation.Data.HighRiskTransaction.UpdateCustomerPassword.AsHrtUpdateCustomerPasswordSuccessResponse.self
            ] }

            /// Email address used for reset
            public var email: String? { __data["email"] }
          }

          /// HighRiskTransaction.UpdateCustomerPassword.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateCustomerPasswordMutation.Data.HighRiskTransaction.UpdateCustomerPassword
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateCustomerPasswordMutation.Data.HighRiskTransaction.UpdateCustomerPassword.self,
              IOSChinaMutateCustomerPasswordMutation.Data.HighRiskTransaction.UpdateCustomerPassword.AsResponseStatus.self,
              IOSChinaStatusFragment.self
            ] }

            /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
            public var code: String { __data["code"] }
            /// httpStatus code like 422
            public var httpStatus: Int? { __data["httpStatus"] }
            /// Response message from API response
            public var messages: [Message] { __data["messages"] }
            /// Errors from MGP domain services
            public var errors: [Error_SelectionSet]? { __data["errors"] }
            /// DTT warnings
            public var warnings: [Warning]? { __data["warnings"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaStatusFragment: IOSChinaStatusFragment { _toFragment() }
            }

            public typealias Message = IOSChinaStatusFragment.Message

            public typealias Error_SelectionSet = IOSChinaStatusFragment.Error_SelectionSet

            public typealias Warning = IOSChinaStatusFragment.Warning
          }

          /// HighRiskTransaction.UpdateCustomerPassword.AsElevatedTokenRequiredError
          ///
          /// Parent Type: `ElevatedTokenRequiredError`
          public struct AsElevatedTokenRequiredError: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateCustomerPasswordMutation.Data.HighRiskTransaction.UpdateCustomerPassword
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ElevatedTokenRequiredError }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaElevatedTokenRequiredErrorFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateCustomerPasswordMutation.Data.HighRiskTransaction.UpdateCustomerPassword.self,
              IOSChinaMutateCustomerPasswordMutation.Data.HighRiskTransaction.UpdateCustomerPassword.AsElevatedTokenRequiredError.self,
              IOSChinaElevatedTokenRequiredErrorFragment.self
            ] }

            /// Customer mailAddress
            public var emailAddress: String? { __data["emailAddress"] }
            /// Type of credentials for authentication
            public var mfaOptions: [String?]? { __data["mfaOptions"] }
            /// Customer Phone Numbers
            public var phones: [Phone?]? { __data["phones"] }
            /// Session id
            public var sessionId: String? { __data["sessionId"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaElevatedTokenRequiredErrorFragment: IOSChinaElevatedTokenRequiredErrorFragment { _toFragment() }
            }

            public typealias Phone = IOSChinaElevatedTokenRequiredErrorFragment.Phone
          }
        }
      }
    }
  }

}