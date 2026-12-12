// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaLoyaltyMutateGuestAuthPreferencesMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaLoyaltyMutateGuestAuthPreferencesMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaLoyaltyMutateGuestAuthPreferencesMutation($input: HrtUpdateCustomerAuthPreferenceInput!) { highRiskTransaction { __typename updateCustomerAuthPreference(input: $input) { __typename ... on HrtUpdateCustomerAuthPreferenceSuccessResponse { mfaOptIn } ...iOSChinaLoyaltyResponseStatusFragment ...iOSChinaElevatedTokenRequiredErrorFragment } } }"#,
        fragments: [IOSChinaElevatedTokenRequiredErrorFragment.self, IOSChinaLoyaltyResponseStatusFragment.self]
      ))

    public var input: HrtUpdateCustomerAuthPreferenceInput

    public init(input: HrtUpdateCustomerAuthPreferenceInput) {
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
        IOSChinaLoyaltyMutateGuestAuthPreferencesMutation.Data.self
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
          .field("updateCustomerAuthPreference", UpdateCustomerAuthPreference?.self, arguments: ["input": .variable("input")]),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaLoyaltyMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.self
        ] }

        /// Update Customer Auth Preference for HRT
        public var updateCustomerAuthPreference: UpdateCustomerAuthPreference? { __data["updateCustomerAuthPreference"] }

        /// HighRiskTransaction.UpdateCustomerAuthPreference
        ///
        /// Parent Type: `HrtUpdateCustomerAuthPreferenceResponse`
        public struct UpdateCustomerAuthPreference: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.HrtUpdateCustomerAuthPreferenceResponse }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsHrtUpdateCustomerAuthPreferenceSuccessResponse.self),
            .inlineFragment(AsResponseStatus.self),
            .inlineFragment(AsElevatedTokenRequiredError.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaLoyaltyMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.self
          ] }

          public var asHrtUpdateCustomerAuthPreferenceSuccessResponse: AsHrtUpdateCustomerAuthPreferenceSuccessResponse? { _asInlineFragment() }
          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }
          public var asElevatedTokenRequiredError: AsElevatedTokenRequiredError? { _asInlineFragment() }

          /// HighRiskTransaction.UpdateCustomerAuthPreference.AsHrtUpdateCustomerAuthPreferenceSuccessResponse
          ///
          /// Parent Type: `HrtUpdateCustomerAuthPreferenceSuccessResponse`
          public struct AsHrtUpdateCustomerAuthPreferenceSuccessResponse: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaLoyaltyMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.HrtUpdateCustomerAuthPreferenceSuccessResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("mfaOptIn", Bool?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaLoyaltyMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.self,
              IOSChinaLoyaltyMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.AsHrtUpdateCustomerAuthPreferenceSuccessResponse.self
            ] }

            /// mfaOptIn value
            public var mfaOptIn: Bool? { __data["mfaOptIn"] }
          }

          /// HighRiskTransaction.UpdateCustomerAuthPreference.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaLoyaltyMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaLoyaltyResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaLoyaltyMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.self,
              IOSChinaLoyaltyMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.AsResponseStatus.self,
              IOSChinaLoyaltyResponseStatusFragment.self
            ] }

            /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
            public var code: String { __data["code"] }
            /// httpStatus code like 422
            public var httpStatus: Int? { __data["httpStatus"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaLoyaltyResponseStatusFragment: IOSChinaLoyaltyResponseStatusFragment { _toFragment() }
            }
          }

          /// HighRiskTransaction.UpdateCustomerAuthPreference.AsElevatedTokenRequiredError
          ///
          /// Parent Type: `ElevatedTokenRequiredError`
          public struct AsElevatedTokenRequiredError: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaLoyaltyMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ElevatedTokenRequiredError }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaElevatedTokenRequiredErrorFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaLoyaltyMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.self,
              IOSChinaLoyaltyMutateGuestAuthPreferencesMutation.Data.HighRiskTransaction.UpdateCustomerAuthPreference.AsElevatedTokenRequiredError.self,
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