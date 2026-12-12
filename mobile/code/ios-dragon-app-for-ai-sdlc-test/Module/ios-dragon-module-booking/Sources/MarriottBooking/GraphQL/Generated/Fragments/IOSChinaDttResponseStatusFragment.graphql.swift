// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaDttResponseStatusFragment: BookingUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaDttResponseStatusFragment on ResponseStatus { __typename code httpStatus errors { __typename code message } warnings { __typename code message } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.ResponseStatus }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String.self),
      .field("httpStatus", Int?.self),
      .field("errors", [Error_SelectionSet]?.self),
      .field("warnings", [Warning]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaDttResponseStatusFragment.self
    ] }

    /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
    public var code: String { __data["code"] }
    /// httpStatus code like 422
    public var httpStatus: Int? { __data["httpStatus"] }
    /// Errors from MGP domain services
    public var errors: [Error_SelectionSet]? { __data["errors"] }
    /// DTT warnings
    public var warnings: [Warning]? { __data["warnings"] }

    public init(
      __typename: String,
      code: String,
      httpStatus: Int? = nil,
      errors: [Error_SelectionSet]? = nil,
      warnings: [Warning]? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": __typename,
        "code": code,
        "httpStatus": httpStatus,
        "errors": errors._fieldData,
        "warnings": warnings._fieldData,
      ])
    }

    /// Error_SelectionSet
    ///
    /// Parent Type: `ResponseStatusError`
    public struct Error_SelectionSet: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ResponseStatusError }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("code", String?.self),
        .field("message", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaDttResponseStatusFragment.Error_SelectionSet.self
      ] }

      /// Unique identifier for each error, for example: ERR-CATALOG-INFO-RESOURCE-NOT-FOUND-E004
      public var code: String? { __data["code"] }
      /// Textual content that describes the error, in language of locale
      public var message: String? { __data["message"] }

      public init(
        code: String? = nil,
        message: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.ResponseStatusError.typename,
          "code": code,
          "message": message,
        ])
      }
    }

    /// Warning
    ///
    /// Parent Type: `ResponseStatusWarning`
    public struct Warning: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.ResponseStatusWarning }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("code", String?.self),
        .field("message", String?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaDttResponseStatusFragment.Warning.self
      ] }

      /// Unique identifier for each warning, for example: WARN-SEARCH-1000
      public var code: String? { __data["code"] }
      /// Textual content that describes the warning, in language of locale
      public var message: String? { __data["message"] }

      public init(
        code: String? = nil,
        message: String? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.ResponseStatusWarning.typename,
          "code": code,
          "message": message,
        ])
      }
    }
  }

}