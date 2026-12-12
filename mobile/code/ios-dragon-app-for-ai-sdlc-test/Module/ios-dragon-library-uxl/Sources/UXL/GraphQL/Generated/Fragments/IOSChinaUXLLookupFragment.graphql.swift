// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaUXLLookupFragment: UXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaUXLLookupFragment on Lookup { __typename code description enumCode label }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String.self),
      .field("description", String?.self),
      .field("enumCode", String?.self),
      .field("label", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaUXLLookupFragment.self
    ] }

    /// Unique language-independent identifier
    public var code: String { __data["code"] }
    /// In-language description
    public var description: String? { __data["description"] }
    /// The enumeration code for this lookup value
    public var enumCode: String? { __data["enumCode"] }
    /// In-language  label
    public var label: String? { __data["label"] }

    public init(
      code: String,
      description: String? = nil,
      enumCode: String? = nil,
      label: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": UXLGraph.Objects.Lookup.typename,
        "code": code,
        "description": description,
        "enumCode": enumCode,
        "label": label,
      ])
    }
  }

}