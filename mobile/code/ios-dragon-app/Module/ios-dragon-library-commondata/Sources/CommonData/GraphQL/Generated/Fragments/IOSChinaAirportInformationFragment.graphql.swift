// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaAirportInformationFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaAirportInformationFragment on Property { __typename airports { __typename id shuttlePhone shuttleOperationHours } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("airports", [Airport?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaAirportInformationFragment.self
    ] }

    /// Airports near the property
    public var airports: [Airport?]? { __data["airports"] }

    /// Airport
    ///
    /// Parent Type: `PropertyAirport`
    public struct Airport: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyAirport }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("id", String?.self),
        .field("shuttlePhone", String?.self),
        .field("shuttleOperationHours", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaAirportInformationFragment.Airport.self
      ] }

      /// Airport code
      public var id: String? { __data["id"] }
      /// Airport shuttle phone
      public var shuttlePhone: String? { __data["shuttlePhone"] }
      /// Airport shuttle operation hours
      public var shuttleOperationHours: String? { __data["shuttleOperationHours"] }
    }
  }

}