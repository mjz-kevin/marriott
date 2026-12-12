// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaCreateCommerceOrderFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCreateCommerceOrderFragment on CommerceCreateOrderResponse { __typename ...iOSChinaCommerceOrderFragment ...iOSChinaDttResponseStatusFragment }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Unions.CommerceCreateOrderResponse }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .inlineFragment(AsCommerceOrder.self),
      .inlineFragment(AsResponseStatus.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCreateCommerceOrderFragment.self
    ] }

    public var asCommerceOrder: AsCommerceOrder? { _asInlineFragment() }
    public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

    public init(
      __typename: String
    ) {
      self.init(unsafelyWithData: [
        "__typename": __typename,
      ])
    }

    /// AsCommerceOrder
    ///
    /// Parent Type: `CommerceOrder`
    public struct AsCommerceOrder: BookingUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaCreateCommerceOrderFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.CommerceOrder }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaCommerceOrderFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCreateCommerceOrderFragment.self,
        IOSChinaCreateCommerceOrderFragment.AsCommerceOrder.self,
        IOSChinaCommerceOrderFragment.self
      ] }

      /// Order ID
      public var id: BookingUXLGraph.ID { __data["id"] }
      /// This field shows how many times the order has been updated, starts with 1, this has to be provided in update order request, so that order can validate if modification is being done on latest data
      public var orderRevisionNumber: Int? { __data["orderRevisionNumber"] }
      /// Total pricing of order
      public var totalPricing: TotalPricing? { __data["totalPricing"] }
      /// Redemption information for a points transaction
      public var redemptionDetail: RedemptionDetail? { __data["redemptionDetail"] }
      /// Line items in the order
      public var items: [Item?]? { __data["items"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaCommerceOrderFragment: IOSChinaCommerceOrderFragment { _toFragment() }
      }

      public init(
        id: BookingUXLGraph.ID,
        orderRevisionNumber: Int? = nil,
        totalPricing: TotalPricing? = nil,
        redemptionDetail: RedemptionDetail? = nil,
        items: [Item?]? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.CommerceOrder.typename,
          "id": id,
          "orderRevisionNumber": orderRevisionNumber,
          "totalPricing": totalPricing._fieldData,
          "redemptionDetail": redemptionDetail._fieldData,
          "items": items._fieldData,
        ])
      }

      public typealias TotalPricing = IOSChinaCommerceOrderFragment.TotalPricing

      public typealias RedemptionDetail = IOSChinaCommerceOrderFragment.RedemptionDetail

      public typealias Item = IOSChinaCommerceOrderFragment.Item
    }

    /// AsResponseStatus
    ///
    /// Parent Type: `ResponseStatus`
    public struct AsResponseStatus: BookingUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaCreateCommerceOrderFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.ResponseStatus }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .fragment(IOSChinaDttResponseStatusFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCreateCommerceOrderFragment.self,
        IOSChinaCreateCommerceOrderFragment.AsResponseStatus.self,
        IOSChinaDttResponseStatusFragment.self
      ] }

      /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
      public var code: String { __data["code"] }
      /// httpStatus code like 422
      public var httpStatus: Int? { __data["httpStatus"] }
      /// Errors from MGP domain services
      public var errors: [Error_SelectionSet]? { __data["errors"] }
      /// DTT warnings
      public var warnings: [Warning]? { __data["warnings"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaDttResponseStatusFragment: IOSChinaDttResponseStatusFragment { _toFragment() }
      }

      public init(
        __typename: String,
        code: String,
        httpStatus: Int? = nil,
        errors: [Error_SelectionSet]? = nil,
        warnings: [Warning]? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
          "code": code,
          "httpStatus": httpStatus,
          "errors": errors._fieldData,
          "warnings": warnings._fieldData,
        ])
      }

      public typealias Error_SelectionSet = IOSChinaDttResponseStatusFragment.Error_SelectionSet

      public typealias Warning = IOSChinaDttResponseStatusFragment.Warning
    }
  }

}