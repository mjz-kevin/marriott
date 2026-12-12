// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension HarnessAppGraph {
  struct StayFragment: HarnessAppGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment StayFragment on HotelOpsStay { __typename id digitalKeyInfo { __typename keyStatus vendor version } digitalRooms { __typename roomNumber isPrimary friendlyRoom directionsToElevatorsFromFrontEntrance } digitalGuestServiceDevice { __typename app { __typename appName appVersion status } deviceDetail { __typename deviceOperatingSystem deviceOsVersion deviceType } guestDeviceId } requestedBy }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsStay }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", HarnessAppGraph.ID.self),
      .field("digitalKeyInfo", DigitalKeyInfo?.self),
      .field("digitalRooms", [DigitalRoom?]?.self),
      .field("digitalGuestServiceDevice", DigitalGuestServiceDevice?.self),
      .field("requestedBy", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// DigitalKeyInfo
    ///
    /// Parent Type: `HotelOpsDigitalKeyInfo`
    public struct DigitalKeyInfo: HarnessAppGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsDigitalKeyInfo }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("keyStatus", GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyInfoStatus>?.self),
        .field("vendor", GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyVendorType>?.self),
        .field("version", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        StayFragment.DigitalKeyInfo.self
      ] }

      /// Information used to track the status of a digital key
      public var keyStatus: GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyInfoStatus>? { __data["keyStatus"] }
      /// Digital key vendor fulfilled the request
      public var vendor: GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyVendorType>? { __data["vendor"] }
      /// Version of the digital key
      public var version: String? { __data["version"] }

      public init(
        keyStatus: GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyInfoStatus>? = nil,
        vendor: GraphQLEnum<HarnessAppGraph.HotelOpsDigitalKeyVendorType>? = nil,
        version: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": HarnessAppGraph.Objects.HotelOpsDigitalKeyInfo.typename,
          "keyStatus": keyStatus,
          "vendor": vendor,
          "version": version,
        ])
      }
    }

    /// DigitalRoom
    ///
    /// Parent Type: `HotelOpsDigitalRoom`
    public struct DigitalRoom: HarnessAppGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsDigitalRoom }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("roomNumber", String?.self),
        .field("isPrimary", Bool?.self),
        .field("friendlyRoom", String?.self),
        .field("directionsToElevatorsFromFrontEntrance", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        StayFragment.DigitalRoom.self
      ] }

      /// Room number assigned for the stay
      public var roomNumber: String? { __data["roomNumber"] }
      /// Indicator to determine the room is assigned to primary guest
      public var isPrimary: Bool? { __data["isPrimary"] }
      /// Friendly room name for the room assigned
      public var friendlyRoom: String? { __data["friendlyRoom"] }
      /// Directions to elevator from front entrance of the property
      public var directionsToElevatorsFromFrontEntrance: String? { __data["directionsToElevatorsFromFrontEntrance"] }

      public init(
        roomNumber: String? = nil,
        isPrimary: Bool? = nil,
        friendlyRoom: String? = nil,
        directionsToElevatorsFromFrontEntrance: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": HarnessAppGraph.Objects.HotelOpsDigitalRoom.typename,
          "roomNumber": roomNumber,
          "isPrimary": isPrimary,
          "friendlyRoom": friendlyRoom,
          "directionsToElevatorsFromFrontEntrance": directionsToElevatorsFromFrontEntrance,
        ])
      }
    }

    /// DigitalGuestServiceDevice
    ///
    /// Parent Type: `HotelOpsDigitalGuestServiceDevice`
    public struct DigitalGuestServiceDevice: HarnessAppGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsDigitalGuestServiceDevice }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("app", App?.self),
        .field("deviceDetail", DeviceDetail?.self),
        .field("guestDeviceId", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        StayFragment.DigitalGuestServiceDevice.self
      ] }

      /// Bonvoy app details installed on the guest device
      public var app: App? { __data["app"] }
      /// Guest Device details
      public var deviceDetail: DeviceDetail? { __data["deviceDetail"] }
      /// Unique id of the guest device
      public var guestDeviceId: String? { __data["guestDeviceId"] }

      public init(
        app: App? = nil,
        deviceDetail: DeviceDetail? = nil,
        guestDeviceId: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": HarnessAppGraph.Objects.HotelOpsDigitalGuestServiceDevice.typename,
          "app": app._fieldData,
          "deviceDetail": deviceDetail._fieldData,
          "guestDeviceId": guestDeviceId,
        ])
      }

      /// DigitalGuestServiceDevice.App
      ///
      /// Parent Type: `HotelOpsApplication`
      public struct App: HarnessAppGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsApplication }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("appName", String?.self),
          .field("appVersion", String?.self),
          .field("status", GraphQLEnum<HarnessAppGraph.HotelOpsApplicationStatus>?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          StayFragment.DigitalGuestServiceDevice.App.self
        ] }

        /// Bonvoy app name
        public var appName: String? { __data["appName"] }
        /// Bonvoy app version
        public var appVersion: String? { __data["appVersion"] }
        /// Bonvoy app status whether it is active or inactive
        public var status: GraphQLEnum<HarnessAppGraph.HotelOpsApplicationStatus>? { __data["status"] }

        public init(
          appName: String? = nil,
          appVersion: String? = nil,
          status: GraphQLEnum<HarnessAppGraph.HotelOpsApplicationStatus>? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": HarnessAppGraph.Objects.HotelOpsApplication.typename,
            "appName": appName,
            "appVersion": appVersion,
            "status": status,
          ])
        }
      }

      /// DigitalGuestServiceDevice.DeviceDetail
      ///
      /// Parent Type: `HotelOpsDigitalGuestServiceDeviceDetail`
      public struct DeviceDetail: HarnessAppGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsDigitalGuestServiceDeviceDetail }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("deviceOperatingSystem", GraphQLEnum<HarnessAppGraph.HotelOpsDeviceOsType>?.self),
          .field("deviceOsVersion", String?.self),
          .field("deviceType", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          StayFragment.DigitalGuestServiceDevice.DeviceDetail.self
        ] }

        /// Device operating system
        public var deviceOperatingSystem: GraphQLEnum<HarnessAppGraph.HotelOpsDeviceOsType>? { __data["deviceOperatingSystem"] }
        /// Device operating system version
        public var deviceOsVersion: String? { __data["deviceOsVersion"] }
        /// Device type
        public var deviceType: String? { __data["deviceType"] }

        public init(
          deviceOperatingSystem: GraphQLEnum<HarnessAppGraph.HotelOpsDeviceOsType>? = nil,
          deviceOsVersion: String? = nil,
          deviceType: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": HarnessAppGraph.Objects.HotelOpsDigitalGuestServiceDeviceDetail.typename,
            "deviceOperatingSystem": deviceOperatingSystem,
            "deviceOsVersion": deviceOsVersion,
            "deviceType": deviceType,
          ])
        }
      }
    }
  }

}