// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaNewGiftCardsQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaNewGiftCardsQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaNewGiftCardsQuery($input: CommercePaymentGiftCardViewGiftCardsInput!) { commerce { __typename payment { __typename giftcard { __typename viewGiftCards(input: $input) @contentError(options: { overrides: [{ codesToReplace: ["fallback"], replaceWithCode: "LOY-MOB-GC-404" }] }) { __typename ... on CommercePaymentGiftCardViewGiftCardsSuccess { cards { __typename edges { __typename node { __typename cardCurrency cardCurrencyCode cardISO certificateBalance certificateExpirationDate entryGreetingMessage { __typename body } senderName serialNumber } } } } ...iOSChinaStatusFragment } } } } }"#,
        fragments: [IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var input: CommercePaymentGiftCardViewGiftCardsInput

    public init(input: CommercePaymentGiftCardViewGiftCardsInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("commerce", Commerce.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaNewGiftCardsQuery.Data.self
      ] }

      /// Commerce related queries
      public var commerce: Commerce { __data["commerce"] }

      /// Commerce
      ///
      /// Parent Type: `CommerceQuery`
      public struct Commerce: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommerceQuery }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("payment", Payment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaNewGiftCardsQuery.Data.Commerce.self
        ] }

        /// Payment method related queries
        public var payment: Payment { __data["payment"] }

        /// Commerce.Payment
        ///
        /// Parent Type: `CommercePaymentQuery`
        public struct Payment: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentQuery }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("giftcard", Giftcard.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.self
          ] }

          /// Gift card related query operations
          public var giftcard: Giftcard { __data["giftcard"] }

          /// Commerce.Payment.Giftcard
          ///
          /// Parent Type: `CommercePaymentGiftCardQuery`
          public struct Giftcard: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCardQuery }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("viewGiftCards", ViewGiftCards.self, arguments: ["input": .variable("input")]),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.self
            ] }

            /// View gift cards associated with a customer account
            public var viewGiftCards: ViewGiftCards { __data["viewGiftCards"] }

            /// Commerce.Payment.Giftcard.ViewGiftCards
            ///
            /// Parent Type: `CommercePaymentGiftCardViewGiftCardsResponse`
            public struct ViewGiftCards: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.CommercePaymentGiftCardViewGiftCardsResponse }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .inlineFragment(AsCommercePaymentGiftCardViewGiftCardsSuccess.self),
                .inlineFragment(AsResponseStatus.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards.self
              ] }

              public var asCommercePaymentGiftCardViewGiftCardsSuccess: AsCommercePaymentGiftCardViewGiftCardsSuccess? { _asInlineFragment() }
              public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

              /// Commerce.Payment.Giftcard.ViewGiftCards.AsCommercePaymentGiftCardViewGiftCardsSuccess
              ///
              /// Parent Type: `CommercePaymentGiftCardViewGiftCardsSuccess`
              public struct AsCommercePaymentGiftCardViewGiftCardsSuccess: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCardViewGiftCardsSuccess }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("cards", Cards.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards.self,
                  IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards.AsCommercePaymentGiftCardViewGiftCardsSuccess.self
                ] }

                /// List of cards associated with the account
                public var cards: Cards { __data["cards"] }

                /// Commerce.Payment.Giftcard.ViewGiftCards.AsCommercePaymentGiftCardViewGiftCardsSuccess.Cards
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
                    IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards.AsCommercePaymentGiftCardViewGiftCardsSuccess.Cards.self
                  ] }

                  /// List of edges containing gift card nodes
                  public var edges: [Edge] { __data["edges"] }

                  /// Commerce.Payment.Giftcard.ViewGiftCards.AsCommercePaymentGiftCardViewGiftCardsSuccess.Cards.Edge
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
                      IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards.AsCommercePaymentGiftCardViewGiftCardsSuccess.Cards.Edge.self
                    ] }

                    /// The gift card node
                    public var node: Node { __data["node"] }

                    /// Commerce.Payment.Giftcard.ViewGiftCards.AsCommercePaymentGiftCardViewGiftCardsSuccess.Cards.Edge.Node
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
                        .field("certificateBalance", Double?.self),
                        .field("certificateExpirationDate", LoyaltyUXLGraph.Date?.self),
                        .field("entryGreetingMessage", EntryGreetingMessage?.self),
                        .field("senderName", String?.self),
                        .field("serialNumber", String?.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards.AsCommercePaymentGiftCardViewGiftCardsSuccess.Cards.Edge.Node.self
                      ] }

                      /// Card currency
                      public var cardCurrency: String? { __data["cardCurrency"] }
                      /// Card currency code
                      public var cardCurrencyCode: String? { __data["cardCurrencyCode"] }
                      /// Card ISO
                      public var cardISO: String? { __data["cardISO"] }
                      /// Certificate balance
                      public var certificateBalance: Double? { __data["certificateBalance"] }
                      /// Certificate expiration date
                      public var certificateExpirationDate: LoyaltyUXLGraph.Date? { __data["certificateExpirationDate"] }
                      /// Entry greeting message shown with the gift card.
                      public var entryGreetingMessage: EntryGreetingMessage? { __data["entryGreetingMessage"] }
                      /// Name of the sender associated with the gift card delivery.
                      public var senderName: String? { __data["senderName"] }
                      /// Serial number
                      public var serialNumber: String? { __data["serialNumber"] }

                      /// Commerce.Payment.Giftcard.ViewGiftCards.AsCommercePaymentGiftCardViewGiftCardsSuccess.Cards.Edge.Node.EntryGreetingMessage
                      ///
                      /// Parent Type: `CommercePaymentGiftCardEntryGreetingMessage`
                      public struct EntryGreetingMessage: LoyaltyUXLGraph.SelectionSet {
                        @_spi(Unsafe) public let __data: DataDict
                        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCardEntryGreetingMessage }
                        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                          .field("__typename", String.self),
                          .field("body", String?.self),
                        ] }
                        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                          IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards.AsCommercePaymentGiftCardViewGiftCardsSuccess.Cards.Edge.Node.EntryGreetingMessage.self
                        ] }

                        /// Body of the greeting message that is shown when viewing the card.
                        public var body: String? { __data["body"] }
                      }
                    }
                  }
                }
              }

              /// Commerce.Payment.Giftcard.ViewGiftCards.AsResponseStatus
              ///
              /// Parent Type: `ResponseStatus`
              public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .fragment(IOSChinaStatusFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards.self,
                  IOSChinaNewGiftCardsQuery.Data.Commerce.Payment.Giftcard.ViewGiftCards.AsResponseStatus.self,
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