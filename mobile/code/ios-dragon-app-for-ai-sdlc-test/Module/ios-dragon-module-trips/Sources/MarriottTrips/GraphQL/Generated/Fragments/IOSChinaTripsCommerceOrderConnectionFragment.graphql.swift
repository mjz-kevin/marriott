// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderConnectionFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderConnectionFragment on CommerceOrderConnection { __typename edges { __typename node { __typename ...iOSChinaTripsCommerceOrderFragment } } pageInfo { __typename ...iOSChinaTripsPageInfoFragment } total }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderConnection }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("edges", [Edge?].self),
      .field("pageInfo", PageInfo?.self),
      .field("total", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderConnectionFragment.self
    ] }

    /// Commerce order edge
    public var edges: [Edge?] { __data["edges"] }
    /// Pagination information
    public var pageInfo: PageInfo? { __data["pageInfo"] }
    /// Total number of orders found
    public var total: Int? { __data["total"] }

    /// Edge
    ///
    /// Parent Type: `CommerceOrderEdge`
    public struct Edge: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderEdge }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("node", Node?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderConnectionFragment.Edge.self
      ] }

      /// Order
      public var node: Node? { __data["node"] }

      /// Edge.Node
      ///
      /// Parent Type: `CommerceOrder`
      public struct Node: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrder }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsCommerceOrderFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.self,
          IOSChinaTripsCommerceOrderFragment.self
        ] }

        /// Order ID
        public var id: TripsUXLGraph.ID { __data["id"] }
        /// Identifier of the cart associated with this order
        public var cartId: TripsUXLGraph.ID? { __data["cartId"] }
        /// Line items in the order
        public var items: [Item?]? { __data["items"] }
        /// Property gmtOffset for Amex fraud check
        public var gmtOffset: String? { __data["gmtOffset"] }
        /// Nickname for this order
        public var name: String? { __data["name"] }
        /// This field shows how many times the order has been updated, starts with 1, this has to be provided in update order request, so that order can validate if modification is being done on latest data
        public var orderRevisionNumber: Int? { __data["orderRevisionNumber"] }
        /// Status of the order
        public var status: GraphQLEnum<TripsUXLGraph.CommerceOrderStatus>? { __data["status"] }
        /// Total number of room line items that do not have a 'Cancelled' status (e.g., Active, Fulfilled)
        public var numberOfRooms: Int? { __data["numberOfRooms"] }

        public var ifIncludeAddOns: IfIncludeAddOns? { _asInlineFragment() }
        public var ifIncludePricing: IfIncludePricing? { _asInlineFragment() }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsCommerceOrderFragment: IOSChinaTripsCommerceOrderFragment { _toFragment() }
        }

        public typealias Item = IOSChinaTripsCommerceOrderFragment.Item

        /// Edge.Node.IfIncludeAddOns
        ///
        /// Parent Type: `CommerceOrder`
        public struct IfIncludeAddOns: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrder }
          @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.self,
            IOSChinaTripsCommerceOrderFragment.self,
            IOSChinaTripsCommerceOrderFragment.IfIncludeAddOns.self,
            IOSChinaTripsCommerceOrderAddOnsFragment.self
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.self,
            IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.self,
            IOSChinaTripsCommerceOrderFragment.self,
            IOSChinaTripsCommerceOrderFragment.IfIncludeAddOns.self,
            IOSChinaTripsCommerceOrderAddOnsFragment.self
          ] }

          /// Order ID
          public var id: TripsUXLGraph.ID { __data["id"] }
          /// Identifier of the cart associated with this order
          public var cartId: TripsUXLGraph.ID? { __data["cartId"] }
          /// Line items in the order
          public var items: [Item?]? { __data["items"] }
          /// Property gmtOffset for Amex fraud check
          public var gmtOffset: String? { __data["gmtOffset"] }
          /// Nickname for this order
          public var name: String? { __data["name"] }
          /// This field shows how many times the order has been updated, starts with 1, this has to be provided in update order request, so that order can validate if modification is being done on latest data
          public var orderRevisionNumber: Int? { __data["orderRevisionNumber"] }
          /// Status of the order
          public var status: GraphQLEnum<TripsUXLGraph.CommerceOrderStatus>? { __data["status"] }
          /// Total number of room line items that do not have a 'Cancelled' status (e.g., Active, Fulfilled)
          public var numberOfRooms: Int? { __data["numberOfRooms"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsCommerceOrderFragment: IOSChinaTripsCommerceOrderFragment { _toFragment() }
            public var iOSChinaTripsCommerceOrderAddOnsFragment: IOSChinaTripsCommerceOrderAddOnsFragment { _toFragment() }
          }

          /// Edge.Node.IfIncludeAddOns.Item
          ///
          /// Parent Type: `CommerceOrderItem`
          public struct Item: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.self,
              IOSChinaTripsCommerceOrderFragment.Item.self,
              IOSChinaTripsCommerceOrderItemFragment.self,
              IOSChinaTripsCommerceOrderAddOnsFragment.Item.self
            ] }

            /// Identifier for this order line item
            public var id: TripsUXLGraph.ID { __data["id"] }
            /// Order ID
            public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
            /// Item quantity
            public var quantity: Int? { __data["quantity"] }
            /// Encoded token that represents a valid non-signed-in user.
            /// This is usually retrieved as part of the four factor lookup.
            /// Will be sent to backend as x-requested-by header
            public var requestedBy: String? { __data["requestedBy"] }
            /// CustomerID
            public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
            /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
            public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
            /// Basic Information for item
            public var basicInformation: BasicInformation? { __data["basicInformation"] }
            /// The type of product whether room reservation, insurance, etc
            public var productType: ProductType? { __data["productType"] }

            public var ifIncludeAwards: IfIncludeAwards? { _asInlineFragment() }
            public var ifIncludeGuestInfo: IfIncludeGuestInfo? { _asInlineFragment() }
            public var ifIncludeHotel: IfIncludeHotel? { _asInlineFragment() }
            public var ifIncludeProductType: IfIncludeProductType? { _asInlineFragment() }
            public var ifIncludePaymentMethod: IfIncludePaymentMethod? { _asInlineFragment() }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaTripsCommerceOrderItemFragment: IOSChinaTripsCommerceOrderItemFragment { _toFragment() }
            }

            public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation

            public typealias ProductType = IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType

            /// Edge.Node.IfIncludeAddOns.Item.IfIncludeAwards
            ///
            /// Parent Type: `CommerceOrderItem`
            public struct IfIncludeAwards: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
              @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeAwards.self,
                IOSChinaTripsCommerceOrderAddOnsFragment.Item.self
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.self,
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.IfIncludeAwards.self,
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeAwards.self,
                IOSChinaTripsCommerceOrderAddOnsFragment.Item.self
              ] }

              /// Identifier for this order line item
              public var id: TripsUXLGraph.ID { __data["id"] }
              /// Order ID
              public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
              /// Item quantity
              public var quantity: Int? { __data["quantity"] }
              /// Encoded token that represents a valid non-signed-in user.
              /// This is usually retrieved as part of the four factor lookup.
              /// Will be sent to backend as x-requested-by header
              public var requestedBy: String? { __data["requestedBy"] }
              /// CustomerID
              public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
              /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
              public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
              /// Basic Information for item
              public var basicInformation: BasicInformation? { __data["basicInformation"] }
              /// NUA Information for this confirmation number
              public var nuaInformation: NuaInformation? { __data["nuaInformation"] }
              /// The type of product whether room reservation, insurance, etc
              public var productType: ProductType? { __data["productType"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceOrderItemFragment: IOSChinaTripsCommerceOrderItemFragment { _toFragment() }
              }

              public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation

              public typealias NuaInformation = IOSChinaTripsCommerceOrderItemFragment.IfIncludeAwards.NuaInformation

              public typealias ProductType = IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType
            }

            /// Edge.Node.IfIncludeAddOns.Item.IfIncludeGuestInfo
            ///
            /// Parent Type: `CommerceOrderItem`
            public struct IfIncludeGuestInfo: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
              @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeGuestInfo.self,
                IOSChinaTripsGuestInfoFragment.self,
                IOSChinaTripsCommerceOrderAddOnsFragment.Item.self
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.self,
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.IfIncludeGuestInfo.self,
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeGuestInfo.self,
                IOSChinaTripsGuestInfoFragment.self,
                IOSChinaTripsCommerceOrderAddOnsFragment.Item.self
              ] }

              /// Identifier for this order line item
              public var id: TripsUXLGraph.ID { __data["id"] }
              /// Order ID
              public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
              /// Item quantity
              public var quantity: Int? { __data["quantity"] }
              /// Encoded token that represents a valid non-signed-in user.
              /// This is usually retrieved as part of the four factor lookup.
              /// Will be sent to backend as x-requested-by header
              public var requestedBy: String? { __data["requestedBy"] }
              /// CustomerID
              public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
              /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
              public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
              /// Basic Information for item
              public var basicInformation: BasicInformation? { __data["basicInformation"] }
              /// Guest information for this line item
              public var guestList: GuestList? { __data["guestList"] }
              /// Number of guests and child ages
              public var guestCount: GuestCount? { __data["guestCount"] }
              /// The type of product whether room reservation, insurance, etc
              public var productType: ProductType? { __data["productType"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceOrderItemFragment: IOSChinaTripsCommerceOrderItemFragment { _toFragment() }
                public var iOSChinaTripsGuestInfoFragment: IOSChinaTripsGuestInfoFragment { _toFragment() }
              }

              public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation

              public typealias GuestList = IOSChinaTripsGuestInfoFragment.GuestList

              public typealias GuestCount = IOSChinaTripsGuestInfoFragment.GuestCount

              public typealias ProductType = IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType
            }

            /// Edge.Node.IfIncludeAddOns.Item.IfIncludeHotel
            ///
            /// Parent Type: `CommerceOrderItem`
            public struct IfIncludeHotel: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
              @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeHotel.self,
                IOSChinaTripsCommerceOrderAddOnsFragment.Item.self
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.self,
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.IfIncludeHotel.self,
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeHotel.self,
                IOSChinaTripsCommerceOrderAddOnsFragment.Item.self
              ] }

              /// Identifier for this order line item
              public var id: TripsUXLGraph.ID { __data["id"] }
              /// Order ID
              public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
              /// Item quantity
              public var quantity: Int? { __data["quantity"] }
              /// Encoded token that represents a valid non-signed-in user.
              /// This is usually retrieved as part of the four factor lookup.
              /// Will be sent to backend as x-requested-by header
              public var requestedBy: String? { __data["requestedBy"] }
              /// CustomerID
              public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
              /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
              public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
              /// Basic Information for item
              public var basicInformation: BasicInformation? { __data["basicInformation"] }
              /// Property related to this product such as a hotel
              public var property: Property? { __data["property"] }
              /// The type of product whether room reservation, insurance, etc
              public var productType: ProductType? { __data["productType"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceOrderItemFragment: IOSChinaTripsCommerceOrderItemFragment { _toFragment() }
              }

              public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation

              public typealias Property = IOSChinaTripsCommerceOrderItemFragment.IfIncludeHotel.Property

              public typealias ProductType = IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType
            }

            /// Edge.Node.IfIncludeAddOns.Item.IfIncludeProductType
            ///
            /// Parent Type: `CommerceOrderItem`
            public struct IfIncludeProductType: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
              @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.self,
                IOSChinaTripsCommerceOrderAddOnsFragment.Item.self
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.self,
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.IfIncludeProductType.self,
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.self,
                IOSChinaTripsCommerceOrderAddOnsFragment.Item.self
              ] }

              /// Identifier for this order line item
              public var id: TripsUXLGraph.ID { __data["id"] }
              /// Order ID
              public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
              /// Item quantity
              public var quantity: Int? { __data["quantity"] }
              /// Encoded token that represents a valid non-signed-in user.
              /// This is usually retrieved as part of the four factor lookup.
              /// Will be sent to backend as x-requested-by header
              public var requestedBy: String? { __data["requestedBy"] }
              /// CustomerID
              public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
              /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
              public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
              /// Basic Information for item
              public var basicInformation: BasicInformation? { __data["basicInformation"] }
              /// The type of product whether room reservation, insurance, etc
              public var productType: ProductType? { __data["productType"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceOrderItemFragment: IOSChinaTripsCommerceOrderItemFragment { _toFragment() }
              }

              public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation

              /// Edge.Node.IfIncludeAddOns.Item.IfIncludeProductType.ProductType
              ///
              /// Parent Type: `CommerceOrderItemProductType`
              public struct ProductType: TripsUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.CommerceOrderItemProductType }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.IfIncludeProductType.ProductType.self
                ] }

                public var asCommerceOrderItemProductTypeHotelRoom: AsCommerceOrderItemProductTypeHotelRoom? { _asInlineFragment() }

                /// Edge.Node.IfIncludeAddOns.Item.IfIncludeProductType.ProductType.AsCommerceOrderItemProductTypeHotelRoom
                ///
                /// Parent Type: `CommerceOrderItemProductTypeHotelRoom`
                public struct AsCommerceOrderItemProductTypeHotelRoom: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.IfIncludeProductType.ProductType
                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductTypeHotelRoom }
                  @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.self,
                    IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self,
                    IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.IfIncludeProductType.ProductType.self,
                    IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.IfIncludeProductType.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self,
                    IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.self,
                    IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.ProductType.self,
                    IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self,
                    IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType.self,
                    IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self
                  ] }

                  /// What kind of reservation this is, for example "GROUP" or "INDIVIDUAL"
                  public var reservationType: String? { __data["reservationType"] }
                  /// Segment information consisting of offer details
                  public var segments: [Segment?]? { __data["segments"] }

                  public struct Fragments: FragmentContainer {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    public var iOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment: IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment { _toFragment() }
                  }

                  public typealias Segment = IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.Segment
                }
              }
            }

            /// Edge.Node.IfIncludeAddOns.Item.IfIncludePaymentMethod
            ///
            /// Parent Type: `CommerceOrderItem`
            public struct IfIncludePaymentMethod: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
              @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludePaymentMethod.self,
                IOSChinaTripsCommerceOrderAddOnsFragment.Item.self
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.self,
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludeAddOns.Item.IfIncludePaymentMethod.self,
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludePaymentMethod.self,
                IOSChinaTripsCommerceOrderAddOnsFragment.Item.self
              ] }

              /// Identifier for this order line item
              public var id: TripsUXLGraph.ID { __data["id"] }
              /// Order ID
              public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
              /// Item quantity
              public var quantity: Int? { __data["quantity"] }
              /// Encoded token that represents a valid non-signed-in user.
              /// This is usually retrieved as part of the four factor lookup.
              /// Will be sent to backend as x-requested-by header
              public var requestedBy: String? { __data["requestedBy"] }
              /// CustomerID
              public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
              /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
              public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
              /// Basic Information for item
              public var basicInformation: BasicInformation? { __data["basicInformation"] }
              /// Order line item payment methods
              public var paymentMethods: [PaymentMethod?]? { __data["paymentMethods"] }
              /// The type of product whether room reservation, insurance, etc
              public var productType: ProductType? { __data["productType"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceOrderItemFragment: IOSChinaTripsCommerceOrderItemFragment { _toFragment() }
              }

              public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation

              public typealias PaymentMethod = IOSChinaTripsCommerceOrderItemFragment.IfIncludePaymentMethod.PaymentMethod

              public typealias ProductType = IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType
            }
          }
        }

        /// Edge.Node.IfIncludePricing
        ///
        /// Parent Type: `CommerceOrder`
        public struct IfIncludePricing: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrder }
          @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.self,
            IOSChinaTripsCommerceOrderFragment.self,
            IOSChinaTripsCommerceOrderFragment.IfIncludePricing.self,
            IOSChinaTripsCommerceOrderPricingFragment.self
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.self,
            IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.self,
            IOSChinaTripsCommerceOrderFragment.self,
            IOSChinaTripsCommerceOrderFragment.IfIncludePricing.self,
            IOSChinaTripsCommerceOrderPricingFragment.self
          ] }

          /// Order ID
          public var id: TripsUXLGraph.ID { __data["id"] }
          /// Identifier of the cart associated with this order
          public var cartId: TripsUXLGraph.ID? { __data["cartId"] }
          /// Line items in the order
          public var items: [Item?]? { __data["items"] }
          /// Property gmtOffset for Amex fraud check
          public var gmtOffset: String? { __data["gmtOffset"] }
          /// Nickname for this order
          public var name: String? { __data["name"] }
          /// This field shows how many times the order has been updated, starts with 1, this has to be provided in update order request, so that order can validate if modification is being done on latest data
          public var orderRevisionNumber: Int? { __data["orderRevisionNumber"] }
          /// Status of the order
          public var status: GraphQLEnum<TripsUXLGraph.CommerceOrderStatus>? { __data["status"] }
          /// Total number of room line items that do not have a 'Cancelled' status (e.g., Active, Fulfilled)
          public var numberOfRooms: Int? { __data["numberOfRooms"] }
          /// Total pricing of order
          public var totalPricing: TotalPricing? { __data["totalPricing"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsCommerceOrderFragment: IOSChinaTripsCommerceOrderFragment { _toFragment() }
            public var iOSChinaTripsCommerceOrderPricingFragment: IOSChinaTripsCommerceOrderPricingFragment { _toFragment() }
          }

          /// Edge.Node.IfIncludePricing.Item
          ///
          /// Parent Type: `CommerceOrderItem`
          public struct Item: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.self,
              IOSChinaTripsCommerceOrderFragment.Item.self,
              IOSChinaTripsCommerceOrderItemFragment.self,
              IOSChinaTripsCommerceOrderPricingFragment.Item.self,
              IOSChinaTripsCommerceOrderItemPricingFragment.self
            ] }

            /// Identifier for this order line item
            public var id: TripsUXLGraph.ID { __data["id"] }
            /// Order ID
            public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
            /// Item quantity
            public var quantity: Int? { __data["quantity"] }
            /// Encoded token that represents a valid non-signed-in user.
            /// This is usually retrieved as part of the four factor lookup.
            /// Will be sent to backend as x-requested-by header
            public var requestedBy: String? { __data["requestedBy"] }
            /// CustomerID
            public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
            /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
            public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
            /// Basic Information for item
            public var basicInformation: BasicInformation? { __data["basicInformation"] }
            /// Total pricing of order line item
            public var totalPricing: TotalPricing? { __data["totalPricing"] }
            /// The type of product whether room reservation, insurance, etc
            public var productType: ProductType? { __data["productType"] }

            public var ifIncludeAwards: IfIncludeAwards? { _asInlineFragment() }
            public var ifIncludeGuestInfo: IfIncludeGuestInfo? { _asInlineFragment() }
            public var ifIncludeHotel: IfIncludeHotel? { _asInlineFragment() }
            public var ifIncludeProductType: IfIncludeProductType? { _asInlineFragment() }
            public var ifIncludePaymentMethod: IfIncludePaymentMethod? { _asInlineFragment() }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaTripsCommerceOrderItemFragment: IOSChinaTripsCommerceOrderItemFragment { _toFragment() }
              public var iOSChinaTripsCommerceOrderItemPricingFragment: IOSChinaTripsCommerceOrderItemPricingFragment { _toFragment() }
            }

            public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation

            public typealias TotalPricing = IOSChinaTripsCommerceOrderItemPricingFragment.TotalPricing

            public typealias ProductType = IOSChinaTripsCommerceOrderItemPricingFragment.ProductType

            /// Edge.Node.IfIncludePricing.Item.IfIncludeAwards
            ///
            /// Parent Type: `CommerceOrderItem`
            public struct IfIncludeAwards: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
              @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeAwards.self,
                IOSChinaTripsCommerceOrderPricingFragment.Item.self,
                IOSChinaTripsCommerceOrderItemPricingFragment.self
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.self,
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.IfIncludeAwards.self,
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeAwards.self,
                IOSChinaTripsCommerceOrderPricingFragment.Item.self,
                IOSChinaTripsCommerceOrderItemPricingFragment.self
              ] }

              /// Identifier for this order line item
              public var id: TripsUXLGraph.ID { __data["id"] }
              /// Order ID
              public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
              /// Item quantity
              public var quantity: Int? { __data["quantity"] }
              /// Encoded token that represents a valid non-signed-in user.
              /// This is usually retrieved as part of the four factor lookup.
              /// Will be sent to backend as x-requested-by header
              public var requestedBy: String? { __data["requestedBy"] }
              /// CustomerID
              public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
              /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
              public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
              /// Basic Information for item
              public var basicInformation: BasicInformation? { __data["basicInformation"] }
              /// NUA Information for this confirmation number
              public var nuaInformation: NuaInformation? { __data["nuaInformation"] }
              /// Total pricing of order line item
              public var totalPricing: TotalPricing? { __data["totalPricing"] }
              /// The type of product whether room reservation, insurance, etc
              public var productType: ProductType? { __data["productType"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceOrderItemFragment: IOSChinaTripsCommerceOrderItemFragment { _toFragment() }
                public var iOSChinaTripsCommerceOrderItemPricingFragment: IOSChinaTripsCommerceOrderItemPricingFragment { _toFragment() }
              }

              public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation

              public typealias NuaInformation = IOSChinaTripsCommerceOrderItemFragment.IfIncludeAwards.NuaInformation

              public typealias TotalPricing = IOSChinaTripsCommerceOrderItemPricingFragment.TotalPricing

              public typealias ProductType = IOSChinaTripsCommerceOrderItemPricingFragment.ProductType
            }

            /// Edge.Node.IfIncludePricing.Item.IfIncludeGuestInfo
            ///
            /// Parent Type: `CommerceOrderItem`
            public struct IfIncludeGuestInfo: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
              @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeGuestInfo.self,
                IOSChinaTripsGuestInfoFragment.self,
                IOSChinaTripsCommerceOrderPricingFragment.Item.self,
                IOSChinaTripsCommerceOrderItemPricingFragment.self
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.self,
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.IfIncludeGuestInfo.self,
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeGuestInfo.self,
                IOSChinaTripsGuestInfoFragment.self,
                IOSChinaTripsCommerceOrderPricingFragment.Item.self,
                IOSChinaTripsCommerceOrderItemPricingFragment.self
              ] }

              /// Identifier for this order line item
              public var id: TripsUXLGraph.ID { __data["id"] }
              /// Order ID
              public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
              /// Item quantity
              public var quantity: Int? { __data["quantity"] }
              /// Encoded token that represents a valid non-signed-in user.
              /// This is usually retrieved as part of the four factor lookup.
              /// Will be sent to backend as x-requested-by header
              public var requestedBy: String? { __data["requestedBy"] }
              /// CustomerID
              public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
              /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
              public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
              /// Basic Information for item
              public var basicInformation: BasicInformation? { __data["basicInformation"] }
              /// Guest information for this line item
              public var guestList: GuestList? { __data["guestList"] }
              /// Number of guests and child ages
              public var guestCount: GuestCount? { __data["guestCount"] }
              /// Total pricing of order line item
              public var totalPricing: TotalPricing? { __data["totalPricing"] }
              /// The type of product whether room reservation, insurance, etc
              public var productType: ProductType? { __data["productType"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceOrderItemFragment: IOSChinaTripsCommerceOrderItemFragment { _toFragment() }
                public var iOSChinaTripsGuestInfoFragment: IOSChinaTripsGuestInfoFragment { _toFragment() }
                public var iOSChinaTripsCommerceOrderItemPricingFragment: IOSChinaTripsCommerceOrderItemPricingFragment { _toFragment() }
              }

              public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation

              public typealias GuestList = IOSChinaTripsGuestInfoFragment.GuestList

              public typealias GuestCount = IOSChinaTripsGuestInfoFragment.GuestCount

              public typealias TotalPricing = IOSChinaTripsCommerceOrderItemPricingFragment.TotalPricing

              public typealias ProductType = IOSChinaTripsCommerceOrderItemPricingFragment.ProductType
            }

            /// Edge.Node.IfIncludePricing.Item.IfIncludeHotel
            ///
            /// Parent Type: `CommerceOrderItem`
            public struct IfIncludeHotel: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
              @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeHotel.self,
                IOSChinaTripsCommerceOrderPricingFragment.Item.self,
                IOSChinaTripsCommerceOrderItemPricingFragment.self
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.self,
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.IfIncludeHotel.self,
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeHotel.self,
                IOSChinaTripsCommerceOrderPricingFragment.Item.self,
                IOSChinaTripsCommerceOrderItemPricingFragment.self
              ] }

              /// Identifier for this order line item
              public var id: TripsUXLGraph.ID { __data["id"] }
              /// Order ID
              public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
              /// Item quantity
              public var quantity: Int? { __data["quantity"] }
              /// Encoded token that represents a valid non-signed-in user.
              /// This is usually retrieved as part of the four factor lookup.
              /// Will be sent to backend as x-requested-by header
              public var requestedBy: String? { __data["requestedBy"] }
              /// CustomerID
              public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
              /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
              public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
              /// Basic Information for item
              public var basicInformation: BasicInformation? { __data["basicInformation"] }
              /// Property related to this product such as a hotel
              public var property: Property? { __data["property"] }
              /// Total pricing of order line item
              public var totalPricing: TotalPricing? { __data["totalPricing"] }
              /// The type of product whether room reservation, insurance, etc
              public var productType: ProductType? { __data["productType"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceOrderItemFragment: IOSChinaTripsCommerceOrderItemFragment { _toFragment() }
                public var iOSChinaTripsCommerceOrderItemPricingFragment: IOSChinaTripsCommerceOrderItemPricingFragment { _toFragment() }
              }

              public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation

              public typealias Property = IOSChinaTripsCommerceOrderItemFragment.IfIncludeHotel.Property

              public typealias TotalPricing = IOSChinaTripsCommerceOrderItemPricingFragment.TotalPricing

              public typealias ProductType = IOSChinaTripsCommerceOrderItemPricingFragment.ProductType
            }

            /// Edge.Node.IfIncludePricing.Item.IfIncludeProductType
            ///
            /// Parent Type: `CommerceOrderItem`
            public struct IfIncludeProductType: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
              @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.self,
                IOSChinaTripsCommerceOrderPricingFragment.Item.self,
                IOSChinaTripsCommerceOrderItemPricingFragment.self
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.self,
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.IfIncludeProductType.self,
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.self,
                IOSChinaTripsCommerceOrderPricingFragment.Item.self,
                IOSChinaTripsCommerceOrderItemPricingFragment.self
              ] }

              /// Identifier for this order line item
              public var id: TripsUXLGraph.ID { __data["id"] }
              /// Order ID
              public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
              /// Item quantity
              public var quantity: Int? { __data["quantity"] }
              /// Encoded token that represents a valid non-signed-in user.
              /// This is usually retrieved as part of the four factor lookup.
              /// Will be sent to backend as x-requested-by header
              public var requestedBy: String? { __data["requestedBy"] }
              /// CustomerID
              public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
              /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
              public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
              /// Basic Information for item
              public var basicInformation: BasicInformation? { __data["basicInformation"] }
              /// The type of product whether room reservation, insurance, etc
              public var productType: ProductType? { __data["productType"] }
              /// Total pricing of order line item
              public var totalPricing: TotalPricing? { __data["totalPricing"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceOrderItemFragment: IOSChinaTripsCommerceOrderItemFragment { _toFragment() }
                public var iOSChinaTripsCommerceOrderItemPricingFragment: IOSChinaTripsCommerceOrderItemPricingFragment { _toFragment() }
              }

              public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation

              /// Edge.Node.IfIncludePricing.Item.IfIncludeProductType.ProductType
              ///
              /// Parent Type: `CommerceOrderItemProductType`
              public struct ProductType: TripsUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.CommerceOrderItemProductType }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.IfIncludeProductType.ProductType.self
                ] }

                public var asCommerceOrderItemProductTypeHotelRoom: AsCommerceOrderItemProductTypeHotelRoom? { _asInlineFragment() }

                /// Edge.Node.IfIncludePricing.Item.IfIncludeProductType.ProductType.AsCommerceOrderItemProductTypeHotelRoom
                ///
                /// Parent Type: `CommerceOrderItemProductTypeHotelRoom`
                public struct AsCommerceOrderItemProductTypeHotelRoom: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.IfIncludeProductType.ProductType
                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductTypeHotelRoom }
                  @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.self,
                    IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self,
                    IOSChinaTripsCommerceOrderItemPricingFragment.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.IfIncludeProductType.ProductType.self,
                    IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.IfIncludeProductType.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self,
                    IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.self,
                    IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.ProductType.self,
                    IOSChinaTripsCommerceOrderItemFragment.IfIncludeProductType.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self,
                    IOSChinaTripsCommerceOrderItemPricingFragment.ProductType.self,
                    IOSChinaTripsCommerceOrderItemPricingFragment.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self
                  ] }

                  /// What kind of reservation this is, for example "GROUP" or "INDIVIDUAL"
                  public var reservationType: String? { __data["reservationType"] }
                  /// Sleeping room segment, can be used as a shortcut in queries that only need data from the room
                  public var sleepingRoomSegment: SleepingRoomSegment? { __data["sleepingRoomSegment"] }

                  public struct Fragments: FragmentContainer {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    public var iOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment: IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment { _toFragment() }
                  }

                  public typealias SleepingRoomSegment = IOSChinaTripsCommerceOrderItemPricingFragment.ProductType.AsCommerceOrderItemProductTypeHotelRoom.SleepingRoomSegment
                }
              }

              public typealias TotalPricing = IOSChinaTripsCommerceOrderItemPricingFragment.TotalPricing
            }

            /// Edge.Node.IfIncludePricing.Item.IfIncludePaymentMethod
            ///
            /// Parent Type: `CommerceOrderItem`
            public struct IfIncludePaymentMethod: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
              @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludePaymentMethod.self,
                IOSChinaTripsCommerceOrderPricingFragment.Item.self,
                IOSChinaTripsCommerceOrderItemPricingFragment.self
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.self,
                IOSChinaTripsCommerceOrderConnectionFragment.Edge.Node.IfIncludePricing.Item.IfIncludePaymentMethod.self,
                IOSChinaTripsCommerceOrderFragment.Item.self,
                IOSChinaTripsCommerceOrderItemFragment.self,
                IOSChinaTripsCommerceOrderItemFragment.IfIncludePaymentMethod.self,
                IOSChinaTripsCommerceOrderPricingFragment.Item.self,
                IOSChinaTripsCommerceOrderItemPricingFragment.self
              ] }

              /// Identifier for this order line item
              public var id: TripsUXLGraph.ID { __data["id"] }
              /// Order ID
              public var orderId: TripsUXLGraph.ID? { __data["orderId"] }
              /// Item quantity
              public var quantity: Int? { __data["quantity"] }
              /// Encoded token that represents a valid non-signed-in user.
              /// This is usually retrieved as part of the four factor lookup.
              /// Will be sent to backend as x-requested-by header
              public var requestedBy: String? { __data["requestedBy"] }
              /// CustomerID
              public var reserverCustomerId: TripsUXLGraph.ID? { __data["reserverCustomerId"] }
              /// This field will show how many times the line item has been updated. Start value for it is 0. This has to be provided in update order request, so that order can validate if modification is being done on latest data
              public var reservationRevisionNumber: Int? { __data["reservationRevisionNumber"] }
              /// Basic Information for item
              public var basicInformation: BasicInformation? { __data["basicInformation"] }
              /// Order line item payment methods
              public var paymentMethods: [PaymentMethod?]? { __data["paymentMethods"] }
              /// Total pricing of order line item
              public var totalPricing: TotalPricing? { __data["totalPricing"] }
              /// The type of product whether room reservation, insurance, etc
              public var productType: ProductType? { __data["productType"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceOrderItemFragment: IOSChinaTripsCommerceOrderItemFragment { _toFragment() }
                public var iOSChinaTripsCommerceOrderItemPricingFragment: IOSChinaTripsCommerceOrderItemPricingFragment { _toFragment() }
              }

              public typealias BasicInformation = IOSChinaTripsCommerceOrderItemFragment.BasicInformation

              public typealias PaymentMethod = IOSChinaTripsCommerceOrderItemFragment.IfIncludePaymentMethod.PaymentMethod

              public typealias TotalPricing = IOSChinaTripsCommerceOrderItemPricingFragment.TotalPricing

              public typealias ProductType = IOSChinaTripsCommerceOrderItemPricingFragment.ProductType
            }
          }

          public typealias TotalPricing = IOSChinaTripsCommerceOrderPricingFragment.TotalPricing
        }
      }
    }

    /// PageInfo
    ///
    /// Parent Type: `PageInfo`
    public struct PageInfo: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PageInfo }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsPageInfoFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderConnectionFragment.PageInfo.self,
        IOSChinaTripsPageInfoFragment.self
      ] }

      /// When paginating, the current offset for the request.
      public var currentOffset: Int? { __data["currentOffset"] }
      /// When paginating forwards, are there more items?
      public var hasNextPage: Bool? { __data["hasNextPage"] }
      /// When paginating backwards, are there more items?
      public var hasPreviousPage: Bool? { __data["hasPreviousPage"] }
      /// When paginating forwards, the offset to continue.
      public var nextOffset: Int? { __data["nextOffset"] }
      /// When paginating backwards, the offset to continue.
      public var previousOffset: Int? { __data["previousOffset"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsPageInfoFragment: IOSChinaTripsPageInfoFragment { _toFragment() }
      }
    }
  }

}