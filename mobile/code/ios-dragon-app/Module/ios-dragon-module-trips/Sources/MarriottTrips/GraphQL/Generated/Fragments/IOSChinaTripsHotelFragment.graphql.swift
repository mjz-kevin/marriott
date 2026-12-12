// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelFragment on Hotel { __typename id basicInformation { __typename ... on HotelBasicInformation { ...iOSChinaTripsHotelBasicInformationFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Hotel }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", TripsUXLGraph.ID.self),
      .field("basicInformation", BasicInformation?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsHotelFragment.self
    ] }

    /// Unique property code
    public var id: TripsUXLGraph.ID { __data["id"] }
    /// Essential information about the property
    public var basicInformation: BasicInformation? { __data["basicInformation"] }

    /// BasicInformation
    ///
    /// Parent Type: `PropertyBasicInformation`
    public struct BasicInformation: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Interfaces.PropertyBasicInformation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsHotelBasicInformation.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelFragment.BasicInformation.self
      ] }

      public var asHotelBasicInformation: AsHotelBasicInformation? { _asInlineFragment() }

      /// BasicInformation.AsHotelBasicInformation
      ///
      /// Parent Type: `HotelBasicInformation`
      public struct AsHotelBasicInformation: TripsUXLGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = IOSChinaTripsHotelFragment.BasicInformation
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelBasicInformation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .fragment(IOSChinaTripsHotelBasicInformationFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaTripsHotelFragment.BasicInformation.self,
          IOSChinaTripsHotelFragment.BasicInformation.AsHotelBasicInformation.self,
          IOSChinaTripsHotelBasicInformationFragment.self
        ] }

        /// Brand that the property is affiliated with
        public var brand: Brand { __data["brand"] }
        /// Represents the time difference from Eastern Time (ET) in 30-minute increments(i.e., each unit represents 30 minutes).
        /// Positive values mean the property is ahead of ET, negative means behind.
        /// Examples: Dallas(Central Time, 1 hour behind ET): -2, Sydney(Australian Eastern Time, 15 hours ahead of ET): 30
        /// Catalog field and will be available only with version v2
        public var offsetFromET: String? { __data["offsetFromET"] }
        /// time Zone like GMT etc
        public var timeZone: TimeZone? { __data["timeZone"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaTripsHotelBasicInformationFragment: IOSChinaTripsHotelBasicInformationFragment { _toFragment() }
        }

        public typealias Brand = IOSChinaTripsHotelBasicInformationFragment.Brand

        public typealias TimeZone = IOSChinaTripsHotelBasicInformationFragment.TimeZone
      }
    }
  }

}