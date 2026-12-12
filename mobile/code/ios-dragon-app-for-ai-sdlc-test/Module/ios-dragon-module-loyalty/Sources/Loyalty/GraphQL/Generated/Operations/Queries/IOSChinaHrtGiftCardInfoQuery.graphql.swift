// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaHrtGiftCardInfoQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaHrtGiftCardInfoQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaHrtGiftCardInfoQuery($input: HrtCommercePaymentGiftCardInfoInput!) { commerce { __typename payment { __typename giftcard { __typename hrtGiftCardInfo(input: $input) @contentError(options: { overrides: [{ codesToReplace: ["fallback"], replaceWithCode: "LOY-MOB-GC-404" }] }) { __typename ... on HrtCommercePaymentGiftCardInfoSuccess { cardNumber securityCode } ...iOSChinaElevatedTokenRequiredErrorFragment ...iOSChinaStatusFragment } } } } }"#,
        fragments: [IOSChinaElevatedTokenRequiredErrorFragment.self, IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var input: HrtCommercePaymentGiftCardInfoInput

    public init(input: HrtCommercePaymentGiftCardInfoInput) {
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
        IOSChinaHrtGiftCardInfoQuery.Data.self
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
          IOSChinaHrtGiftCardInfoQuery.Data.Commerce.self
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
            IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.self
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
              .field("hrtGiftCardInfo", HrtGiftCardInfo.self, arguments: ["input": .variable("input")]),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.Giftcard.self
            ] }

            /// This service enables a merchant to retrieve the full card number of a card that is registered to a CWS account by providing the ISO-serial.
            /// This is a High Risk Transaction
            public var hrtGiftCardInfo: HrtGiftCardInfo { __data["hrtGiftCardInfo"] }

            /// Commerce.Payment.Giftcard.HrtGiftCardInfo
            ///
            /// Parent Type: `HrtCommercePaymentGiftCardInfoResponse`
            public struct HrtGiftCardInfo: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.HrtCommercePaymentGiftCardInfoResponse }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .inlineFragment(AsHrtCommercePaymentGiftCardInfoSuccess.self),
                .inlineFragment(AsElevatedTokenRequiredError.self),
                .inlineFragment(AsResponseStatus.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.Giftcard.HrtGiftCardInfo.self
              ] }

              public var asHrtCommercePaymentGiftCardInfoSuccess: AsHrtCommercePaymentGiftCardInfoSuccess? { _asInlineFragment() }
              public var asElevatedTokenRequiredError: AsElevatedTokenRequiredError? { _asInlineFragment() }
              public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

              /// Commerce.Payment.Giftcard.HrtGiftCardInfo.AsHrtCommercePaymentGiftCardInfoSuccess
              ///
              /// Parent Type: `HrtCommercePaymentGiftCardInfoSuccess`
              public struct AsHrtCommercePaymentGiftCardInfoSuccess: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.Giftcard.HrtGiftCardInfo
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.HrtCommercePaymentGiftCardInfoSuccess }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("cardNumber", String?.self),
                  .field("securityCode", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.Giftcard.HrtGiftCardInfo.self,
                  IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.Giftcard.HrtGiftCardInfo.AsHrtCommercePaymentGiftCardInfoSuccess.self
                ] }

                /// Givex Number
                public var cardNumber: String? { __data["cardNumber"] }
                /// Security Code
                public var securityCode: String? { __data["securityCode"] }
              }

              /// Commerce.Payment.Giftcard.HrtGiftCardInfo.AsElevatedTokenRequiredError
              ///
              /// Parent Type: `ElevatedTokenRequiredError`
              public struct AsElevatedTokenRequiredError: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.Giftcard.HrtGiftCardInfo
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ElevatedTokenRequiredError }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .fragment(IOSChinaElevatedTokenRequiredErrorFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.Giftcard.HrtGiftCardInfo.self,
                  IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.Giftcard.HrtGiftCardInfo.AsElevatedTokenRequiredError.self,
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

              /// Commerce.Payment.Giftcard.HrtGiftCardInfo.AsResponseStatus
              ///
              /// Parent Type: `ResponseStatus`
              public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public typealias RootEntityType = IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.Giftcard.HrtGiftCardInfo
                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .fragment(IOSChinaStatusFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.Giftcard.HrtGiftCardInfo.self,
                  IOSChinaHrtGiftCardInfoQuery.Data.Commerce.Payment.Giftcard.HrtGiftCardInfo.AsResponseStatus.self,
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