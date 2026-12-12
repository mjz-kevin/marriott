// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMarkGiftCardsAsSeenMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMarkGiftCardsAsSeenMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMarkGiftCardsAsSeenMutation($input: CommercePaymentGiftCardMarkCardsAsSeenInput!) { commerce { __typename payment { __typename giftcard { __typename markCardsAsSeen(input: $input) { __typename ... on CommercePaymentGiftCardMarkCardsAsSeenSuccess { success } ...iOSChinaStatusFragment } } } } }"#,
        fragments: [IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var input: CommercePaymentGiftCardMarkCardsAsSeenInput

    public init(input: CommercePaymentGiftCardMarkCardsAsSeenInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("commerce", Commerce.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMarkGiftCardsAsSeenMutation.Data.self
      ] }

      /// Commerce related mutations
      public var commerce: Commerce { __data["commerce"] }

      /// Commerce
      ///
      /// Parent Type: `CommerceMutation`
      public struct Commerce: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommerceMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("payment", Payment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMarkGiftCardsAsSeenMutation.Data.Commerce.self
        ] }

        /// Mutations related to payment methods
        public var payment: Payment { __data["payment"] }

        /// Commerce.Payment
        ///
        /// Parent Type: `CommercePaymentMutation`
        public struct Payment: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentMutation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("giftcard", Giftcard.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMarkGiftCardsAsSeenMutation.Data.Commerce.Payment.self
          ] }

          /// Mutations related to payment methods
          public var giftcard: Giftcard { __data["giftcard"] }

          /// Commerce.Payment.Giftcard
          ///
          /// Parent Type: `CommercePaymentGiftCardMutation`
          public struct Giftcard: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCardMutation }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("markCardsAsSeen", MarkCardsAsSeen.self, arguments: ["input": .variable("input")]),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMarkGiftCardsAsSeenMutation.Data.Commerce.Payment.Giftcard.self
            ] }

            /// Mark cards as seen by clearing the new card indicator for the specified customer cards.
            public var markCardsAsSeen: MarkCardsAsSeen { __data["markCardsAsSeen"] }

            /// Commerce.Payment.Giftcard.MarkCardsAsSeen
            ///
            /// Parent Type: `CommercePaymentGiftCardMarkCardsAsSeenResponse`
            public struct MarkCardsAsSeen: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.CommercePaymentGiftCardMarkCardsAsSeenResponse }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .inlineFragment(AsCommercePaymentGiftCardMarkCardsAsSeenSuccess.self),
                .inlineFragment(AsResponseStatus.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaMarkGiftCardsAsSeenMutation.Data.Commerce.Payment.Giftcard.MarkCardsAsSeen.self
              ] }

              public var asCommercePaymentGiftCardMarkCardsAsSeenSuccess: AsCommercePaymentGiftCardMarkCardsAsSeenSuccess? { _asInlineFragment() }
              public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

              /// Commerce.Payment.Giftcard.MarkCardsAsSeen.AsCommercePaymentGiftCardMarkCardsAsSeenSuccess
              ///
              /// Parent Type: `CommercePaymentGiftCardMarkCardsAsSeenSuccess`
              public struct AsCommercePaymentGiftCardMarkCardsAsSeenSuccess: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaMarkGiftCardsAsSeenMutation.Data.Commerce.Payment.Giftcard.MarkCardsAsSeen
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCardMarkCardsAsSeenSuccess }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("success", Bool.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaMarkGiftCardsAsSeenMutation.Data.Commerce.Payment.Giftcard.MarkCardsAsSeen.self,
                  IOSChinaMarkGiftCardsAsSeenMutation.Data.Commerce.Payment.Giftcard.MarkCardsAsSeen.AsCommercePaymentGiftCardMarkCardsAsSeenSuccess.self
                ] }

                /// Indicates the operation was successful. This field always returns true for successful operations.
                public var success: Bool { __data["success"] }
              }

              /// Commerce.Payment.Giftcard.MarkCardsAsSeen.AsResponseStatus
              ///
              /// Parent Type: `ResponseStatus`
              public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaMarkGiftCardsAsSeenMutation.Data.Commerce.Payment.Giftcard.MarkCardsAsSeen
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .fragment(IOSChinaStatusFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaMarkGiftCardsAsSeenMutation.Data.Commerce.Payment.Giftcard.MarkCardsAsSeen.self,
                  IOSChinaMarkGiftCardsAsSeenMutation.Data.Commerce.Payment.Giftcard.MarkCardsAsSeen.AsResponseStatus.self,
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
  }

}