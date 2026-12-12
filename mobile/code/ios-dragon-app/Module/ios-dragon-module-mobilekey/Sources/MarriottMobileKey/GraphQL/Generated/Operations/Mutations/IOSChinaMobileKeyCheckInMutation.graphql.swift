// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  struct IOSChinaMobileKeyCheckInMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMobileKeyCheckInMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMobileKeyCheckInMutation($input: HotelOpsCreateDigitalCheckInInput!) { hotelOperations { __typename guestServices { __typename createDigitalCheckIn(input: $input) { __typename ... on HotelOpsCreateDigitalCheckInResponseErrors { errors { __typename ... on ResponseError { code errors { __typename code message } } } } } } } }"#
      ))

    public var input: HotelOpsCreateDigitalCheckInInput

    public init(input: HotelOpsCreateDigitalCheckInInput) {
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
        IOSChinaMobileKeyCheckInMutation.Data.self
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
          IOSChinaMobileKeyCheckInMutation.Data.HotelOperations.self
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
            .field("createDigitalCheckIn", CreateDigitalCheckIn.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMobileKeyCheckInMutation.Data.HotelOperations.GuestServices.self
          ] }

          /// Mutation operation to request digital check-in
          public var createDigitalCheckIn: CreateDigitalCheckIn { __data["createDigitalCheckIn"] }

          public init(
            createDigitalCheckIn: CreateDigitalCheckIn
          ) {
            self.init(unsafelyWithData: [
              "__typename": MobileKeyUXLGraph.Objects.GuestServicesMutation.typename,
              "createDigitalCheckIn": createDigitalCheckIn._fieldData,
            ])
          }

          /// HotelOperations.GuestServices.CreateDigitalCheckIn
          ///
          /// Parent Type: `HotelOpsCreateDigitalCheckInResponse`
          public struct CreateDigitalCheckIn: MobileKeyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Unions.HotelOpsCreateDigitalCheckInResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsHotelOpsCreateDigitalCheckInResponseErrors.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMobileKeyCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn.self
            ] }

            public var asHotelOpsCreateDigitalCheckInResponseErrors: AsHotelOpsCreateDigitalCheckInResponseErrors? { _asInlineFragment() }

            public init(
              __typename: String
            ) {
              self.init(unsafelyWithData: [
                "__typename": __typename,
              ])
            }

            /// HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckInResponseErrors
            ///
            /// Parent Type: `HotelOpsCreateDigitalCheckInResponseErrors`
            public struct AsHotelOpsCreateDigitalCheckInResponseErrors: MobileKeyUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaMobileKeyCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.HotelOpsCreateDigitalCheckInResponseErrors }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("errors", [Error_SelectionSet].self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaMobileKeyCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn.self,
                IOSChinaMobileKeyCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckInResponseErrors.self
              ] }

              public var errors: [Error_SelectionSet] { __data["errors"] }

              public init(
                errors: [Error_SelectionSet]
              ) {
                self.init(unsafelyWithData: [
                  "__typename": MobileKeyUXLGraph.Objects.HotelOpsCreateDigitalCheckInResponseErrors.typename,
                  "errors": errors._fieldData,
                ])
              }

              /// HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckInResponseErrors.Error_SelectionSet
              ///
              /// Parent Type: `HotelOpsCreateDigitalCheckInResponseError`
              public struct Error_SelectionSet: MobileKeyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Unions.HotelOpsCreateDigitalCheckInResponseError }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .inlineFragment(AsResponseError.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaMobileKeyCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckInResponseErrors.Error_SelectionSet.self
                ] }

                public var asResponseError: AsResponseError? { _asInlineFragment() }

                public init(
                  __typename: String
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": __typename,
                  ])
                }

                /// HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckInResponseErrors.Error_SelectionSet.AsResponseError
                ///
                /// Parent Type: `ResponseError`
                public struct AsResponseError: MobileKeyUXLGraph.InlineFragment {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public typealias RootEntityType = IOSChinaMobileKeyCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckInResponseErrors.Error_SelectionSet
                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.ResponseError }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("code", String.self),
                    .field("errors", [Error_SelectionSet]?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaMobileKeyCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckInResponseErrors.Error_SelectionSet.self,
                    IOSChinaMobileKeyCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckInResponseErrors.Error_SelectionSet.AsResponseError.self
                  ] }

                  /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
                  public var code: String { __data["code"] }
                  /// Errors from MGP domain services
                  public var errors: [Error_SelectionSet]? { __data["errors"] }

                  public init(
                    code: String,
                    errors: [Error_SelectionSet]? = nil
                  ) {
                    self.init(unsafelyWithData: [
                      "__typename": MobileKeyUXLGraph.Objects.ResponseError.typename,
                      "code": code,
                      "errors": errors._fieldData,
                    ])
                  }

                  /// HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckInResponseErrors.Error_SelectionSet.AsResponseError.Error_SelectionSet
                  ///
                  /// Parent Type: `ResponseStatusError`
                  public struct Error_SelectionSet: MobileKeyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Objects.ResponseStatusError }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("code", String?.self),
                      .field("message", String?.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaMobileKeyCheckInMutation.Data.HotelOperations.GuestServices.CreateDigitalCheckIn.AsHotelOpsCreateDigitalCheckInResponseErrors.Error_SelectionSet.AsResponseError.Error_SelectionSet.self
                    ] }

                    /// Unique identifier for each error, for example: ERR-CATALOG-INFO-RESOURCE-NOT-FOUND-E004
                    public var code: String? { __data["code"] }
                    /// Textual content that describes the error, in language of locale
                    public var message: String? { __data["message"] }

                    public init(
                      code: String? = nil,
                      message: String? = nil
                    ) {
                      self.init(unsafelyWithData: [
                        "__typename": MobileKeyUXLGraph.Objects.ResponseStatusError.typename,
                        "code": code,
                        "message": message,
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
  }

}