// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  struct IOSChinaMobileKeyDeviceRegistrationTokenQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaMobileKeyDeviceRegistrationTokenQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaMobileKeyDeviceRegistrationTokenQuery($input: HotelOpsDeviceRegistrationTokenInput!) { hotelOperations { __typename guestServices { __typename deviceRegistrationToken(input: $input) { __typename ... on HotelOpsDeviceRegistrationToken { deviceId count vendorRegistrationTokens { __typename error { __typename ...iOSChinaMobileKeyResponseStatusFragment } expiresAt issuedAt name token } } ... on HotelOpsDeviceRegistrationTokenErrors { errors { __typename ...iOSChinaMobileKeyResponseStatusFragment } } } } } }"#,
        fragments: [IOSChinaMobileKeyResponseStatusFragment.self]
      ))

    public var input: HotelOpsDeviceRegistrationTokenInput

    public init(input: HotelOpsDeviceRegistrationTokenInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: MobileKeyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("hotelOperations", HotelOperations.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMobileKeyDeviceRegistrationTokenQuery.Data.self
      ] }

      /// Namespace for the hotel operations department queries
      public var hotelOperations: HotelOperations { __data["hotelOperations"] }

      public init(
        hotelOperations: HotelOperations
      ) {
        self.init(unsafelyWithData: [
          "__typename": MobileKeyUXLGraph.Objects.Query.typename,
          "hotelOperations": hotelOperations._fieldData,
        ])
      }

      /// HotelOperations
      ///
      /// Parent Type: `HotelOperationsQuery`
      public struct HotelOperations: MobileKeyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.HotelOperationsQuery }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("guestServices", GuestServices.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMobileKeyDeviceRegistrationTokenQuery.Data.HotelOperations.self
        ] }

        /// Namespace for the guest services queries
        public var guestServices: GuestServices { __data["guestServices"] }

        public init(
          guestServices: GuestServices
        ) {
          self.init(unsafelyWithData: [
            "__typename": MobileKeyUXLGraph.Objects.HotelOperationsQuery.typename,
            "guestServices": guestServices._fieldData,
          ])
        }

        /// HotelOperations.GuestServices
        ///
        /// Parent Type: `GuestServicesQuery`
        public struct GuestServices: MobileKeyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.GuestServicesQuery }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("deviceRegistrationToken", DeviceRegistrationToken.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMobileKeyDeviceRegistrationTokenQuery.Data.HotelOperations.GuestServices.self
          ] }

          /// This query retrieves the device registration token from lock vendor.
          public var deviceRegistrationToken: DeviceRegistrationToken { __data["deviceRegistrationToken"] }

          public init(
            deviceRegistrationToken: DeviceRegistrationToken
          ) {
            self.init(unsafelyWithData: [
              "__typename": MobileKeyUXLGraph.Objects.GuestServicesQuery.typename,
              "deviceRegistrationToken": deviceRegistrationToken._fieldData,
            ])
          }

          /// HotelOperations.GuestServices.DeviceRegistrationToken
          ///
          /// Parent Type: `HotelOpsDeviceRegistrationTokenResponse`
          public struct DeviceRegistrationToken: MobileKeyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Unions.HotelOpsDeviceRegistrationTokenResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsHotelOpsDeviceRegistrationToken.self),
              .inlineFragment(AsHotelOpsDeviceRegistrationTokenErrors.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMobileKeyDeviceRegistrationTokenQuery.Data.HotelOperations.GuestServices.DeviceRegistrationToken.self
            ] }

            public var asHotelOpsDeviceRegistrationToken: AsHotelOpsDeviceRegistrationToken? { _asInlineFragment() }
            public var asHotelOpsDeviceRegistrationTokenErrors: AsHotelOpsDeviceRegistrationTokenErrors? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// HotelOperations.GuestServices.DeviceRegistrationToken.AsHotelOpsDeviceRegistrationToken
            ///
            /// Parent Type: `HotelOpsDeviceRegistrationToken`
            public struct AsHotelOpsDeviceRegistrationToken: MobileKeyUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaMobileKeyDeviceRegistrationTokenQuery.Data.HotelOperations.GuestServices.DeviceRegistrationToken
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.HotelOpsDeviceRegistrationToken }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("deviceId", MobileKeyUXLGraph.ID?.self),
                .field("count", Int?.self),
                .field("vendorRegistrationTokens", [VendorRegistrationToken]?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaMobileKeyDeviceRegistrationTokenQuery.Data.HotelOperations.GuestServices.DeviceRegistrationToken.self,
                IOSChinaMobileKeyDeviceRegistrationTokenQuery.Data.HotelOperations.GuestServices.DeviceRegistrationToken.AsHotelOpsDeviceRegistrationToken.self
              ] }

              /// The unique identifier of the device.
              public var deviceId: MobileKeyUXLGraph.ID? { __data["deviceId"] }
              /// Guest Stay Information
              public var count: Int? { __data["count"] }
              /// List of Lock Vendors associated with the code
              public var vendorRegistrationTokens: [VendorRegistrationToken]? { __data["vendorRegistrationTokens"] }

              public init(
                deviceId: MobileKeyUXLGraph.ID? = nil,
                count: Int? = nil,
                vendorRegistrationTokens: [VendorRegistrationToken]? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": MobileKeyUXLGraph.Objects.HotelOpsDeviceRegistrationToken.typename,
                  "deviceId": deviceId,
                  "count": count,
                  "vendorRegistrationTokens": vendorRegistrationTokens._fieldData,
                ])
              }

              /// HotelOperations.GuestServices.DeviceRegistrationToken.AsHotelOpsDeviceRegistrationToken.VendorRegistrationToken
              ///
              /// Parent Type: `HotelOpsVendorRegistrationToken`
              public struct VendorRegistrationToken: MobileKeyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.HotelOpsVendorRegistrationToken }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("error", Error_SelectionSet?.self),
                  .field("expiresAt", MobileKeyUXLGraph.DateTime?.self),
                  .field("issuedAt", MobileKeyUXLGraph.DateTime?.self),
                  .field("name", String?.self),
                  .field("token", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaMobileKeyDeviceRegistrationTokenQuery.Data.HotelOperations.GuestServices.DeviceRegistrationToken.AsHotelOpsDeviceRegistrationToken.VendorRegistrationToken.self
                ] }

                /// It contains errors encountered during token generation
                public var error: Error_SelectionSet? { __data["error"] }
                /// The date and time when the registration token will expire.
                public var expiresAt: MobileKeyUXLGraph.DateTime? { __data["expiresAt"] }
                /// The date and time when the registration token was issued.
                public var issuedAt: MobileKeyUXLGraph.DateTime? { __data["issuedAt"] }
                /// The name of the vendor
                public var name: String? { __data["name"] }
                /// The registration token generated for the device.
                public var token: String? { __data["token"] }

                public init(
                  error: Error_SelectionSet? = nil,
                  expiresAt: MobileKeyUXLGraph.DateTime? = nil,
                  issuedAt: MobileKeyUXLGraph.DateTime? = nil,
                  name: String? = nil,
                  token: String? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": MobileKeyUXLGraph.Objects.HotelOpsVendorRegistrationToken.typename,
                    "error": error._fieldData,
                    "expiresAt": expiresAt,
                    "issuedAt": issuedAt,
                    "name": name,
                    "token": token,
                  ])
                }

                /// HotelOperations.GuestServices.DeviceRegistrationToken.AsHotelOpsDeviceRegistrationToken.VendorRegistrationToken.Error_SelectionSet
                ///
                /// Parent Type: `ResponseError`
                public struct Error_SelectionSet: MobileKeyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.ResponseError }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .fragment(IOSChinaMobileKeyResponseStatusFragment.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaMobileKeyDeviceRegistrationTokenQuery.Data.HotelOperations.GuestServices.DeviceRegistrationToken.AsHotelOpsDeviceRegistrationToken.VendorRegistrationToken.Error_SelectionSet.self,
                    IOSChinaMobileKeyResponseStatusFragment.self
                  ] }

                  /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
                  public var code: String { __data["code"] }
                  /// httpStatus code like 422
                  public var httpStatus: Int? { __data["httpStatus"] }

                  public struct Fragments: FragmentContainer {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    public var iOSChinaMobileKeyResponseStatusFragment: IOSChinaMobileKeyResponseStatusFragment { _toFragment() }
                  }

                  public init(
                    code: String,
                    httpStatus: Int? = nil
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": MobileKeyUXLGraph.Objects.ResponseError.typename,
                      "code": code,
                      "httpStatus": httpStatus,
                    ])
                  }
                }
              }
            }

            /// HotelOperations.GuestServices.DeviceRegistrationToken.AsHotelOpsDeviceRegistrationTokenErrors
            ///
            /// Parent Type: `HotelOpsDeviceRegistrationTokenErrors`
            public struct AsHotelOpsDeviceRegistrationTokenErrors: MobileKeyUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaMobileKeyDeviceRegistrationTokenQuery.Data.HotelOperations.GuestServices.DeviceRegistrationToken
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.HotelOpsDeviceRegistrationTokenErrors }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("errors", [Error_SelectionSet].self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaMobileKeyDeviceRegistrationTokenQuery.Data.HotelOperations.GuestServices.DeviceRegistrationToken.self,
                IOSChinaMobileKeyDeviceRegistrationTokenQuery.Data.HotelOperations.GuestServices.DeviceRegistrationToken.AsHotelOpsDeviceRegistrationTokenErrors.self
              ] }

              public var errors: [Error_SelectionSet] { __data["errors"] }

              public init(
                errors: [Error_SelectionSet]
              ) {
                self.init(unsafelyWithData: [
                  "__typename": MobileKeyUXLGraph.Objects.HotelOpsDeviceRegistrationTokenErrors.typename,
                  "errors": errors._fieldData,
                ])
              }

              /// HotelOperations.GuestServices.DeviceRegistrationToken.AsHotelOpsDeviceRegistrationTokenErrors.Error_SelectionSet
              ///
              /// Parent Type: `ResponseError`
              public struct Error_SelectionSet: MobileKeyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.ResponseError }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .fragment(IOSChinaMobileKeyResponseStatusFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaMobileKeyDeviceRegistrationTokenQuery.Data.HotelOperations.GuestServices.DeviceRegistrationToken.AsHotelOpsDeviceRegistrationTokenErrors.Error_SelectionSet.self,
                  IOSChinaMobileKeyResponseStatusFragment.self
                ] }

                /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
                public var code: String { __data["code"] }
                /// httpStatus code like 422
                public var httpStatus: Int? { __data["httpStatus"] }

                public struct Fragments: FragmentContainer {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public var iOSChinaMobileKeyResponseStatusFragment: IOSChinaMobileKeyResponseStatusFragment { _toFragment() }
                }

                public init(
                  code: String,
                  httpStatus: Int? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": MobileKeyUXLGraph.Objects.ResponseError.typename,
                    "code": code,
                    "httpStatus": httpStatus,
                  ])
                }
              }
            }
          }
        }
      }
    }
  }

}