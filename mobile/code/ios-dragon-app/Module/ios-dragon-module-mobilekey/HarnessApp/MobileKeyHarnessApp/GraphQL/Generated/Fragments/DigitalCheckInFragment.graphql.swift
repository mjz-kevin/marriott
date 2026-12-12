// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension HarnessAppGraph {
  struct DigitalCheckInFragment: HarnessAppGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment DigitalCheckInFragment on HotelOpsCreateDigitalCheckIn { __typename key { __typename guestDeviceId arrivalDate confirmationNumber propertyCode source stayRequestedBy } stay { __typename ...StayFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsCreateDigitalCheckIn }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("key", Key.self),
      .field("stay", Stay.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      DigitalCheckInFragment.self
    ] }

    /// Composite key for the hotel stay
    public var key: Key { __data["key"] }
    /// Stay (trips) associated with the order
    public var stay: Stay { __data["stay"] }

    public init(
      key: Key,
      stay: Stay
    ) {
      self.init(unsafelyWithData: [
        "__typename": HarnessAppGraph.Objects.HotelOpsCreateDigitalCheckIn.typename,
        "key": key._fieldData,
        "stay": stay._fieldData,
      ])
    }

    /// Key
    ///
    /// Parent Type: `CommerceOrderItemProductHotelOpsKey`
    public struct Key: HarnessAppGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.CommerceOrderItemProductHotelOpsKey }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("guestDeviceId", String?.self),
        .field("arrivalDate", HarnessAppGraph.Date.self),
        .field("confirmationNumber", HarnessAppGraph.ID.self),
        .field("propertyCode", String.self),
        .field("source", GraphQLEnum<HarnessAppGraph.HotelOpsSourceChannel>.self),
        .field("stayRequestedBy", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        DigitalCheckInFragment.Key.self
      ] }

      /// Guest device id
      public var guestDeviceId: String? { __data["guestDeviceId"] }
      /// When the reservation begins
      public var arrivalDate: HarnessAppGraph.Date { __data["arrivalDate"] }
      /// Number used to look up a reservation
      public var confirmationNumber: HarnessAppGraph.ID { __data["confirmationNumber"] }
      /// Unique code assigned to the property
      public var propertyCode: String { __data["propertyCode"] }
      /// Source from where the information is provided
      public var source: GraphQLEnum<HarnessAppGraph.HotelOpsSourceChannel> { __data["source"] }
      /// Encoded/Encrypted token that represents a valid user. Will be sent to backend as x-requested-by header
      public var stayRequestedBy: String? { __data["stayRequestedBy"] }

      public init(
        guestDeviceId: String? = nil,
        arrivalDate: HarnessAppGraph.Date,
        confirmationNumber: HarnessAppGraph.ID,
        propertyCode: String,
        source: GraphQLEnum<HarnessAppGraph.HotelOpsSourceChannel>,
        stayRequestedBy: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": HarnessAppGraph.Objects.CommerceOrderItemProductHotelOpsKey.typename,
          "guestDeviceId": guestDeviceId,
          "arrivalDate": arrivalDate,
          "confirmationNumber": confirmationNumber,
          "propertyCode": propertyCode,
          "source": source,
          "stayRequestedBy": stayRequestedBy,
        ])
      }
    }

    /// Stay
    ///
    /// Parent Type: `HotelOpsStayResponse`
    public struct Stay: HarnessAppGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Unions.HotelOpsStayResponse }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsHotelOpsStay.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        DigitalCheckInFragment.Stay.self
      ] }

      public var asHotelOpsStay: AsHotelOpsStay? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// Stay.AsHotelOpsStay
      ///
      /// Parent Type: `HotelOpsStay`
      public struct AsHotelOpsStay: HarnessAppGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = DigitalCheckInFragment.Stay
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsStay }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(StayFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          DigitalCheckInFragment.Stay.self,
          DigitalCheckInFragment.Stay.AsHotelOpsStay.self,
          StayFragment.self
        ] }

        public var id: HarnessAppGraph.ID { __data["id"] }
        /// Digital key requested information for the current guest stay
        public var digitalKeyInfo: DigitalKeyInfo? { __data["digitalKeyInfo"] }
        /// Information about the rooms assigned to the guest for the stay
        public var digitalRooms: [DigitalRoom?]? { __data["digitalRooms"] }
        /// Digital device used by guest for the current stay
        public var digitalGuestServiceDevice: DigitalGuestServiceDevice? { __data["digitalGuestServiceDevice"] }
        /// Encoded/Encrypted token that represents a valid non-signed-in user. This is usually retrieved as part of the four factor lookup. Will be sent to backend as x-requested-by header
        public var requestedBy: String? { __data["requestedBy"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var stayFragment: StayFragment { _toFragment() }
        }

        public init(
          id: HarnessAppGraph.ID,
          digitalKeyInfo: DigitalKeyInfo? = nil,
          digitalRooms: [DigitalRoom?]? = nil,
          digitalGuestServiceDevice: DigitalGuestServiceDevice? = nil,
          requestedBy: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": HarnessAppGraph.Objects.HotelOpsStay.typename,
            "id": id,
            "digitalKeyInfo": digitalKeyInfo._fieldData,
            "digitalRooms": digitalRooms._fieldData,
            "digitalGuestServiceDevice": digitalGuestServiceDevice._fieldData,
            "requestedBy": requestedBy,
          ])
        }

        public typealias DigitalKeyInfo = StayFragment.DigitalKeyInfo

        public typealias DigitalRoom = StayFragment.DigitalRoom

        public typealias DigitalGuestServiceDevice = StayFragment.DigitalGuestServiceDevice
      }
    }
  }

}