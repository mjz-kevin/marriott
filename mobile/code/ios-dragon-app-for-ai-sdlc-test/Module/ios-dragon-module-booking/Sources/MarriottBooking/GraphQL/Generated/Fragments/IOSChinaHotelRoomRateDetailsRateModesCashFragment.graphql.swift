// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomRateDetailsRateModesCashFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomRateDetailsRateModesCashFragment on HotelRoomRateDetailsRateModesCash { __typename roomRate { __typename amount { __typename ...iOSChinaDttMonetaryAmountFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesCash }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("roomRate", RoomRate?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomRateDetailsRateModesCashFragment.self
    ] }

    /// Nightly (or Packaged Per Stay) Rate
    public var roomRate: RoomRate? { __data["roomRate"] }

    public init(
      roomRate: RoomRate? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoomRateDetailsRateModesCash.typename,
        "roomRate": roomRate._fieldData,
      ])
    }

    /// RoomRate
    ///
    /// Parent Type: `RateAmountCash`
    public struct RoomRate: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("amount", Amount?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomRateDetailsRateModesCashFragment.RoomRate.self
      ] }

      /// Specific value amounts for this rate
      public var amount: Amount? { __data["amount"] }

      public init(
        amount: Amount? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.RateAmountCash.typename,
          "amount": amount._fieldData,
        ])
      }

      /// RoomRate.Amount
      ///
      /// Parent Type: `MonetaryAmount`
      public struct Amount: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.MonetaryAmount }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaDttMonetaryAmountFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaHotelRoomRateDetailsRateModesCashFragment.RoomRate.Amount.self,
          IOSChinaDttMonetaryAmountFragment.self
        ] }

        /// Big Value
        public var amount: BookingUXLGraph.BigInt? { __data["amount"] }
        /// Currency for the value
        public var currency: String { __data["currency"] }
        /// Number of decimal points to apply to the value
        public var decimalPoint: Int? { __data["decimalPoint"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaDttMonetaryAmountFragment: IOSChinaDttMonetaryAmountFragment { _toFragment() }
        }

        public init(
          amount: BookingUXLGraph.BigInt? = nil,
          currency: String,
          decimalPoint: Int? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": BookingUXLGraph.Objects.MonetaryAmount.typename,
            "amount": amount,
            "currency": currency,
            "decimalPoint": decimalPoint,
          ])
        }
      }
    }
  }

}