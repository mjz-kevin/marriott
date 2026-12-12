// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  struct IOSChinaMobileKeyConfirmDeviceRegistrationMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMobileKeyConfirmDeviceRegistrationMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMobileKeyConfirmDeviceRegistrationMutation($input: HotelOpsConfirmDeviceRegistrationInput!) { hotelOperations { __typename guestServices { __typename confirmDeviceRegistration(input: $input) { __typename ... on HotelOpsConfirmDeviceRegistration { isDeviceRegistered } ... on HotelOpsConfirmDeviceRegistrationErrors { errors { __typename ...iOSChinaMobileKeyResponseStatusFragment } } } } } }"#,
        fragments: [IOSChinaMobileKeyResponseStatusFragment.self]
      ))

    public var input: HotelOpsConfirmDeviceRegistrationInput

    public init(input: HotelOpsConfirmDeviceRegistrationInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: MobileKeyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("hotelOperations", HotelOperations.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMobileKeyConfirmDeviceRegistrationMutation.Data.self
      ] }

      /// Namespace for the hotel operations department queries
      public var hotelOperations: HotelOperations { __data["hotelOperations"] }

      public init(
        hotelOperations: HotelOperations
      ) {
        self.init(unsafelyWithData: [
          "__typename": MobileKeyUXLGraph.Objects.Mutation.typename,
          "hotelOperations": hotelOperations._fieldData,
        ])
      }

      /// HotelOperations
      ///
      /// Parent Type: `HotelOperationsMutation`
      public struct HotelOperations: MobileKeyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.HotelOperationsMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("guestServices", GuestServices.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMobileKeyConfirmDeviceRegistrationMutation.Data.HotelOperations.self
        ] }

        /// Namespace for the guest services queries
        public var guestServices: GuestServices { __data["guestServices"] }

        public init(
          guestServices: GuestServices
        ) {
          self.init(unsafelyWithData: [
            "__typename": MobileKeyUXLGraph.Objects.HotelOperationsMutation.typename,
            "guestServices": guestServices._fieldData,
          ])
        }

        /// HotelOperations.GuestServices
        ///
        /// Parent Type: `GuestServicesMutation`
        public struct GuestServices: MobileKeyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.GuestServicesMutation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("confirmDeviceRegistration", ConfirmDeviceRegistration.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMobileKeyConfirmDeviceRegistrationMutation.Data.HotelOperations.GuestServices.self
          ] }

          /// This mutation confirms the registration of a device.
          public var confirmDeviceRegistration: ConfirmDeviceRegistration { __data["confirmDeviceRegistration"] }

          public init(
            confirmDeviceRegistration: ConfirmDeviceRegistration
          ) {
            self.init(unsafelyWithData: [
              "__typename": MobileKeyUXLGraph.Objects.GuestServicesMutation.typename,
              "confirmDeviceRegistration": confirmDeviceRegistration._fieldData,
            ])
          }

          /// HotelOperations.GuestServices.ConfirmDeviceRegistration
          ///
          /// Parent Type: `HotelOpsConfirmDeviceRegistrationResponse`
          public struct ConfirmDeviceRegistration: MobileKeyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Unions.HotelOpsConfirmDeviceRegistrationResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsHotelOpsConfirmDeviceRegistration.self),
              .inlineFragment(AsHotelOpsConfirmDeviceRegistrationErrors.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMobileKeyConfirmDeviceRegistrationMutation.Data.HotelOperations.GuestServices.ConfirmDeviceRegistration.self
            ] }

            public var asHotelOpsConfirmDeviceRegistration: AsHotelOpsConfirmDeviceRegistration? { _asInlineFragment() }
            public var asHotelOpsConfirmDeviceRegistrationErrors: AsHotelOpsConfirmDeviceRegistrationErrors? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// HotelOperations.GuestServices.ConfirmDeviceRegistration.AsHotelOpsConfirmDeviceRegistration
            ///
            /// Parent Type: `HotelOpsConfirmDeviceRegistration`
            public struct AsHotelOpsConfirmDeviceRegistration: MobileKeyUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaMobileKeyConfirmDeviceRegistrationMutation.Data.HotelOperations.GuestServices.ConfirmDeviceRegistration
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.HotelOpsConfirmDeviceRegistration }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("isDeviceRegistered", Bool?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaMobileKeyConfirmDeviceRegistrationMutation.Data.HotelOperations.GuestServices.ConfirmDeviceRegistration.self,
                IOSChinaMobileKeyConfirmDeviceRegistrationMutation.Data.HotelOperations.GuestServices.ConfirmDeviceRegistration.AsHotelOpsConfirmDeviceRegistration.self
              ] }

              /// Indicates whether the device is registered or not with lock vendor
              public var isDeviceRegistered: Bool? { __data["isDeviceRegistered"] }

              public init(
                isDeviceRegistered: Bool? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": MobileKeyUXLGraph.Objects.HotelOpsConfirmDeviceRegistration.typename,
                  "isDeviceRegistered": isDeviceRegistered,
                ])
              }
            }

            /// HotelOperations.GuestServices.ConfirmDeviceRegistration.AsHotelOpsConfirmDeviceRegistrationErrors
            ///
            /// Parent Type: `HotelOpsConfirmDeviceRegistrationErrors`
            public struct AsHotelOpsConfirmDeviceRegistrationErrors: MobileKeyUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaMobileKeyConfirmDeviceRegistrationMutation.Data.HotelOperations.GuestServices.ConfirmDeviceRegistration
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.HotelOpsConfirmDeviceRegistrationErrors }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("errors", [Error_SelectionSet].self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaMobileKeyConfirmDeviceRegistrationMutation.Data.HotelOperations.GuestServices.ConfirmDeviceRegistration.self,
                IOSChinaMobileKeyConfirmDeviceRegistrationMutation.Data.HotelOperations.GuestServices.ConfirmDeviceRegistration.AsHotelOpsConfirmDeviceRegistrationErrors.self
              ] }

              public var errors: [Error_SelectionSet] { __data["errors"] }

              public init(
                errors: [Error_SelectionSet]
              ) {
                self.init(unsafelyWithData: [
                  "__typename": MobileKeyUXLGraph.Objects.HotelOpsConfirmDeviceRegistrationErrors.typename,
                  "errors": errors._fieldData,
                ])
              }

              /// HotelOperations.GuestServices.ConfirmDeviceRegistration.AsHotelOpsConfirmDeviceRegistrationErrors.Error_SelectionSet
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
                  IOSChinaMobileKeyConfirmDeviceRegistrationMutation.Data.HotelOperations.GuestServices.ConfirmDeviceRegistration.AsHotelOpsConfirmDeviceRegistrationErrors.Error_SelectionSet.self,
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