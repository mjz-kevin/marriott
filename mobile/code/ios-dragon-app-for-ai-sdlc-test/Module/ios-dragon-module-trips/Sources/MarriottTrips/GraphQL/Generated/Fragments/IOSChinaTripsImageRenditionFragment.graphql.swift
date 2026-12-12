// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsImageRenditionFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsImageRenditionFragment on ImageRendition { __typename panoramicHorizontal panoramicVertical wideHorizontal wideVertical featureHorizontal featureVertical classicHorizontal classicVertical square }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ImageRendition }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("panoramicHorizontal", String?.self),
      .field("panoramicVertical", String?.self),
      .field("wideHorizontal", String?.self),
      .field("wideVertical", String?.self),
      .field("featureHorizontal", String?.self),
      .field("featureVertical", String?.self),
      .field("classicHorizontal", String?.self),
      .field("classicVertical", String?.self),
      .field("square", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsImageRenditionFragment.self
    ] }

    public var panoramicHorizontal: String? { __data["panoramicHorizontal"] }
    public var panoramicVertical: String? { __data["panoramicVertical"] }
    public var wideHorizontal: String? { __data["wideHorizontal"] }
    public var wideVertical: String? { __data["wideVertical"] }
    public var featureHorizontal: String? { __data["featureHorizontal"] }
    public var featureVertical: String? { __data["featureVertical"] }
    public var classicHorizontal: String? { __data["classicHorizontal"] }
    public var classicVertical: String? { __data["classicVertical"] }
    public var square: String? { __data["square"] }
  }

}