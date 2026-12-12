// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsReservationFolioDetailsQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaTripsReservationFolioDetailsQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaTripsReservationFolioDetailsQuery($input: PmsReservationFolioInput!, $limit: Int!, $offset: Int!) { hotelOperations { __typename pms { __typename reservationFolioDetails(input: $input, limit: $limit, offset: $offset) { __typename cursorId folioTransactionDetailsConnection { __typename edges { __typename node { __typename lineItemNo folioId chargeCode transDesc revenueDate roomNumber transactionAmt { __typename value currencyCode numberOfDecimals } transactionTS transType suppressionFlag summarizeFlag } } pageInfo { __typename hasNextPage hasPreviousPage } } errors { __typename code message } } } } }"#
      ))

    public var input: PmsReservationFolioInput
    public var limit: Int32
    public var offset: Int32

    public init(
      input: PmsReservationFolioInput,
      limit: Int32,
      offset: Int32
    ) {
      self.input = input
      self.limit = limit
      self.offset = offset
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "input": input,
      "limit": limit,
      "offset": offset
    ] }

    public struct Data: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("hotelOperations", HotelOperations.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsReservationFolioDetailsQuery.Data.self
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
          .field("pms", Pms.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsReservationFolioDetailsQuery.Data.HotelOperations.self
        ] }

        /// Namespace for the pms subdepartment queries
        public var pms: Pms { __data["pms"] }

        /// HotelOperations.Pms
        ///
        /// Parent Type: `PmsQuery`
        public struct Pms: TripsUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PmsQuery }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("reservationFolioDetails", ReservationFolioDetails.self, arguments: [
              "input": .variable("input"),
              "limit": .variable("limit"),
              "offset": .variable("offset")
            ]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsReservationFolioDetailsQuery.Data.HotelOperations.Pms.self
          ] }

          /// Get the details of a single reservation folio at a property via reservationId
          public var reservationFolioDetails: ReservationFolioDetails { __data["reservationFolioDetails"] }

          /// HotelOperations.Pms.ReservationFolioDetails
          ///
          /// Parent Type: `PmsReservationFolioDetails`
          public struct ReservationFolioDetails: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PmsReservationFolioDetails }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("cursorId", String?.self),
              .field("folioTransactionDetailsConnection", FolioTransactionDetailsConnection?.self),
              .field("errors", [Error_SelectionSet]?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsReservationFolioDetailsQuery.Data.HotelOperations.Pms.ReservationFolioDetails.self
            ] }

            /// Balance information that a traveler owes
            public var cursorId: String? { __data["cursorId"] }
            /// Transaction details of a folio.
            public var folioTransactionDetailsConnection: FolioTransactionDetailsConnection? { __data["folioTransactionDetailsConnection"] }
            /// errors
            public var errors: [Error_SelectionSet]? { __data["errors"] }

            /// HotelOperations.Pms.ReservationFolioDetails.FolioTransactionDetailsConnection
            ///
            /// Parent Type: `PmsFolioTransactionDetailsConnection`
            public struct FolioTransactionDetailsConnection: TripsUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PmsFolioTransactionDetailsConnection }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("edges", [Edge]?.self),
                .field("pageInfo", PageInfo?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsReservationFolioDetailsQuery.Data.HotelOperations.Pms.ReservationFolioDetails.FolioTransactionDetailsConnection.self
              ] }

              public var edges: [Edge]? { __data["edges"] }
              public var pageInfo: PageInfo? { __data["pageInfo"] }

              /// HotelOperations.Pms.ReservationFolioDetails.FolioTransactionDetailsConnection.Edge
              ///
              /// Parent Type: `PmsFolioTransactionDetailsEdge`
              public struct Edge: TripsUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PmsFolioTransactionDetailsEdge }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("node", Node?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaTripsReservationFolioDetailsQuery.Data.HotelOperations.Pms.ReservationFolioDetails.FolioTransactionDetailsConnection.Edge.self
                ] }

                public var node: Node? { __data["node"] }

                /// HotelOperations.Pms.ReservationFolioDetails.FolioTransactionDetailsConnection.Edge.Node
                ///
                /// Parent Type: `PmsFolioTransactionDetails`
                public struct Node: TripsUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PmsFolioTransactionDetails }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("lineItemNo", String?.self),
                    .field("folioId", String?.self),
                    .field("chargeCode", String?.self),
                    .field("transDesc", String?.self),
                    .field("revenueDate", String?.self),
                    .field("roomNumber", String?.self),
                    .field("transactionAmt", TransactionAmt?.self),
                    .field("transactionTS", String?.self),
                    .field("transType", TripsUXLGraph.ID?.self),
                    .field("suppressionFlag", Bool?.self),
                    .field("summarizeFlag", Bool?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaTripsReservationFolioDetailsQuery.Data.HotelOperations.Pms.ReservationFolioDetails.FolioTransactionDetailsConnection.Edge.Node.self
                  ] }

                  /// Transaction line item number. Ex: "6asdasd-basdh125-12"
                  public var lineItemNo: String? { __data["lineItemNo"] }
                  /// Unique identifier of the folio
                  public var folioId: String? { __data["folioId"] }
                  /// Folio transaction code
                  public var chargeCode: String? { __data["chargeCode"] }
                  /// Folio transaction code description
                  public var transDesc: String? { __data["transDesc"] }
                  /// Folio transaction revenue date
                  public var revenueDate: String? { __data["revenueDate"] }
                  /// Room number when the transaction was posted
                  public var roomNumber: String? { __data["roomNumber"] }
                  public var transactionAmt: TransactionAmt? { __data["transactionAmt"] }
                  /// Folio transaction time-stamp
                  public var transactionTS: String? { __data["transactionTS"] }
                  /// Folio transaction type
                  public var transType: TripsUXLGraph.ID? { __data["transType"] }
                  /// This flag indicates if the transaction should be suppressed from guest
                  public var suppressionFlag: Bool? { __data["suppressionFlag"] }
                  /// This flag indicates if the transaction line item is a summary transaction
                  public var summarizeFlag: Bool? { __data["summarizeFlag"] }

                  /// HotelOperations.Pms.ReservationFolioDetails.FolioTransactionDetailsConnection.Edge.Node.TransactionAmt
                  ///
                  /// Parent Type: `PmsCurrencyAmount`
                  public struct TransactionAmt: TripsUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PmsCurrencyAmount }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("value", String.self),
                      .field("currencyCode", String?.self),
                      .field("numberOfDecimals", Int.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaTripsReservationFolioDetailsQuery.Data.HotelOperations.Pms.ReservationFolioDetails.FolioTransactionDetailsConnection.Edge.Node.TransactionAmt.self
                    ] }

                    /// Amount value
                    public var value: String { __data["value"] }
                    /// Currency code
                    public var currencyCode: String? { __data["currencyCode"] }
                    /// Number of decimals for the currency
                    public var numberOfDecimals: Int { __data["numberOfDecimals"] }
                  }
                }
              }

              /// HotelOperations.Pms.ReservationFolioDetails.FolioTransactionDetailsConnection.PageInfo
              ///
              /// Parent Type: `PageInfo`
              public struct PageInfo: TripsUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PageInfo }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("hasNextPage", Bool?.self),
                  .field("hasPreviousPage", Bool?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaTripsReservationFolioDetailsQuery.Data.HotelOperations.Pms.ReservationFolioDetails.FolioTransactionDetailsConnection.PageInfo.self
                ] }

                /// When paginating forwards, are there more items?
                public var hasNextPage: Bool? { __data["hasNextPage"] }
                /// When paginating backwards, are there more items?
                public var hasPreviousPage: Bool? { __data["hasPreviousPage"] }
              }
            }

            /// HotelOperations.Pms.ReservationFolioDetails.Error_SelectionSet
            ///
            /// Parent Type: `PmsError`
            public struct Error_SelectionSet: TripsUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PmsError }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String.self),
                .field("message", String.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsReservationFolioDetailsQuery.Data.HotelOperations.Pms.ReservationFolioDetails.Error_SelectionSet.self
              ] }

              /// The HINT Error Code Number.
              public var code: String { __data["code"] }
              /// The HINT Error Message.
              public var message: String { __data["message"] }
            }
          }
        }
      }
    }
  }

}