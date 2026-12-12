// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaStatusFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaStatusFragment on ResponseStatus { __typename code httpStatus messages { __typename ...iOSChinaMessageContainerFragment } errors { __typename ...iOSChinaErrorMessageFragment } warnings { __typename ...iOSChinaWarningMessageFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String.self),
      .field("httpStatus", Int?.self),
      .field("messages", [Message].self),
      .field("errors", [Error_SelectionSet]?.self),
      .field("warnings", [Warning]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaStatusFragment.self
    ] }

    /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
    public var code: String { __data["code"] }
    /// httpStatus code like 422
    public var httpStatus: Int? { __data["httpStatus"] }
    /// Response message from API response
    public var messages: [Message] { __data["messages"] }
    /// Errors from MGP domain services
    public var errors: [Error_SelectionSet]? { __data["errors"] }
    /// DTT warnings
    public var warnings: [Warning]? { __data["warnings"] }

    /// Message
    ///
    /// Parent Type: `ResponseMessageContainer`
    public struct Message: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResponseMessageContainer }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaMessageContainerFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaStatusFragment.Message.self,
        IOSChinaMessageContainerFragment.self
      ] }

      /// Dev response message
      public var dev: Dev? { __data["dev"] }
      /// User response message
      public var user: User? { __data["user"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaMessageContainerFragment: IOSChinaMessageContainerFragment { _toFragment() }
      }

      public typealias Dev = IOSChinaMessageContainerFragment.Dev

      public typealias User = IOSChinaMessageContainerFragment.User
    }

    /// Error_SelectionSet
    ///
    /// Parent Type: `ResponseStatusError`
    public struct Error_SelectionSet: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResponseStatusError }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaErrorMessageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaStatusFragment.Error_SelectionSet.self,
        IOSChinaErrorMessageFragment.self
      ] }

      /// Unique identifier for each error, for example: ERR-CATALOG-INFO-RESOURCE-NOT-FOUND-E004
      public var code: String? { __data["code"] }
      /// Textual content that describes the error, in language of locale
      public var message: String? { __data["message"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaErrorMessageFragment: IOSChinaErrorMessageFragment { _toFragment() }
      }
    }

    /// Warning
    ///
    /// Parent Type: `ResponseStatusWarning`
    public struct Warning: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResponseStatusWarning }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaWarningMessageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaStatusFragment.Warning.self,
        IOSChinaWarningMessageFragment.self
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

        public var iOSChinaWarningMessageFragment: IOSChinaWarningMessageFragment { _toFragment() }
      }

      public typealias Field = IOSChinaWarningMessageFragment.Field
    }
  }

}