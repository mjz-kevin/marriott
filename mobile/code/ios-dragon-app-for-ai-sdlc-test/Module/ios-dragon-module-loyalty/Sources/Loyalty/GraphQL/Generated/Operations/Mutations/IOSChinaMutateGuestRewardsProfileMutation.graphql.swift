// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMutateGuestRewardsProfileMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMutateGuestRewardsProfileMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMutateGuestRewardsProfileMutation($input: UpdateLoyaltyRewardsInput!) { updateLoyaltyRewards(input: $input) { __typename revisionToken rewards { __typename currency { __typename ...iOSChinaCodeLookupFragment } partners { __typename code account description preferred } } status { __typename ...iOSChinaStatusFragment } } }"#,
        fragments: [IOSChinaCodeLookupFragment.self, IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var input: UpdateLoyaltyRewardsInput

    public init(input: UpdateLoyaltyRewardsInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("updateLoyaltyRewards", UpdateLoyaltyRewards.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMutateGuestRewardsProfileMutation.Data.self
      ] }

      /// Update loyalty rewards with input
      public var updateLoyaltyRewards: UpdateLoyaltyRewards { __data["updateLoyaltyRewards"] }

      /// UpdateLoyaltyRewards
      ///
      /// Parent Type: `UpdateLoyaltyRewardsResponse`
      public struct UpdateLoyaltyRewards: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.UpdateLoyaltyRewardsResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("revisionToken", String?.self),
          .field("rewards", Rewards?.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMutateGuestRewardsProfileMutation.Data.UpdateLoyaltyRewards.self
        ] }

        /// Token that lets to update loyalty rewards
        public var revisionToken: String? { __data["revisionToken"] }
        /// updated rewards
        public var rewards: Rewards? { __data["rewards"] }
        /// Success or error response
        public var status: [Status?]? { __data["status"] }

        /// UpdateLoyaltyRewards.Rewards
        ///
        /// Parent Type: `Rewards`
        public struct Rewards: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Rewards }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("currency", Currency?.self),
            .field("partners", [Partner?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMutateGuestRewardsProfileMutation.Data.UpdateLoyaltyRewards.Rewards.self
          ] }

          /// rewards-currency-types
          public var currency: Currency? { __data["currency"] }
          /// reward partner types eg: United Airlines Mileage Plus
          public var partners: [Partner?]? { __data["partners"] }

          /// UpdateLoyaltyRewards.Rewards.Currency
          ///
          /// Parent Type: `Lookup`
          public struct Currency: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaCodeLookupFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateGuestRewardsProfileMutation.Data.UpdateLoyaltyRewards.Rewards.Currency.self,
              IOSChinaCodeLookupFragment.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language description
            public var description: String? { __data["description"] }
            /// The enumeration code for this lookup value
            public var enumCode: String? { __data["enumCode"] }
            /// In-language  label
            public var label: String? { __data["label"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaCodeLookupFragment: IOSChinaCodeLookupFragment { _toFragment() }
            }
          }

          /// UpdateLoyaltyRewards.Rewards.Partner
          ///
          /// Parent Type: `RewardPartner`
          public struct Partner: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.RewardPartner }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("code", String?.self),
              .field("account", String?.self),
              .field("description", String?.self),
              .field("preferred", Bool?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateGuestRewardsProfileMutation.Data.UpdateLoyaltyRewards.Rewards.Partner.self
            ] }

            public var code: String? { __data["code"] }
            public var account: String? { __data["account"] }
            public var description: String? { __data["description"] }
            public var preferred: Bool? { __data["preferred"] }
          }
        }

        /// UpdateLoyaltyRewards.Status
        ///
        /// Parent Type: `UpdateLoyaltyRewardsResponseStatus`
        public struct Status: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.UpdateLoyaltyRewardsResponseStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMutateGuestRewardsProfileMutation.Data.UpdateLoyaltyRewards.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          /// UpdateLoyaltyRewards.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateGuestRewardsProfileMutation.Data.UpdateLoyaltyRewards.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateGuestRewardsProfileMutation.Data.UpdateLoyaltyRewards.Status.self,
              IOSChinaMutateGuestRewardsProfileMutation.Data.UpdateLoyaltyRewards.Status.AsResponseStatus.self,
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
        }
      }
    }
  }

}