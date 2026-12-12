// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  struct IOSChinaMobileKeyCreateMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMobileKeyCreateMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMobileKeyCreateMutation($input: HotelOpsCreateDigitalKeyInput!) { hotelOperations { __typename guestServices { __typename createDigitalKey(input: $input) { __typename ...iOSChinaMobileKeyResponseStatusFragment ... on HotelOpsCreateDigitalKeyErrors { digitalKeyErrors: errors { __typename ...iOSChinaMobileKeyResponseStatusFragment } } } } } }"#,
        fragments: [IOSChinaMobileKeyResponseStatusFragment.self]
      ))

    public var input: HotelOpsCreateDigitalKeyInput

    public init(input: HotelOpsCreateDigitalKeyInput) {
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
        IOSChinaMobileKeyCreateMutation.Data.self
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
          IOSChinaMobileKeyCreateMutation.Data.HotelOperations.self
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
            .field("createDigitalKey", CreateDigitalKey.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMobileKeyCreateMutation.Data.HotelOperations.GuestServices.self
          ] }

          /// This mutation initiates in-stay digital key for the guest during their stay
          public var createDigitalKey: CreateDigitalKey { __data["createDigitalKey"] }

          public init(
            createDigitalKey: CreateDigitalKey
          ) {
            self.init(unsafelyWithData: [
              "__typename": MobileKeyUXLGraph.Objects.GuestServicesMutation.typename,
              "createDigitalKey": createDigitalKey._fieldData,
            ])
          }

          /// HotelOperations.GuestServices.CreateDigitalKey
          ///
          /// Parent Type: `HotelOpsCreateDigitalKeyResponse`
          public struct CreateDigitalKey: MobileKeyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Unions.HotelOpsCreateDigitalKeyResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsResponseStatus.self),
              .inlineFragment(AsHotelOpsCreateDigitalKeyErrors.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMobileKeyCreateMutation.Data.HotelOperations.GuestServices.CreateDigitalKey.self
            ] }

            public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }
            public var asHotelOpsCreateDigitalKeyErrors: AsHotelOpsCreateDigitalKeyErrors? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// HotelOperations.GuestServices.CreateDigitalKey.AsResponseStatus
            ///
            /// Parent Type: `ResponseStatus`
            public struct AsResponseStatus: MobileKeyUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaMobileKeyCreateMutation.Data.HotelOperations.GuestServices.CreateDigitalKey
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Interfaces.ResponseStatus }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .fragment(IOSChinaMobileKeyResponseStatusFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaMobileKeyCreateMutation.Data.HotelOperations.GuestServices.CreateDigitalKey.self,
                IOSChinaMobileKeyCreateMutation.Data.HotelOperations.GuestServices.CreateDigitalKey.AsResponseStatus.self,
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
                __typename: String,
                code: String,
                httpStatus: Int? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": __typename,
                  "code": code,
                  "httpStatus": httpStatus,
                ])
              }
            }

            /// HotelOperations.GuestServices.CreateDigitalKey.AsHotelOpsCreateDigitalKeyErrors
            ///
            /// Parent Type: `HotelOpsCreateDigitalKeyErrors`
            public struct AsHotelOpsCreateDigitalKeyErrors: MobileKeyUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaMobileKeyCreateMutation.Data.HotelOperations.GuestServices.CreateDigitalKey
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.HotelOpsCreateDigitalKeyErrors }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("errors", alias: "digitalKeyErrors", [DigitalKeyError].self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaMobileKeyCreateMutation.Data.HotelOperations.GuestServices.CreateDigitalKey.self,
                IOSChinaMobileKeyCreateMutation.Data.HotelOperations.GuestServices.CreateDigitalKey.AsHotelOpsCreateDigitalKeyErrors.self
              ] }

              public var digitalKeyErrors: [DigitalKeyError] { __data["digitalKeyErrors"] }

              public init(
                digitalKeyErrors: [DigitalKeyError]
              ) {
                self.init(unsafelyWithData: [
                  "__typename": MobileKeyUXLGraph.Objects.HotelOpsCreateDigitalKeyErrors.typename,
                  "digitalKeyErrors": digitalKeyErrors._fieldData,
                ])
              }

              /// HotelOperations.GuestServices.CreateDigitalKey.AsHotelOpsCreateDigitalKeyErrors.DigitalKeyError
              ///
              /// Parent Type: `ResponseError`
              public struct DigitalKeyError: MobileKeyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.ResponseError }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .fragment(IOSChinaMobileKeyResponseStatusFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaMobileKeyCreateMutation.Data.HotelOperations.GuestServices.CreateDigitalKey.AsHotelOpsCreateDigitalKeyErrors.DigitalKeyError.self,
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