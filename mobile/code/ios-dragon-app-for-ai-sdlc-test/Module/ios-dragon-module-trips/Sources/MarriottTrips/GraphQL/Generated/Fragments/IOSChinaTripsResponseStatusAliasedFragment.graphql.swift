// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsResponseStatusAliasedFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsResponseStatusAliasedFragment on ResponseStatus { __typename code Errors: errors { __typename ...iOSChinaTripsResponseStatusErrorFragment } httpStatus warnings { __typename ...iOSChinaTripsResponseStatusWarningFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Interfaces.ResponseStatus }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String.self),
      .field("errors", alias: "Errors", [Error_SelectionSet]?.self),
      .field("httpStatus", Int?.self),
      .field("warnings", [Warning]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsResponseStatusAliasedFragment.self
    ] }

    /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
    public var code: String { __data["code"] }
    /// Errors from MGP domain services
    public var errors: [Error_SelectionSet]? { __data["Errors"] }
    /// httpStatus code like 422
    public var httpStatus: Int? { __data["httpStatus"] }
    /// DTT warnings
    public var warnings: [Warning]? { __data["warnings"] }

    /// Error_SelectionSet
    ///
    /// Parent Type: `ResponseStatusError`
    public struct Error_SelectionSet: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ResponseStatusError }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsResponseStatusErrorFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsResponseStatusAliasedFragment.Error_SelectionSet.self,
        IOSChinaTripsResponseStatusErrorFragment.self
      ] }

      /// Unique identifier for each error, for example: ERR-CATALOG-INFO-RESOURCE-NOT-FOUND-E004
      public var code: String? { __data["code"] }
      /// Textual content that describes the error, in language of locale
      public var message: String? { __data["message"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsResponseStatusErrorFragment: IOSChinaTripsResponseStatusErrorFragment { _toFragment() }
      }
    }

    /// Warning
    ///
    /// Parent Type: `ResponseStatusWarning`
    public struct Warning: TripsUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.ResponseStatusWarning }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaTripsResponseStatusWarningFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaTripsResponseStatusAliasedFragment.Warning.self,
        IOSChinaTripsResponseStatusWarningFragment.self
      ] }

      /// Unique identifier for each warning, for example: WARN-SEARCH-1000
      public var code: String? { __data["code"] }
      /// Textual content that describes the warning, in language of locale
      public var message: String? { __data["message"] }
      /// Warning fields
      public var fields: [Field?]? { __data["fields"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaTripsResponseStatusWarningFragment: IOSChinaTripsResponseStatusWarningFragment { _toFragment() }
      }

      public typealias Field = IOSChinaTripsResponseStatusWarningFragment.Field
    }
  }

}