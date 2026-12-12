// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsReservationFoliosQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaTripsReservationFoliosQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaTripsReservationFoliosQuery($input: PmsReservationInput!) { hotelOperations { __typename pms { __typename reservationFolios(input: $input) { __typename folioId folioNumber balance { __typename ...iOSChinaTripsPmsMonetaryAmountFragment } totalChargeAmt { __typename ...iOSChinaTripsPmsMonetaryAmountFragment } totalCreditAmt { __typename ...iOSChinaTripsPmsMonetaryAmountFragment } folioStatus } } } }"#,
        fragments: [IOSChinaTripsPmsMonetaryAmountFragment.self]
      ))

    public var input: PmsReservationInput

    public init(input: PmsReservationInput) {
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
        IOSChinaTripsReservationFoliosQuery.Data.self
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
          IOSChinaTripsReservationFoliosQuery.Data.HotelOperations.self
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
            .field("reservationFolios", [ReservationFolio].self, arguments: ["input": .variable("input")]),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaTripsReservationFoliosQuery.Data.HotelOperations.Pms.self
          ] }

          /// Get all the overviews of reservation folios at a property via reservationId
          public var reservationFolios: [ReservationFolio] { __data["reservationFolios"] }

          /// HotelOperations.Pms.ReservationFolio
          ///
          /// Parent Type: `PmsReservationFoliosResponse`
          public struct ReservationFolio: TripsUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PmsReservationFoliosResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("folioId", TripsUXLGraph.ID?.self),
              .field("folioNumber", TripsUXLGraph.ID?.self),
              .field("balance", Balance?.self),
              .field("totalChargeAmt", TotalChargeAmt?.self),
              .field("totalCreditAmt", TotalCreditAmt?.self),
              .field("folioStatus", TripsUXLGraph.ID?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaTripsReservationFoliosQuery.Data.HotelOperations.Pms.ReservationFolio.self
            ] }

            /// ID of a folio i.e. "6asdasd-basdh125"
            public var folioId: TripsUXLGraph.ID? { __data["folioId"] }
            /// Number of a folio i.e. "folio1"
            public var folioNumber: TripsUXLGraph.ID? { __data["folioNumber"] }
            /// Balance information that a traveler owes
            public var balance: Balance? { __data["balance"] }
            /// The negative portion of balance that traveler owes
            public var totalChargeAmt: TotalChargeAmt? { __data["totalChargeAmt"] }
            /// The positive portion of balance that a traveler owes
            public var totalCreditAmt: TotalCreditAmt? { __data["totalCreditAmt"] }
            /// i.e. "OPEN
            public var folioStatus: TripsUXLGraph.ID? { __data["folioStatus"] }

            /// HotelOperations.Pms.ReservationFolio.Balance
            ///
            /// Parent Type: `PmsMonetaryAmount`
            public struct Balance: TripsUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PmsMonetaryAmount }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaTripsPmsMonetaryAmountFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsReservationFoliosQuery.Data.HotelOperations.Pms.ReservationFolio.Balance.self,
                IOSChinaTripsPmsMonetaryAmountFragment.self
              ] }

              /// The monetary amount i.e. 10000
              public var amount: Int? { __data["amount"] }
              /// The currency used i.e. USD
              public var currency: String? { __data["currency"] }
              /// Because the value is an integer, this value indicates how many decimal places to use i.e. 2
              public var decimalPoint: Int? { __data["decimalPoint"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsPmsMonetaryAmountFragment: IOSChinaTripsPmsMonetaryAmountFragment { _toFragment() }
              }
            }

            /// HotelOperations.Pms.ReservationFolio.TotalChargeAmt
            ///
            /// Parent Type: `PmsMonetaryAmount`
            public struct TotalChargeAmt: TripsUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PmsMonetaryAmount }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaTripsPmsMonetaryAmountFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsReservationFoliosQuery.Data.HotelOperations.Pms.ReservationFolio.TotalChargeAmt.self,
                IOSChinaTripsPmsMonetaryAmountFragment.self
              ] }

              /// The monetary amount i.e. 10000
              public var amount: Int? { __data["amount"] }
              /// The currency used i.e. USD
              public var currency: String? { __data["currency"] }
              /// Because the value is an integer, this value indicates how many decimal places to use i.e. 2
              public var decimalPoint: Int? { __data["decimalPoint"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsPmsMonetaryAmountFragment: IOSChinaTripsPmsMonetaryAmountFragment { _toFragment() }
              }
            }

            /// HotelOperations.Pms.ReservationFolio.TotalCreditAmt
            ///
            /// Parent Type: `PmsMonetaryAmount`
            public struct TotalCreditAmt: TripsUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PmsMonetaryAmount }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaTripsPmsMonetaryAmountFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaTripsReservationFoliosQuery.Data.HotelOperations.Pms.ReservationFolio.TotalCreditAmt.self,
                IOSChinaTripsPmsMonetaryAmountFragment.self
              ] }

              /// The monetary amount i.e. 10000
              public var amount: Int? { __data["amount"] }
              /// The currency used i.e. USD
              public var currency: String? { __data["currency"] }
              /// Because the value is an integer, this value indicates how many decimal places to use i.e. 2
              public var decimalPoint: Int? { __data["decimalPoint"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaTripsPmsMonetaryAmountFragment: IOSChinaTripsPmsMonetaryAmountFragment { _toFragment() }
              }
            }
          }
        }
      }
    }
  }

}