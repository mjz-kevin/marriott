// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsLookupFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsLookupFragment on Lookup { __typename code label description enumCode }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.Lookup }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String.self),
      .field("label", String?.self),
      .field("description", String?.self),
      .field("enumCode", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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
  }

}