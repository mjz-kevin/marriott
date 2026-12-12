// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaGiftCardTransactionHistoryQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaGiftCardTransactionHistoryQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaGiftCardTransactionHistoryQuery($input: CommercePaymentGiftCardCertificateTransactionHistoryInput!) { commerce { __typename payment { __typename giftcard { __typename certificateTransactionHistory(input: $input) @contentError(options: { overrides: [{ codesToReplace: ["fallback"], replaceWithCode: "LOY-MOB-GC-404" }] }) { __typename ... on CommercePaymentGiftCardCertificateTransactionHistorySuccess { totalRows transactionHistory { __typename edges { __typename node { __typename amount storeName transactionLocalDate transactionLocalTime } } } } ...iOSChinaStatusFragment } } } } }"#,
        fragments: [IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var input: CommercePaymentGiftCardCertificateTransactionHistoryInput

    public init(input: CommercePaymentGiftCardCertificateTransactionHistoryInput) {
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
        IOSChinaGiftCardTransactionHistoryQuery.Data.self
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
          IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.self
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
            IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.self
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
              .field("certificateTransactionHistory", CertificateTransactionHistory.self, arguments: ["input": .variable("input")]),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.Giftcard.self
            ] }

            /// Get certificate transaction history for a gift card
            public var certificateTransactionHistory: CertificateTransactionHistory { __data["certificateTransactionHistory"] }

            /// Commerce.Payment.Giftcard.CertificateTransactionHistory
            ///
            /// Parent Type: `CommercePaymentGiftCardCertificateTransactionHistoryResponse`
            public struct CertificateTransactionHistory: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.CommercePaymentGiftCardCertificateTransactionHistoryResponse }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .inlineFragment(AsCommercePaymentGiftCardCertificateTransactionHistorySuccess.self),
                .inlineFragment(AsResponseStatus.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.Giftcard.CertificateTransactionHistory.self
              ] }

              public var asCommercePaymentGiftCardCertificateTransactionHistorySuccess: AsCommercePaymentGiftCardCertificateTransactionHistorySuccess? { _asInlineFragment() }
              public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

              /// Commerce.Payment.Giftcard.CertificateTransactionHistory.AsCommercePaymentGiftCardCertificateTransactionHistorySuccess
              ///
              /// Parent Type: `CommercePaymentGiftCardCertificateTransactionHistorySuccess`
              public struct AsCommercePaymentGiftCardCertificateTransactionHistorySuccess: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.Giftcard.CertificateTransactionHistory
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCardCertificateTransactionHistorySuccess }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("totalRows", Int.self),
                  .field("transactionHistory", TransactionHistory.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.Giftcard.CertificateTransactionHistory.self,
                  IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.Giftcard.CertificateTransactionHistory.AsCommercePaymentGiftCardCertificateTransactionHistorySuccess.self
                ] }

                /// Total rows
                public var totalRows: Int { __data["totalRows"] }
                /// Transaction history
                public var transactionHistory: TransactionHistory { __data["transactionHistory"] }

                /// Commerce.Payment.Giftcard.CertificateTransactionHistory.AsCommercePaymentGiftCardCertificateTransactionHistorySuccess.TransactionHistory
                ///
                /// Parent Type: `CommercePaymentGiftCardCertificateTransactionHistoryConnection`
                public struct TransactionHistory: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCardCertificateTransactionHistoryConnection }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("edges", [Edge].self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.Giftcard.CertificateTransactionHistory.AsCommercePaymentGiftCardCertificateTransactionHistorySuccess.TransactionHistory.self
                  ] }

                  /// List of edges containing certificate transaction history nodes
                  public var edges: [Edge] { __data["edges"] }

                  /// Commerce.Payment.Giftcard.CertificateTransactionHistory.AsCommercePaymentGiftCardCertificateTransactionHistorySuccess.TransactionHistory.Edge
                  ///
                  /// Parent Type: `CommercePaymentGiftCardCertificateTransactionHistoryEdge`
                  public struct Edge: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCardCertificateTransactionHistoryEdge }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("node", Node.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.Giftcard.CertificateTransactionHistory.AsCommercePaymentGiftCardCertificateTransactionHistorySuccess.TransactionHistory.Edge.self
                    ] }

                    /// The certificate transaction history node
                    public var node: Node { __data["node"] }

                    /// Commerce.Payment.Giftcard.CertificateTransactionHistory.AsCommercePaymentGiftCardCertificateTransactionHistorySuccess.TransactionHistory.Edge.Node
                    ///
                    /// Parent Type: `CommercePaymentGiftCardCertificateTransaction`
                    public struct Node: LoyaltyUXLGraph.SelectionSet {
                      @_spi(Unsafe) public let __data: DataDict
                      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCardCertificateTransaction }
                      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                        .field("__typename", String.self),
                        .field("amount", String.self),
                        .field("storeName", String?.self),
                        .field("transactionLocalDate", LoyaltyUXLGraph.Date.self),
                        .field("transactionLocalTime", LoyaltyUXLGraph.Time.self),
                      ] }
                      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                        IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.Giftcard.CertificateTransactionHistory.AsCommercePaymentGiftCardCertificateTransactionHistorySuccess.TransactionHistory.Edge.Node.self
                      ] }

                      /// Transaction amount
                      public var amount: String { __data["amount"] }
                      /// Store name
                      public var storeName: String? { __data["storeName"] }
                      /// Transaction local date
                      public var transactionLocalDate: LoyaltyUXLGraph.Date { __data["transactionLocalDate"] }
                      /// Transaction local time
                      public var transactionLocalTime: LoyaltyUXLGraph.Time { __data["transactionLocalTime"] }
                    }
                  }
                }
              }

              /// Commerce.Payment.Giftcard.CertificateTransactionHistory.AsResponseStatus
              ///
              /// Parent Type: `ResponseStatus`
              public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.Giftcard.CertificateTransactionHistory
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .fragment(IOSChinaStatusFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.Giftcard.CertificateTransactionHistory.self,
                  IOSChinaGiftCardTransactionHistoryQuery.Data.Commerce.Payment.Giftcard.CertificateTransactionHistory.AsResponseStatus.self,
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