// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceCancelOrderItemConfirmationRequiredResponseFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceCancelOrderItemConfirmationRequiredResponseFragment on CommerceCancelOrderItemConfirmationRequiredResponse { __typename id item { __typename id confirmationNumber cost { __typename ...iOSChinaTripsMonetaryAmountFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceCancelOrderItemConfirmationRequiredResponse }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID.self),
      .field("item", Item?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceCancelOrderItemConfirmationRequiredResponseFragment.self
    ] }

    /// Order Id
    public var id: TripsUXLGraph.ID { __data["id"] }
    /// Cancellation fee for line item in the order
    public var item: Item? { __data["item"] }

    /// Item
    ///
    /// Parent Type: `CommerceCancelOrderItemCancelFee`
    public struct Item: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceCancelOrderItemCancelFee }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", TripsUXLGraph.ID.self),
        .field("confirmationNumber", String?.self),
        .field("cost", Cost?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceCancelOrderItemConfirmationRequiredResponseFragment.Item.self
      ] }

      /// Identifier for this order line item
      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Marriott confirmation number for room reservation
      public var confirmationNumber: String? { __data["confirmationNumber"] }
      /// Amount of fees to be charged for canceling this particular line item or confirmation number
      public var cost: Cost? { __data["cost"] }

      /// Item.Cost
      ///
      /// Parent Type: `MonetaryAmount`
      public struct Cost: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsMonetaryAmountFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceCancelOrderItemConfirmationRequiredResponseFragment.Item.Cost.self,
          IOSChinaTripsMonetaryAmountFragment.self
        ] }

        /// Big Value
        public var amount: TripsUXLGraph.BigInt? { __data["amount"] }
        /// Currency for the value
        public var currency: String { __data["currency"] }
        /// Number of decimal points to apply to the value
        public var decimalPoint: Int? { __data["decimalPoint"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsMonetaryAmountFragment: IOSChinaTripsMonetaryAmountFragment { _toFragment() }
        }
      }
    }
  }

}