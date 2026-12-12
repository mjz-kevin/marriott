// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaHotelRoomRateModesCashFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaHotelRoomRateModesCashFragment on HotelRoomRateModesCash { __typename averageNightlyRatePerUnit { __typename ...iOSChinaRateAmountCashFragment } firstNightPerUnit { __typename ...iOSChinaRateAmountCashFragment } subtotalPerUnit { __typename ...iOSChinaRateAmountCashFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.HotelRoomRateModesCash }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("averageNightlyRatePerUnit", AverageNightlyRatePerUnit?.self),
      .field("firstNightPerUnit", FirstNightPerUnit?.self),
      .field("subtotalPerUnit", SubtotalPerUnit?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaHotelRoomRateModesCashFragment.self
    ] }

    /// Average Nightly Rate Per Unit
    public var averageNightlyRatePerUnit: AverageNightlyRatePerUnit? { __data["averageNightlyRatePerUnit"] }
    /// First Night Rate Per Unit
    public var firstNightPerUnit: FirstNightPerUnit? { __data["firstNightPerUnit"] }
    /// Sub-total Per Unit
    public var subtotalPerUnit: SubtotalPerUnit? { __data["subtotalPerUnit"] }

    public init(
      averageNightlyRatePerUnit: AverageNightlyRatePerUnit? = nil,
      firstNightPerUnit: FirstNightPerUnit? = nil,
      subtotalPerUnit: SubtotalPerUnit? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": BookingUXLGraph.Objects.HotelRoomRateModesCash.typename,
        "averageNightlyRatePerUnit": averageNightlyRatePerUnit._fieldData,
        "firstNightPerUnit": firstNightPerUnit._fieldData,
        "subtotalPerUnit": subtotalPerUnit._fieldData,
      ])
    }

    /// AverageNightlyRatePerUnit
    ///
    /// Parent Type: `RateAmountCash`
    public struct AverageNightlyRatePerUnit: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaRateAmountCashFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomRateModesCashFragment.AverageNightlyRatePerUnit.self,
        IOSChinaRateAmountCashFragment.self
      ] }

      /// Specific value amounts for this rate
      public var amount: Amount? { __data["amount"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaRateAmountCashFragment: IOSChinaRateAmountCashFragment { _toFragment() }
      }

      public init(
        amount: Amount? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.RateAmountCash.typename,
          "amount": amount._fieldData,
        ])
      }

      public typealias Amount = IOSChinaRateAmountCashFragment.Amount
    }

    /// FirstNightPerUnit
    ///
    /// Parent Type: `RateAmountCash`
    public struct FirstNightPerUnit: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaRateAmountCashFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomRateModesCashFragment.FirstNightPerUnit.self,
        IOSChinaRateAmountCashFragment.self
      ] }

      /// Specific value amounts for this rate
      public var amount: Amount? { __data["amount"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaRateAmountCashFragment: IOSChinaRateAmountCashFragment { _toFragment() }
      }

      public init(
        amount: Amount? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.RateAmountCash.typename,
          "amount": amount._fieldData,
        ])
      }

      public typealias Amount = IOSChinaRateAmountCashFragment.Amount
    }

    /// SubtotalPerUnit
    ///
    /// Parent Type: `RateAmountCash`
    public struct SubtotalPerUnit: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.RateAmountCash }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaRateAmountCashFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaHotelRoomRateModesCashFragment.SubtotalPerUnit.self,
        IOSChinaRateAmountCashFragment.self
      ] }

      /// Specific value amounts for this rate
      public var amount: Amount? { __data["amount"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaRateAmountCashFragment: IOSChinaRateAmountCashFragment { _toFragment() }
      }

      public init(
        amount: Amount? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.RateAmountCash.typename,
          "amount": amount._fieldData,
        ])
      }

      public typealias Amount = IOSChinaRateAmountCashFragment.Amount
    }
  }

}