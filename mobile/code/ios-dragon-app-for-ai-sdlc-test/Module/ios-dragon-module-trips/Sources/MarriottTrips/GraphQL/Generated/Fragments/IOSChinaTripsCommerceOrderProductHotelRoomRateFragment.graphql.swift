// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommerceOrderProductHotelRoomRateFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommerceOrderProductHotelRoomRateFragment on CommerceOrderProductHotelRoomRate { __typename name description ratePlanCode ratePlanType { __typename ...iOSChinaTripsLookupFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommerceOrderProductHotelRoomRate }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("name", String?.self),
      .field("description", String?.self),
      .field("ratePlanCode", String?.self),
      .field("ratePlanType", RatePlanType?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommerceOrderProductHotelRoomRateFragment.self
    ] }

    /// Name of rate
    public var name: String? { __data["name"] }
    /// Description of rate
    public var description: String? { __data["description"] }
    /// Code for this rate plan (example: AP7A)
    public var ratePlanCode: String? { __data["ratePlanCode"] }
    /// The rate type code or redemption type code
    public var ratePlanType: RatePlanType? { __data["ratePlanType"] }

    /// RatePlanType
    ///
    /// Parent Type: `Lookup`
    public struct RatePlanType: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsLookupFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsCommerceOrderProductHotelRoomRateFragment.RatePlanType.self,
        IOSChinaTripsLookupFragment.self
      ] }

      /// Unique language-independent identifier
      public var code: String { __data["code"] }
      /// In-language  label
      public var label: String? { __data["label"] }
      /// In-language description
      public var description: String? { __data["description"] }
      /// The enumeration code for this lookup value
      public var enumCode: String? { __data["enumCode"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsLookupFragment: IOSChinaTripsLookupFragment { _toFragment() }
      }
    }
  }

}