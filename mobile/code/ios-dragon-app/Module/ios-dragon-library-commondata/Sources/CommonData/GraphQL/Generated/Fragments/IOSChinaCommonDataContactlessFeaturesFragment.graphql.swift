// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaCommonDataContactlessFeaturesFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommonDataContactlessFeaturesFragment on PropertyContactlessFeatures { __typename propertyCode mobileKeyEnabled }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyContactlessFeatures }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("propertyCode", String?.self),
      .field("mobileKeyEnabled", Bool?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCommonDataContactlessFeaturesFragment.self
    ] }

    /// MARSHA/DSP Code
    public var propertyCode: String? { __data["propertyCode"] }
    /// Whether mobile key is enabled
    public var mobileKeyEnabled: Bool? { __data["mobileKeyEnabled"] }
  }

}