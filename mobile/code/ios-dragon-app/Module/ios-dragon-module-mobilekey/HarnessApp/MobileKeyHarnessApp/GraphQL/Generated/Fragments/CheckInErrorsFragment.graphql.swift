// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension HarnessAppGraph {
  struct CheckInErrorsFragment: HarnessAppGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment CheckInErrorsFragment on HotelOpsCreateDigitalCheckInResponseErrors { __typename errors { __typename ... on ResponseStatus { code httpStatus errors { __typename code message } warnings { __typename code message } } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.HotelOpsCreateDigitalCheckInResponseErrors }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("errors", [Error_SelectionSet].self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      CheckInErrorsFragment.self
    ] }

    public var errors: [Error_SelectionSet] { __data["errors"] }

    public init(
      errors: [Error_SelectionSet]
    ) {
      self.init(unsafelyWithData: [
        "__typename": HarnessAppGraph.Objects.HotelOpsCreateDigitalCheckInResponseErrors.typename,
        "errors": errors._fieldData,
      ])
    }

    /// Error_SelectionSet
    ///
    /// Parent Type: `HotelOpsCreateDigitalCheckInResponseError`
    public struct Error_SelectionSet: HarnessAppGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Unions.HotelOpsCreateDigitalCheckInResponseError }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .inlineFragment(AsResponseStatus.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        CheckInErrorsFragment.Error_SelectionSet.self
      ] }

      public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

      public init(
        __typename: String
      ) {
        self.init(unsafelyWithData: [
          "__typename": __typename,
        ])
      }

      /// Error_SelectionSet.AsResponseStatus
      ///
      /// Parent Type: `ResponseStatus`
      public struct AsResponseStatus: HarnessAppGraph.InlineFragment {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public typealias RootEntityType = CheckInErrorsFragment.Error_SelectionSet
        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Interfaces.ResponseStatus }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("code", String.self),
          .field("httpStatus", Int?.self),
          .field("errors", [Error_SelectionSet]?.self),
          .field("warnings", [Warning]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          CheckInErrorsFragment.Error_SelectionSet.self,
          CheckInErrorsFragment.Error_SelectionSet.AsResponseStatus.self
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

        /// Error_SelectionSet.AsResponseStatus.Error_SelectionSet
        ///
        /// Parent Type: `ResponseStatusError`
        public struct Error_SelectionSet: HarnessAppGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.ResponseStatusError }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String?.self),
            .field("message", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            CheckInErrorsFragment.Error_SelectionSet.AsResponseStatus.Error_SelectionSet.self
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
              "__typename": HarnessAppGraph.Objects.ResponseStatusError.typename,
              "code": code,
              "message": message,
            ])
          }
        }

        /// Error_SelectionSet.AsResponseStatus.Warning
        ///
        /// Parent Type: `ResponseStatusWarning`
        public struct Warning: HarnessAppGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { HarnessAppGraph.Objects.ResponseStatusWarning }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("code", String?.self),
            .field("message", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            CheckInErrorsFragment.Error_SelectionSet.AsResponseStatus.Warning.self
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
              "__typename": HarnessAppGraph.Objects.ResponseStatusWarning.typename,
              "code": code,
              "message": message,
            ])
          }
        }
      }
    }
  }

}