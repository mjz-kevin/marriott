// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaRemoveGiftCardMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaRemoveGiftCardMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaRemoveGiftCardMutation($input: CommercePaymentGiftCardRemoveCardInput!) { commerce { __typename payment { __typename giftcard { __typename removeCard(input: $input) @contentError(options: { overrides: [{ codesToReplace: ["fallback"], replaceWithCode: "LOY-MOB-GC-404" }] }) { __typename ... on CommercePaymentGiftCardRemoveCardSuccess { cards { __typename edges { __typename node { __typename cardCurrency cardCurrencyCode cardISO cardStatus certificateBalance certificateExpirationDate hasHoldNotLost isStoredValue serialNumber } } } } ...iOSChinaStatusFragment } } } } }"#,
        fragments: [IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var input: CommercePaymentGiftCardRemoveCardInput

    public init(input: CommercePaymentGiftCardRemoveCardInput) {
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
        IOSChinaRemoveGiftCardMutation.Data.self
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
          IOSChinaRemoveGiftCardMutation.Data.Commerce.self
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
            IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.self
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
              .field("removeCard", RemoveCard.self, arguments: ["input": .variable("input")]),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.Giftcard.self
            ] }

            /// This service enables a merchant to remove a Gift Card to Givex.
            public var removeCard: RemoveCard { __data["removeCard"] }

            /// Commerce.Payment.Giftcard.RemoveCard
            ///
            /// Parent Type: `CommercePaymentGiftCardRemoveCardResponse`
            public struct RemoveCard: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.CommercePaymentGiftCardRemoveCardResponse }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .inlineFragment(AsCommercePaymentGiftCardRemoveCardSuccess.self),
                .inlineFragment(AsResponseStatus.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.Giftcard.RemoveCard.self
              ] }

              public var asCommercePaymentGiftCardRemoveCardSuccess: AsCommercePaymentGiftCardRemoveCardSuccess? { _asInlineFragment() }
              public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

              /// Commerce.Payment.Giftcard.RemoveCard.AsCommercePaymentGiftCardRemoveCardSuccess
              ///
              /// Parent Type: `CommercePaymentGiftCardRemoveCardSuccess`
              public struct AsCommercePaymentGiftCardRemoveCardSuccess: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.Giftcard.RemoveCard
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCardRemoveCardSuccess }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("cards", Cards.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.Giftcard.RemoveCard.self,
                  IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.Giftcard.RemoveCard.AsCommercePaymentGiftCardRemoveCardSuccess.self
                ] }

                /// List of cards associated with the account
                public var cards: Cards { __data["cards"] }

                /// Commerce.Payment.Giftcard.RemoveCard.AsCommercePaymentGiftCardRemoveCardSuccess.Cards
                ///
                /// Parent Type: `CommercePaymentGiftCardConnection`
                public struct Cards: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCardConnection }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("edges", [Edge].self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.Giftcard.RemoveCard.AsCommercePaymentGiftCardRemoveCardSuccess.Cards.self
                  ] }

                  /// List of edges containing gift card nodes
                  public var edges: [Edge] { __data["edges"] }

                  /// Commerce.Payment.Giftcard.RemoveCard.AsCommercePaymentGiftCardRemoveCardSuccess.Cards.Edge
                  ///
                  /// Parent Type: `CommercePaymentGiftCardEdge`
                  public struct Edge: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCardEdge }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("node", Node.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.Giftcard.RemoveCard.AsCommercePaymentGiftCardRemoveCardSuccess.Cards.Edge.self
                    ] }

                    /// The gift card node
                    public var node: Node { __data["node"] }

                    /// Commerce.Payment.Giftcard.RemoveCard.AsCommercePaymentGiftCardRemoveCardSuccess.Cards.Edge.Node
                    ///
                    /// Parent Type: `CommercePaymentGiftCard`
                    public struct Node: LoyaltyUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCard }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("cardCurrency", String?.self),
                        .field("cardCurrencyCode", String?.self),
                        .field("cardISO", String?.self),
                        .field("cardStatus", GraphQLEnum<LoyaltyUXLGraph.CommercePaymentGiftCardStatus>?.self),
                        .field("certificateBalance", Double?.self),
                        .field("certificateExpirationDate", LoyaltyUXLGraph.Date?.self),
                        .field("hasHoldNotLost", Bool?.self),
                        .field("isStoredValue", Bool.self),
                        .field("serialNumber", String?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.Giftcard.RemoveCard.AsCommercePaymentGiftCardRemoveCardSuccess.Cards.Edge.Node.self
                      ] }

                      /// Card currency
                      public var cardCurrency: String? { __data["cardCurrency"] }
                      /// Card currency code
                      public var cardCurrencyCode: String? { __data["cardCurrencyCode"] }
                      /// Card ISO
                      public var cardISO: String? { __data["cardISO"] }
                      /// Card status
                      public var cardStatus: GraphQLEnum<LoyaltyUXLGraph.CommercePaymentGiftCardStatus>? { __data["cardStatus"] }
                      /// Certificate balance
                      public var certificateBalance: Double? { __data["certificateBalance"] }
                      /// Certificate expiration date
                      public var certificateExpirationDate: LoyaltyUXLGraph.Date? { __data["certificateExpirationDate"] }
                      /// Hold not lost status
                      public var hasHoldNotLost: Bool? { __data["hasHoldNotLost"] }
                      /// Is stored value
                      public var isStoredValue: Bool { __data["isStoredValue"] }
                      /// Serial number
                      public var serialNumber: String? { __data["serialNumber"] }
                    }
                  }
                }
              }

              /// Commerce.Payment.Giftcard.RemoveCard.AsResponseStatus
              ///
              /// Parent Type: `ResponseStatus`
              public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.Giftcard.RemoveCard
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .fragment(IOSChinaStatusFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.Giftcard.RemoveCard.self,
                  IOSChinaRemoveGiftCardMutation.Data.Commerce.Payment.Giftcard.RemoveCard.AsResponseStatus.self,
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