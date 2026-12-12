// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaDailyOperatingHoursFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaDailyOperatingHoursFragment on WorkingSchedule { __typename hours { __typename open close } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.WorkingSchedule }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("hours", [Hour?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaDailyOperatingHoursFragment.self
    ] }

    /// open and closure hours
    public var hours: [Hour?]? { __data["hours"] }

    /// Hour
    ///
    /// Parent Type: `DayHours`
    public struct Hour: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.DayHours }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("open", String?.self),
        .field("close", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaDailyOperatingHoursFragment.Hour.self
      ] }

      /// Open time of restaurant, e.g. '06:30:00'
      public var open: String? { __data["open"] }
      /// Close time of restaurant, e.g. '23:00:00'
      public var close: String? { __data["close"] }
    }
  }

}