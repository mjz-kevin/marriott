// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsHotelBasicInformationFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsHotelBasicInformationFragment on HotelBasicInformation { __typename brand { __typename name id code description } offsetFromET timeZone { __typename ...iOSChinaTripsIdValueFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.HotelBasicInformation }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("brand", Brand.self),
      .field("offsetFromET", String?.self),
      .field("timeZone", TimeZone?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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

    /// Brand
    ///
    /// Parent Type: `Brand`
    public struct Brand: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Brand }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("name", String?.self),
        .field("id", TripsUXLGraph.ID.self),
        .field("code", String?.self),
        .field("description", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelBasicInformationFragment.Brand.self
      ] }

      /// The name of the brand
      public var name: String? { __data["name"] }
      /// Brand identifier
      public var id: TripsUXLGraph.ID { __data["id"] }
      /// four letter code of Brand
      public var code: String? { __data["code"] }
      /// A text description of the brand
      public var description: String? { __data["description"] }
    }

    /// TimeZone
    ///
    /// Parent Type: `IdValue`
    public struct TimeZone: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.IdValue }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsIdValueFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsHotelBasicInformationFragment.TimeZone.self,
        IOSChinaTripsIdValueFragment.self
      ] }

      /// Id
      public var code: String? { __data["code"] }
      /// Value
      public var description: String? { __data["description"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsIdValueFragment: IOSChinaTripsIdValueFragment { _toFragment() }
      }
    }
  }

}