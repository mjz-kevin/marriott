// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCreateDigitalCheckOutMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaTripsCreateDigitalCheckOutMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaTripsCreateDigitalCheckOutMutation($hotelOpsInput: HotelOpsCreateDigitalCheckOutInput!, $includeCheckIn: Boolean! = true, $includeCheckOut: Boolean! = true, $includeCurrency: Boolean! = true, $includeDigitalKey: Boolean! = true, $includeDigitalRoom: Boolean! = true, $includeEligibilityInfo: Boolean! = true, $includeHousekeeping: Boolean! = true, $includeParking: Boolean! = true, $includeServices: Boolean! = true, $includeStayStatus: Boolean! = true) { hotelOperations { __typename guestServices { __typename createDigitalCheckOut(input: $hotelOpsInput) { __typename ... on HotelOpsCreateDigitalCheckOut { key { __typename guestDeviceId arrivalDate confirmationNumber propertyCode source stayRequestedBy } stay { __typename ... on HotelOpsStay { ...iOSChinaTripsHotelOpsStayFragment } } } ... on HotelOpsCreateDigitalCheckOutResponseErrors { errors { __typename ... on ResponseError { ...iOSChinaTripsResponseStatusFragment } } } } } } }"#,
        fragments: [IOSChinaTripsHotelOpsActiveStayServiceRequestFragment.self, IOSChinaTripsHotelOpsCheckInFragment.self, IOSChinaTripsHotelOpsCheckOutFragment.self, IOSChinaTripsHotelOpsCurrencyOptionFragment.self, IOSChinaTripsHotelOpsDigitalKeyInfoFragment.self, IOSChinaTripsHotelOpsDigitalRoomFragment.self, IOSChinaTripsHotelOpsEligibilityInfoFragment.self, IOSChinaTripsHotelOpsHouseKeepingFragment.self, IOSChinaTripsHotelOpsParkingOptionFragment.self, IOSChinaTripsHotelOpsServiceFragment.self, IOSChinaTripsHotelOpsStayCheckInFragment.self, IOSChinaTripsHotelOpsStayCheckOutFragment.self, IOSChinaTripsHotelOpsStayCurrencyFragment.self, IOSChinaTripsHotelOpsStayDigitalKeyFragment.self, IOSChinaTripsHotelOpsStayDigitalRoomFragment.self, IOSChinaTripsHotelOpsStayEligibilityInfoFragment.self, IOSChinaTripsHotelOpsStayFragment.self, IOSChinaTripsHotelOpsStayGuestServicesFragment.self, IOSChinaTripsHotelOpsStayHousekeepingFragment.self, IOSChinaTripsHotelOpsStayParkingFragment.self, IOSChinaTripsHotelOpsStayStatusFragment.self, IOSChinaTripsResponseStatusErrorFragment.self, IOSChinaTripsResponseStatusFragment.self, IOSChinaTripsResponseStatusWarningFragment.self]
      ))

    public var hotelOpsInput: HotelOpsCreateDigitalCheckOutInput
    public var includeCheckIn: Bool
    public var includeCheckOut: Bool
    public var includeCurrency: Bool
    public var includeDigitalKey: Bool
    public var includeDigitalRoom: Bool
    public var includeEligibilityInfo: Bool
    public var includeHousekeeping: Bool
    public var includeParking: Bool
    public var includeServices: Bool
    public var includeStayStatus: Bool

    public init(
      hotelOpsInput: HotelOpsCreateDigitalCheckOutInput,
      includeCheckIn: Bool = true,
      includeCheckOut: Bool = true,
      includeCurrency: Bool = true,
      includeDigitalKey: Bool = true,
      includeDigitalRoom: Bool = true,
      includeEligibilityInfo: Bool = true,
      includeHousekeeping: Bool = true,
      includeParking: Bool = true,
      includeServices: Bool = true,
      includeStayStatus: Bool = true
    ) {
      self.hotelOpsInput = hotelOpsInput
      self.includeCheckIn = includeCheckIn
      self.includeCheckOut = includeCheckOut
      self.includeCurrency = includeCurrency
      self.includeDigitalKey = includeDigitalKey
      self.includeDigitalRoom = includeDigitalRoom
      self.includeEligibilityInfo = includeEligibilityInfo
      self.includeHousekeeping = includeHousekeeping
      self.includeParking = includeParking
      self.includeServices = includeServices
      self.includeStayStatus = includeStayStatus
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "hotelOpsInput": hotelOpsInput,
      "includeCheckIn": includeCheckIn,
      "includeCheckOut": includeCheckOut,
      "includeCurrency": includeCurrency,
      "includeDigitalKey": includeDigitalKey,
      "includeDigitalRoom": includeDigitalRoom,
      "includeEligibilityInfo": includeEligibilityInfo,
      "includeHousekeeping": includeHousekeeping,
      "includeParking": includeParking,
      "includeServices": includeServices,
      "includeStayStatus": includeStayStatus
    ] }

    public struct Data: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("hotelOperations", HotelOperations.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCreateDigitalCheckOutMutation.Data.self
      ] }

      /// Namespace for the hotel operations department queries
      public var hotelOperations: HotelOperations { __data["hotelOperations"] }

      /// HotelOperations
      ///
      /// Parent Type: `HotelOperationsMutation`
      public struct HotelOperations: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOperationsMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("guestServices", GuestServices.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.self
        ] }

        /// Namespace for the guest services queries
        public var guestServices: GuestServices { __data["guestServices"] }

        /// HotelOperations.GuestServices
        ///
        /// Parent Type: `GuestServicesMutation`
        public struct GuestServices: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.GuestServicesMutation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("createDigitalCheckOut", CreateDigitalCheckOut.self, arguments: ["input": .variable("hotelOpsInput")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.self
          ] }

          /// Mutation operation to request digital check-out
          public var createDigitalCheckOut: CreateDigitalCheckOut { __data["createDigitalCheckOut"] }

          /// HotelOperations.GuestServices.CreateDigitalCheckOut
          ///
          /// Parent Type: `HotelOpsCreateDigitalCheckOutResponse`
          public struct CreateDigitalCheckOut: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.HotelOpsCreateDigitalCheckOutResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsHotelOpsCreateDigitalCheckOut.self),
              .inlineFragment(AsHotelOpsCreateDigitalCheckOutResponseErrors.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.self
            ] }

            public var asHotelOpsCreateDigitalCheckOut: AsHotelOpsCreateDigitalCheckOut? { _asInlineFragment() }
            public var asHotelOpsCreateDigitalCheckOutResponseErrors: AsHotelOpsCreateDigitalCheckOutResponseErrors? { _asInlineFragment() }

            /// HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOut
            ///
            /// Parent Type: `HotelOpsCreateDigitalCheckOut`
            public struct AsHotelOpsCreateDigitalCheckOut: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCreateDigitalCheckOut }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("key", Key.self),
                .field("stay", Stay.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.self,
                IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOut.self
              ] }

              /// Composite key for the hotel stay
              public var key: Key { __data["key"] }
              /// Stay (trips) associated with the order
              public var stay: Stay { __data["stay"] }

              /// HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOut.Key
              ///
              /// Parent Type: `CommerceOrderItemProductHotelOpsKey`
              public struct Key: TripsUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderItemProductHotelOpsKey }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("guestDeviceId", String?.self),
                  .field("arrivalDate", TripsUXLGraph.Date.self),
                  .field("confirmationNumber", TripsUXLGraph.ID.self),
                  .field("propertyCode", String.self),
                  .field("source", GraphQLEnum<TripsUXLGraph.HotelOpsSourceChannel>.self),
                  .field("stayRequestedBy", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOut.Key.self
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
              }

              /// HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOut.Stay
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
                  IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOut.Stay.self
                ] }

                public var asHotelOpsStay: AsHotelOpsStay? { _asInlineFragment() }

                /// HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOut.Stay.AsHotelOpsStay
                ///
                /// Parent Type: `HotelOpsStay`
                public struct AsHotelOpsStay: TripsUXLGraph.InlineFragment {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public typealias RootEntityType = IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOut.Stay
                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsStay }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .fragment(IOSChinaTripsHotelOpsStayFragment.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOut.Stay.self,
                    IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOut.Stay.AsHotelOpsStay.self,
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

            /// HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOutResponseErrors
            ///
            /// Parent Type: `HotelOpsCreateDigitalCheckOutResponseErrors`
            public struct AsHotelOpsCreateDigitalCheckOutResponseErrors: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCreateDigitalCheckOutResponseErrors }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("errors", [Error_SelectionSet].self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.self,
                IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOutResponseErrors.self
              ] }

              public var errors: [Error_SelectionSet] { __data["errors"] }

              /// HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOutResponseErrors.Error_SelectionSet
              ///
              /// Parent Type: `HotelOpsCreateDigitalCheckOutResponseError`
              public struct Error_SelectionSet: TripsUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.HotelOpsCreateDigitalCheckOutResponseError }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .inlineFragment(AsResponseError.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOutResponseErrors.Error_SelectionSet.self
                ] }

                public var asResponseError: AsResponseError? { _asInlineFragment() }

                /// HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOutResponseErrors.Error_SelectionSet.AsResponseError
                ///
                /// Parent Type: `ResponseError`
                public struct AsResponseError: TripsUXLGraph.InlineFragment {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public typealias RootEntityType = IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOutResponseErrors.Error_SelectionSet
                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ResponseError }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .fragment(IOSChinaTripsResponseStatusFragment.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOutResponseErrors.Error_SelectionSet.self,
                    IOSChinaTripsCreateDigitalCheckOutMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckOut.AsHotelOpsCreateDigitalCheckOutResponseErrors.Error_SelectionSet.AsResponseError.self,
                    IOSChinaTripsResponseStatusFragment.self
                  ] }

                  /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
                  public var code: String { __data["code"] }
                  /// Errors from MGP domain services
                  public var errors: [Error_SelectionSet]? { __data["errors"] }
                  /// httpStatus code like 422
                  public var httpStatus: Int? { __data["httpStatus"] }
                  /// DTT warnings
                  public var warnings: [Warning]? { __data["warnings"] }

                  public struct Fragments: FragmentContainer {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    public var iOSChinaTripsResponseStatusFragment: IOSChinaTripsResponseStatusFragment { _toFragment() }
                  }

                  public typealias Error_SelectionSet = IOSChinaTripsResponseStatusFragment.Error_SelectionSet

                  public typealias Warning = IOSChinaTripsResponseStatusFragment.Warning
                }
              }
            }
          }
        }
      }
    }
  }

}