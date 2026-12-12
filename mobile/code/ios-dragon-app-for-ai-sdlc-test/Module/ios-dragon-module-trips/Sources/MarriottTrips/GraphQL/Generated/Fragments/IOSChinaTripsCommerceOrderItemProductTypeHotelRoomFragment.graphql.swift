// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment on CommerceOrderItemProductTypeHotelRoom { __typename reservationType ... @include(if: $includeSleepingRoomSegment) { sleepingRoomSegment { __typename ...iOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment } } ... @include(if: $includeHotelOperations) { hotelOperations( source: MOBILE guestDeviceId: $guestDeviceId stayRequestedBy: $stayRequestedBy ) { __typename ...iOSChinaTripsCommerceOrderItemProductHotelOpsFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductTypeHotelRoom }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("reservationType", String?.self),
      .include(if: "includeSleepingRoomSegment", .inlineFragment(IfIncludeSleepingRoomSegment.self)),
      .include(if: "includeHotelOperations", .inlineFragment(IfIncludeHotelOperations.self)),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.self
    ] }

    /// What kind of reservation this is, for example "GROUP" or "INDIVIDUAL"
    public var reservationType: String? { __data["reservationType"] }

    public var ifIncludeSleepingRoomSegment: IfIncludeSleepingRoomSegment? { _asInlineFragment() }
    public var ifIncludeHotelOperations: IfIncludeHotelOperations? { _asInlineFragment() }

    /// IfIncludeSleepingRoomSegment
    ///
    /// Parent Type: `CommerceOrderItemProductTypeHotelRoom`
    public struct IfIncludeSleepingRoomSegment: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductTypeHotelRoom }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("sleepingRoomSegment", SleepingRoomSegment?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.self,
        IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.IfIncludeSleepingRoomSegment.self
      ] }

      /// Sleeping room segment, can be used as a shortcut in queries that only need data from the room
      public var sleepingRoomSegment: SleepingRoomSegment? { __data["sleepingRoomSegment"] }
      /// What kind of reservation this is, for example "GROUP" or "INDIVIDUAL"
      public var reservationType: String? { __data["reservationType"] }

      /// IfIncludeSleepingRoomSegment.SleepingRoomSegment
      ///
      /// Parent Type: `CommerceOrderItemProductHotelSleepingRoomSegment`
      public struct SleepingRoomSegment: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductHotelSleepingRoomSegment }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.IfIncludeSleepingRoomSegment.SleepingRoomSegment.self,
          IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.self
        ] }

        /// Identifies the segment inside the reservation all along the reservation life
        public var id: TripsUXLGraph.ID { __data["id"] }
        /// Product for this segment such as a hotel room
        public var product: Product? { __data["product"] }
        /// Start date or checkIn date
        public var startDate: TripsUXLGraph.Date? { __data["startDate"] }
        /// End date or checkOut date
        public var endDate: TripsUXLGraph.Date? { __data["endDate"] }
        /// This is true for parent segment which has child segments with non room products within the reservation
        public var hasNonRoomProductAddOns: Bool? { __data["hasNonRoomProductAddOns"] }
        /// Details regarding the add-ons (guaranteed or non guaranteed for Marsha/DSP, non guaranteed for ACRS), also called as special requests, attached to an order or reservation
        public var addOns: [AddOn?]? { __data["addOns"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment: IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment { _toFragment() }
        }

        public typealias Product = IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.Product

        public typealias AddOn = IOSChinaTripsCommerceOrderItemProductHotelSleepingRoomSegmentFragment.AddOn
      }
    }

    /// IfIncludeHotelOperations
    ///
    /// Parent Type: `CommerceOrderItemProductTypeHotelRoom`
    public struct IfIncludeHotelOperations: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductTypeHotelRoom }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("hotelOperations", HotelOperations?.self, arguments: [
          "source": "MOBILE",
          "guestDeviceId": .variable("guestDeviceId"),
          "stayRequestedBy": .variable("stayRequestedBy")
        ]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.self,
        IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.IfIncludeHotelOperations.self
      ] }

      /// The hotel operations
      public var hotelOperations: HotelOperations? { __data["hotelOperations"] }
      /// What kind of reservation this is, for example "GROUP" or "INDIVIDUAL"
      public var reservationType: String? { __data["reservationType"] }

      /// IfIncludeHotelOperations.HotelOperations
      ///
      /// Parent Type: `CommerceOrderItemProductHotelOps`
      public struct HotelOperations: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductHotelOps }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.IfIncludeHotelOperations.HotelOperations.self
        ] }

        public var ifIncludeDigitalKey: IfIncludeDigitalKey? { _asInlineFragment() }
        public var ifIncludeStay: IfIncludeStay? { _asInlineFragment() }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsCommerceOrderItemProductHotelOpsFragment: IOSChinaTripsCommerceOrderItemProductHotelOpsFragment { _toFragment() }
        }

        /// IfIncludeHotelOperations.HotelOperations.IfIncludeDigitalKey
        ///
        /// Parent Type: `CommerceOrderItemProductHotelOps`
        public struct IfIncludeDigitalKey: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.IfIncludeHotelOperations.HotelOperations
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductHotelOps }
          @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeDigitalKey.self,
            IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.IfIncludeHotelOperations.HotelOperations.self
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.IfIncludeHotelOperations.HotelOperations.self,
            IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.IfIncludeHotelOperations.HotelOperations.IfIncludeDigitalKey.self,
            IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.self,
            IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeDigitalKey.self
          ] }

          /// Digital key details associated with the order
          public var digitalKey: DigitalKey? { __data["digitalKey"] }
          /// Composite key for the hotel stay
          public var key: Key { __data["key"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsCommerceOrderItemProductHotelOpsFragment: IOSChinaTripsCommerceOrderItemProductHotelOpsFragment { _toFragment() }
          }

          public typealias DigitalKey = IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeDigitalKey.DigitalKey

          public typealias Key = IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeDigitalKey.Key
        }

        /// IfIncludeHotelOperations.HotelOperations.IfIncludeStay
        ///
        /// Parent Type: `CommerceOrderItemProductHotelOps`
        public struct IfIncludeStay: TripsUXLGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.IfIncludeHotelOperations.HotelOperations
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductHotelOps }
          @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeStay.self,
            IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.IfIncludeHotelOperations.HotelOperations.self
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.IfIncludeHotelOperations.HotelOperations.self,
            IOSChinaTripsCommerceOrderItemProductTypeHotelRoomFragment.IfIncludeHotelOperations.HotelOperations.IfIncludeStay.self,
            IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.self,
            IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeStay.self
          ] }

          /// Stay (trips) associated with the order
          public var stay: Stay { __data["stay"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsCommerceOrderItemProductHotelOpsFragment: IOSChinaTripsCommerceOrderItemProductHotelOpsFragment { _toFragment() }
          }

          public typealias Stay = IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeStay.Stay
        }
      }
    }
  }

}