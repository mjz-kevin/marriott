// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment on CommerceCancelOrderItemSuccessResponse { __typename id item { __typename id cancellationNumber confirmationNumber } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceCancelOrderItemSuccessResponse }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID.self),
      .field("item", Item?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment.self
    ] }

    /// Order ID
    public var id: TripsUXLGraph.ID { __data["id"] }
    /// Line item being canceled
    public var item: Item? { __data["item"] }

    /// Item
    ///
    /// Parent Type: `CommerceCancelOrderItem`
    public struct Item: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceCancelOrderItem }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", TripsUXLGraph.ID.self),
        .field("cancellationNumber", String?.self),
        .field("confirmationNumber", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceCancelOrderItemSuccessResponseFragment.Item.self
      ] }

      /// Identifier for this order line item
      public var id: TripsUXLGraph.ID { __data["id"] }
      /// Cancellation number for canceled items
      public var cancellationNumber: String? { __data["cancellationNumber"] }
      /// Marriott confirmation number for room reservation
      public var confirmationNumber: String? { __data["confirmationNumber"] }
    }
  }

}