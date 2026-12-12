// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaCodeDescriptionFragment: UXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCodeDescriptionFragment on Lookup { __typename code description }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String.self),
      .field("description", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCodeDescriptionFragment.self
    ] }

    /// Unique language-independent identifier
    public var code: String { __data["code"] }
    /// In-language description
    public var description: String? { __data["description"] }

    public init(
      code: String,
      description: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": UXLGraph.Objects.Lookup.typename,
        "code": code,
        "description": description,
      ])
    }
  }

}