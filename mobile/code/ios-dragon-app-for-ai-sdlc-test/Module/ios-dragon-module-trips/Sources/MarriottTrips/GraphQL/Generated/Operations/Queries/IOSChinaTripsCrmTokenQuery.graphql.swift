// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCrmTokenQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaTripsCrmTokenQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaTripsCrmTokenQuery($input: HotelOpsCrmTokenInput!) { hotelOperations { __typename guestServices { __typename crmToken(input: $input) { __typename ... on HotelOpsCrmToken { expiresIn token } ... on HotelOpsCrmTokenResponseErrors { errors { __typename code errors { __typename code devMessage message } httpStatus } } } } } }"#
      ))

    public var input: HotelOpsCrmTokenInput

    public init(input: HotelOpsCrmTokenInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("hotelOperations", HotelOperations.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCrmTokenQuery.Data.self
      ] }

      /// Namespace for the hotel operations department queries
      public var hotelOperations: HotelOperations { __data["hotelOperations"] }

      /// HotelOperations
      ///
      /// Parent Type: `HotelOperationsQuery`
      public struct HotelOperations: TripsUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOperationsQuery }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("guestServices", GuestServices.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsCrmTokenQuery.Data.HotelOperations.self
        ] }

        /// Namespace for the guest services queries
        public var guestServices: GuestServices { __data["guestServices"] }

        /// HotelOperations.GuestServices
        ///
        /// Parent Type: `GuestServicesQuery`
        public struct GuestServices: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.GuestServicesQuery }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("crmToken", CrmToken.self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsCrmTokenQuery.Data.HotelOperations.GuestServices.self
          ] }

          /// Query to retrieve a token from the CRM system (Salesforce) to allow a guest to initiate a chat.
          public var crmToken: CrmToken { __data["crmToken"] }

          /// HotelOperations.GuestServices.CrmToken
          ///
          /// Parent Type: `HotelOpsCrmTokenResponse`
          public struct CrmToken: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Unions.HotelOpsCrmTokenResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsHotelOpsCrmToken.self),
              .inlineFragment(AsHotelOpsCrmTokenResponseErrors.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsCrmTokenQuery.Data.HotelOperations.GuestServices.CrmToken.self
            ] }

            public var asHotelOpsCrmToken: AsHotelOpsCrmToken? { _asInlineFragment() }
            public var asHotelOpsCrmTokenResponseErrors: AsHotelOpsCrmTokenResponseErrors? { _asInlineFragment() }

            /// HotelOperations.GuestServices.CrmToken.AsHotelOpsCrmToken
            ///
            /// Parent Type: `HotelOpsCrmToken`
            public struct AsHotelOpsCrmToken: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCrmTokenQuery.Data.HotelOperations.GuestServices.CrmToken
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCrmToken }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("expiresIn", Int?.self),
                .field("token", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCrmTokenQuery.Data.HotelOperations.GuestServices.CrmToken.self,
                IOSChinaTripsCrmTokenQuery.Data.HotelOperations.GuestServices.CrmToken.AsHotelOpsCrmToken.self
              ] }

              /// Duration in milliseconds after which the CRM token will be expired.
              public var expiresIn: Int? { __data["expiresIn"] }
              /// The Customer Relationship Management (CRM) token
              public var token: String? { __data["token"] }
            }

            /// HotelOperations.GuestServices.CrmToken.AsHotelOpsCrmTokenResponseErrors
            ///
            /// Parent Type: `HotelOpsCrmTokenResponseErrors`
            public struct AsHotelOpsCrmTokenResponseErrors: TripsUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaTripsCrmTokenQuery.Data.HotelOperations.GuestServices.CrmToken
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelOpsCrmTokenResponseErrors }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("errors", [Error_SelectionSet].self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsCrmTokenQuery.Data.HotelOperations.GuestServices.CrmToken.self,
                IOSChinaTripsCrmTokenQuery.Data.HotelOperations.GuestServices.CrmToken.AsHotelOpsCrmTokenResponseErrors.self
              ] }

              public var errors: [Error_SelectionSet] { __data["errors"] }

              /// HotelOperations.GuestServices.CrmToken.AsHotelOpsCrmTokenResponseErrors.Error_SelectionSet
              ///
              /// Parent Type: `ResponseError`
              public struct Error_SelectionSet: TripsUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ResponseError }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("code", String.self),
                  .field("errors", [Error_SelectionSet]?.self),
                  .field("httpStatus", Int?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaTripsCrmTokenQuery.Data.HotelOperations.GuestServices.CrmToken.AsHotelOpsCrmTokenResponseErrors.Error_SelectionSet.self
                ] }

                /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
                public var code: String { __data["code"] }
                /// Errors from MGP domain services
                public var errors: [Error_SelectionSet]? { __data["errors"] }
                /// httpStatus code like 422
                public var httpStatus: Int? { __data["httpStatus"] }

                /// HotelOperations.GuestServices.CrmToken.AsHotelOpsCrmTokenResponseErrors.Error_SelectionSet.Error_SelectionSet
                ///
                /// Parent Type: `ResponseStatusError`
                public struct Error_SelectionSet: TripsUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ResponseStatusError }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("code", String?.self),
                    .field("devMessage", String?.self),
                    .field("message", String?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaTripsCrmTokenQuery.Data.HotelOperations.GuestServices.CrmToken.AsHotelOpsCrmTokenResponseErrors.Error_SelectionSet.Error_SelectionSet.self
                  ] }

                  /// Unique identifier for each error, for example: ERR-CATALOG-INFO-RESOURCE-NOT-FOUND-E004
                  public var code: String? { __data["code"] }
                  /// Textual content that describes the error (always in English)
                  public var devMessage: String? { __data["devMessage"] }
                  /// Textual content that describes the error, in language of locale
                  public var message: String? { __data["message"] }
                }
              }
            }
          }
        }
      }
    }
  }

}