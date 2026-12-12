// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaWarningMessageFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaWarningMessageFragment on ResponseStatusWarning { __typename code message fields { __typename ...iOSChinaWarningFieldsFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResponseStatusWarning }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String?.self),
      .field("message", String?.self),
      .field("fields", [Field?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaWarningMessageFragment.self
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
    public struct Field: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResponseStatusField }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaWarningFieldsFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaWarningMessageFragment.Field.self,
        IOSChinaWarningFieldsFragment.self
      ] }

      /// Key - example: old.searchTerm
      public var key: String? { __data["key"] }
      /// Value - example: miam1
      public var value: String? { __data["value"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaWarningFieldsFragment: IOSChinaWarningFieldsFragment { _toFragment() }
      }
    }
  }

}