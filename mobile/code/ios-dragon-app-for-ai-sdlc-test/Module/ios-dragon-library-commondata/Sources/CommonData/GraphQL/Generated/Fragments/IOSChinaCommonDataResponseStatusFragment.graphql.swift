// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaCommonDataResponseStatusFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaCommonDataResponseStatusFragment on ResponseStatus { __typename code httpStatus errors { __typename code message } warnings { __typename code message fields { __typename key value } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.ResponseStatus }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String.self),
      .field("httpStatus", Int?.self),
      .field("errors", [Error_SelectionSet]?.self),
      .field("warnings", [Warning]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaCommonDataResponseStatusFragment.self
    ] }

    /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
    public var code: String { __data["code"] }
    /// httpStatus code like 422
    public var httpStatus: Int? { __data["httpStatus"] }
    /// Errors from MGP domain services
    public var errors: [Error_SelectionSet]? { __data["errors"] }
    /// DTT warnings
    public var warnings: [Warning]? { __data["warnings"] }

    /// Error_SelectionSet
    ///
    /// Parent Type: `ResponseStatusError`
    public struct Error_SelectionSet: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ResponseStatusError }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("code", String?.self),
        .field("message", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataResponseStatusFragment.Error_SelectionSet.self
      ] }

      /// Unique identifier for each error, for example: ERR-CATALOG-INFO-RESOURCE-NOT-FOUND-E004
      public var code: String? { __data["code"] }
      /// Textual content that describes the error, in language of locale
      public var message: String? { __data["message"] }
    }

    /// Warning
    ///
    /// Parent Type: `ResponseStatusWarning`
    public struct Warning: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ResponseStatusWarning }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("code", String?.self),
        .field("message", String?.self),
        .field("fields", [Field?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaCommonDataResponseStatusFragment.Warning.self
      ] }

      /// Unique identifier for each warning, for example: WARN-SEARCH-1000
      public var code: String? { __data["code"] }
      /// Textual content that describes the warning, in language of locale
      public var message: String? { __data["message"] }
      /// Warning fields
      public var fields: [Field?]? { __data["fields"] }

      /// Warning.Field
      ///
      /// Parent Type: `ResponseStatusField`
      public struct Field: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.ResponseStatusField }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("key", String?.self),
          .field("value", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaCommonDataResponseStatusFragment.Warning.Field.self
        ] }

        /// Key - example: old.searchTerm
        public var key: String? { __data["key"] }
        /// Value - example: miam1
        public var value: String? { __data["value"] }
      }
    }
  }

}