// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaReportLostGiftCardMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaReportLostGiftCardMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaReportLostGiftCardMutation($input: CommercePaymentGiftCardReportLostCardInput!) { commerce { __typename payment { __typename giftcard { __typename reportLostCard(input: $input) @contentError(options: { overrides: [{ codesToReplace: ["fallback"], replaceWithCode: "LOY-MOB-GC-404" }] }) { __typename ... on CommercePaymentGiftCardReportLostCardResponseSuccess { cardISO serialNumber } ...iOSChinaStatusFragment } } } } }"#,
        fragments: [IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var input: CommercePaymentGiftCardReportLostCardInput

    public init(input: CommercePaymentGiftCardReportLostCardInput) {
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
        IOSChinaReportLostGiftCardMutation.Data.self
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
          IOSChinaReportLostGiftCardMutation.Data.Commerce.self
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
            IOSChinaReportLostGiftCardMutation.Data.Commerce.Payment.self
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
              .field("reportLostCard", ReportLostCard.self, arguments: ["input": .variable("input")]),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaReportLostGiftCardMutation.Data.Commerce.Payment.Giftcard.self
            ] }

            /// This service enables a merchant to report a card lost.
            /// Lost cards are placed on hold to be replaced.
            public var reportLostCard: ReportLostCard { __data["reportLostCard"] }

            /// Commerce.Payment.Giftcard.ReportLostCard
            ///
            /// Parent Type: `CommercePaymentGiftCardReportLostCardResponse`
            public struct ReportLostCard: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.CommercePaymentGiftCardReportLostCardResponse }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .inlineFragment(AsCommercePaymentGiftCardReportLostCardResponseSuccess.self),
                .inlineFragment(AsResponseStatus.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaReportLostGiftCardMutation.Data.Commerce.Payment.Giftcard.ReportLostCard.self
              ] }

              public var asCommercePaymentGiftCardReportLostCardResponseSuccess: AsCommercePaymentGiftCardReportLostCardResponseSuccess? { _asInlineFragment() }
              public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

              /// Commerce.Payment.Giftcard.ReportLostCard.AsCommercePaymentGiftCardReportLostCardResponseSuccess
              ///
              /// Parent Type: `CommercePaymentGiftCardReportLostCardResponseSuccess`
              public struct AsCommercePaymentGiftCardReportLostCardResponseSuccess: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaReportLostGiftCardMutation.Data.Commerce.Payment.Giftcard.ReportLostCard
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CommercePaymentGiftCardReportLostCardResponseSuccess }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("cardISO", String?.self),
                  .field("serialNumber", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaReportLostGiftCardMutation.Data.Commerce.Payment.Giftcard.ReportLostCard.self,
                  IOSChinaReportLostGiftCardMutation.Data.Commerce.Payment.Giftcard.ReportLostCard.AsCommercePaymentGiftCardReportLostCardResponseSuccess.self
                ] }

                /// Card ISO
                public var cardISO: String? { __data["cardISO"] }
                /// Serial number
                public var serialNumber: String? { __data["serialNumber"] }
              }

              /// Commerce.Payment.Giftcard.ReportLostCard.AsResponseStatus
              ///
              /// Parent Type: `ResponseStatus`
              public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaReportLostGiftCardMutation.Data.Commerce.Payment.Giftcard.ReportLostCard
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .fragment(IOSChinaStatusFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaReportLostGiftCardMutation.Data.Commerce.Payment.Giftcard.ReportLostCard.self,
                  IOSChinaReportLostGiftCardMutation.Data.Commerce.Payment.Giftcard.ReportLostCard.AsResponseStatus.self,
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