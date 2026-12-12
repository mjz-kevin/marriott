// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsResponseStatusWarningFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsResponseStatusWarningFragment on ResponseStatusWarning { __typename code message fields { __typename key value } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ResponseStatusWarning }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String?.self),
      .field("message", String?.self),
      .field("fields", [Field?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsResponseStatusWarningFragment.self
    ] }

    /// Unique identifier for each warning, for example: WARN-SEARCH-1000
    public var code: String? { __data["code"] }
    /// Textual content that describes the warning, in language of locale
    public var message: String? { __data["message"] }
    /// Warning fields
    public var fields: [Field?]? { __data["fields"] }

    /// Field
    ///
    /// Parent Type: `ResponseStatusField`
    public struct Field: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ResponseStatusField }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("key", String?.self),
        .field("value", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsResponseStatusWarningFragment.Field.self
      ] }

      /// Key - example: old.searchTerm
      public var key: String? { __data["key"] }
      /// Value - example: miam1
      public var value: String? { __data["value"] }
    }
  }

}