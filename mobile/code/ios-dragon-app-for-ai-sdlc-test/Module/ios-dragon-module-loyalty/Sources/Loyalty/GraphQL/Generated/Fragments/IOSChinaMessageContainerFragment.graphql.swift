// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMessageContainerFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaMessageContainerFragment on ResponseMessageContainer { __typename dev { __typename ...iOSChinaMessageFragment } user { __typename ...iOSChinaMessageFragment } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResponseMessageContainer }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("dev", Dev?.self),
      .field("user", User?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaMessageContainerFragment.self
    ] }

    /// Dev response message
    public var dev: Dev? { __data["dev"] }
    /// User response message
    public var user: User? { __data["user"] }

    /// Dev
    ///
    /// Parent Type: `ResponseMessage`
    public struct Dev: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResponseMessage }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaMessageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMessageContainerFragment.Dev.self,
        IOSChinaMessageFragment.self
      ] }

      /// Response message description
      public var details: String? { __data["details"] }
      /// Field name for which response message is passed
      public var field: String? { __data["field"] }
      /// Response message id
      public var id: String? { __data["id"] }
      /// Response message for the field
      public var message: String? { __data["message"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaMessageFragment: IOSChinaMessageFragment { _toFragment() }
      }
    }

    /// User
    ///
    /// Parent Type: `ResponseMessage`
    public struct User: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResponseMessage }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .fragment(IOSChinaMessageFragment.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMessageContainerFragment.User.self,
        IOSChinaMessageFragment.self
      ] }

      /// Response message description
      public var details: String? { __data["details"] }
      /// Field name for which response message is passed
      public var field: String? { __data["field"] }
      /// Response message id
      public var id: String? { __data["id"] }
      /// Response message for the field
      public var message: String? { __data["message"] }

      public struct Fragments: FragmentContainer {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        public var iOSChinaMessageFragment: IOSChinaMessageFragment { _toFragment() }
      }
    }
  }

}