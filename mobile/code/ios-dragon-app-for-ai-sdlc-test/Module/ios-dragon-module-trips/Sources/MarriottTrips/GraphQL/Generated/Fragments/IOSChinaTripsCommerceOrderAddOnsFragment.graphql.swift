// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderAddOnsFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderAddOnsFragment on CommerceOrder { __typename items { __typename productType { __typename ... on CommerceOrderItemProductTypeHotelRoom { segments { __typename addOns { __typename ...iOSChinaTripsCommerceOrderAddOnFragment } } } } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrder }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("items", [Item?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderAddOnsFragment.self
    ] }

    /// Line items in the order
    public var items: [Item?]? { __data["items"] }

    /// Item
    ///
    /// Parent Type: `CommerceOrderItem`
    public struct Item: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItem }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("productType", ProductType?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderAddOnsFragment.Item.self
      ] }

      /// The type of product whether room reservation, insurance, etc
      public var productType: ProductType? { __data["productType"] }

      /// Item.ProductType
      ///
      /// Parent Type: `CommerceOrderItemProductType`
      public struct ProductType: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.CommerceOrderItemProductType }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsCommerceOrderItemProductTypeHotelRoom.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType.self
        ] }

        public var asCommerceOrderItemProductTypeHotelRoom: AsCommerceOrderItemProductTypeHotelRoom? { _asInlineFragment() }

        /// Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom
        ///
        /// Parent Type: `CommerceOrderItemProductTypeHotelRoom`
        public struct AsCommerceOrderItemProductTypeHotelRoom: TripsUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductTypeHotelRoom }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("segments", [Segment?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType.self,
            IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.self
          ] }

          /// Segment information consisting of offer details
          public var segments: [Segment?]? { __data["segments"] }

          /// Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.Segment
          ///
          /// Parent Type: `CommerceOrderItemProductHotelRoomSegment`
          public struct Segment: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductHotelRoomSegment }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("addOns", [AddOn].self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.Segment.self
            ] }

            /// Details regarding the add-ons (guaranteed or non guaranteed for Marsha/DSP, non guaranteed for ACRS), also called as special requests, attached to an order or reservation
            public var addOns: [AddOn] { __data["addOns"] }

            /// Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.Segment.AddOn
            ///
            /// Parent Type: `CommerceOrderAddOn`
            public struct AddOn: TripsUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderAddOn }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaTripsCommerceOrderAddOnFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCommerceOrderAddOnsFragment.Item.ProductType.AsCommerceOrderItemProductTypeHotelRoom.Segment.AddOn.self,
                IOSChinaTripsCommerceOrderAddOnFragment.self
              ] }

              /// Sequence number representing id of this object, example: SPR001
              public var id: String? { __data["id"] }
              /// Add-on category, i.e. kitchen type, bed type, accessibility, etc.
              public var category: Category? { __data["category"] }
              /// Description of add-on
              public var description: String? { __data["description"] }
              /// End date for add-on request, YYYY-MM-DD
              public var endDate: TripsUXLGraph.Date? { __data["endDate"] }
              /// Guest room type, i.e. suites, king bed rooms, villa, etc.
              public var guestRoomType: GraphQLEnum<TripsUXLGraph.CommerceGuestRoomTypeAttribute>? { __data["guestRoomType"] }
              /// Set to true for guest viewable
              public var isGuestViewable: Bool? { __data["isGuestViewable"] }
              /// Maximum number of preferences that can be specified
              public var maxAllowableRequests: Int? { __data["maxAllowableRequests"] }
              /// Number of units of the add-on requested
              public var numberOfRequestSlots: Int? { __data["numberOfRequestSlots"] }
              /// Request code of special request preference or add-on
              public var requestCode: String? { __data["requestCode"] }
              /// Start date for add-on request, YYYY-MM-DD
              public var startDate: TripsUXLGraph.Date? { __data["startDate"] }
              /// Status of add-on request, i.e. guaranteed, denied, requested, etc.
              public var status: GraphQLEnum<TripsUXLGraph.ProductAddOnRequestStatus>? { __data["status"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsCommerceOrderAddOnFragment: IOSChinaTripsCommerceOrderAddOnFragment { _toFragment() }
              }

              public typealias Category = IOSChinaTripsCommerceOrderAddOnFragment.Category
            }
          }
        }
      }
    }
  }

}