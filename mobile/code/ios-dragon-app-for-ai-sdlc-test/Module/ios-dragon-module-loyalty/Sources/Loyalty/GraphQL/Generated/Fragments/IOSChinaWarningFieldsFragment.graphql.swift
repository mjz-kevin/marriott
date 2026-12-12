// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaWarningFieldsFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaWarningFieldsFragment on ResponseStatusField { __typename key value }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResponseStatusField }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("key", String?.self),
      .field("value", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaWarningFieldsFragment.self
    ] }

    /// Key - example: old.searchTerm
    public var key: String? { __data["key"] }
    /// Value - example: miam1
    public var value: String? { __data["value"] }
  }

}