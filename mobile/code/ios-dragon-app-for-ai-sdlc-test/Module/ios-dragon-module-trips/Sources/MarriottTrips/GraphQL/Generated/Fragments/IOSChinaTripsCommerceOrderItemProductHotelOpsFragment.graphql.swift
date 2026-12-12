// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderItemProductHotelOpsFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderItemProductHotelOpsFragment on CommerceOrderItemProductHotelOps { __typename ... @include(if: $includeDigitalKey) { digitalKey { __typename ... on HotelOpsDigitalKeyDetail { ...iOSChinaTripsHotelOpsDigitalKeyDetailFragment } } key { __typename ...iOSChinaTripsCommerceOrderItemProductHotelOpsKeyFragment } } ... @include(if: $includeStay) { stay { __typename ... on HotelOpsStay { ...iOSChinaTripsHotelOpsStayFragment } } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductHotelOps }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .include(if: "includeDigitalKey", .inlineFragment(IfIncludeDigitalKey.self)),
      .include(if: "includeStay", .inlineFragment(IfIncludeStay.self)),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.self
    ] }

    public var ifIncludeDigitalKey: IfIncludeDigitalKey? { _asInlineFragment() }
    public var ifIncludeStay: IfIncludeStay? { _asInlineFragment() }

    /// IfIncludeDigitalKey
    ///
    /// Parent Type: `CommerceOrderItemProductHotelOps`
    public struct IfIncludeDigitalKey: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsCommerceOrderItemProductHotelOpsFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductHotelOps }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("digitalKey", DigitalKey?.self),
        .field("key", Key.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.self,
        IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeDigitalKey.self
      ] }

      /// Digital key details associated with the order
      public var digitalKey: DigitalKey? { __data["digitalKey"] }
      /// Composite key for the hotel stay
      public var key: Key { __data["key"] }

      /// IfIncludeDigitalKey.DigitalKey
      ///
      /// Parent Type: `HotelOpsDigitalKeyResponse`
      public struct DigitalKey: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.HotelOpsDigitalKeyResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsHotelOpsDigitalKeyDetail.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeDigitalKey.DigitalKey.self
        ] }

        public var asHotelOpsDigitalKeyDetail: AsHotelOpsDigitalKeyDetail? { _asInlineFragment() }

        /// IfIncludeDigitalKey.DigitalKey.AsHotelOpsDigitalKeyDetail
        ///
        /// Parent Type: `HotelOpsDigitalKeyDetail`
        public struct AsHotelOpsDigitalKeyDetail: TripsUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeDigitalKey.DigitalKey
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsDigitalKeyDetail }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaTripsHotelOpsDigitalKeyDetailFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeDigitalKey.DigitalKey.self,
            IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeDigitalKey.DigitalKey.AsHotelOpsDigitalKeyDetail.self,
            IOSChinaTripsHotelOpsDigitalKeyDetailFragment.self
          ] }

          /// Detail related to digital key
          public var key: Key? { __data["key"] }
          /// Detail related to shared digital key
          public var sharedKeys: [SharedKey] { __data["sharedKeys"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsHotelOpsDigitalKeyDetailFragment: IOSChinaTripsHotelOpsDigitalKeyDetailFragment { _toFragment() }
          }

          public typealias Key = IOSChinaTripsHotelOpsDigitalKeyDetailFragment.Key

          public typealias SharedKey = IOSChinaTripsHotelOpsDigitalKeyDetailFragment.SharedKey
        }
      }

      /// IfIncludeDigitalKey.Key
      ///
      /// Parent Type: `CommerceOrderItemProductHotelOpsKey`
      public struct Key: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductHotelOpsKey }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaTripsCommerceOrderItemProductHotelOpsKeyFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeDigitalKey.Key.self,
          IOSChinaTripsCommerceOrderItemProductHotelOpsKeyFragment.self
        ] }

        /// Guest device id
        public var guestDeviceId: String? { __data["guestDeviceId"] }
        /// When the reservation begins
        public var arrivalDate: TripsUXLGraph.Date { __data["arrivalDate"] }
        /// Number used to look up a reservation
        public var confirmationNumber: TripsUXLGraph.ID { __data["confirmationNumber"] }
        /// Unique code assigned to the property
        public var propertyCode: String { __data["propertyCode"] }
        /// Source from where the information is provided
        public var source: GraphQLEnum<TripsUXLGraph.HotelOpsSourceChannel> { __data["source"] }
        /// Encoded/Encrypted token that represents a valid user. Will be sent to backend as x-requested-by header
        public var stayRequestedBy: String? { __data["stayRequestedBy"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsCommerceOrderItemProductHotelOpsKeyFragment: IOSChinaTripsCommerceOrderItemProductHotelOpsKeyFragment { _toFragment() }
        }
      }
    }

    /// IfIncludeStay
    ///
    /// Parent Type: `CommerceOrderItemProductHotelOps`
    public struct IfIncludeStay: TripsUXLGraph.InlineFragment {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      public typealias RootEntityType = IOSChinaTripsCommerceOrderItemProductHotelOpsFragment
      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductHotelOps }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("stay", Stay.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.self,
        IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeStay.self
      ] }

      /// Stay (trips) associated with the order
      public var stay: Stay { __data["stay"] }

      /// IfIncludeStay.Stay
      ///
      /// Parent Type: `HotelOpsStayResponse`
      public struct Stay: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.HotelOpsStayResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsHotelOpsStay.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeStay.Stay.self
        ] }

        public var asHotelOpsStay: AsHotelOpsStay? { _asInlineFragment() }

        /// IfIncludeStay.Stay.AsHotelOpsStay
        ///
        /// Parent Type: `HotelOpsStay`
        public struct AsHotelOpsStay: TripsUXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeStay.Stay
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaTripsHotelOpsStayFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeStay.Stay.self,
            IOSChinaTripsCommerceOrderItemProductHotelOpsFragment.IfIncludeStay.Stay.AsHotelOpsStay.self,
            IOSChinaTripsHotelOpsStayFragment.self
          ] }

          public var id: TripsUXLGraph.ID { __data["id"] }
          /// Encoded/Encrypted token that represents a valid non-signed-in user. This is usually retrieved as part of the four factor lookup. Will be sent to backend as x-requested-by header
          public var requestedBy: String? { __data["requestedBy"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaTripsHotelOpsStayFragment: IOSChinaTripsHotelOpsStayFragment { _toFragment() }
          }
        }
      }
    }
  }

}