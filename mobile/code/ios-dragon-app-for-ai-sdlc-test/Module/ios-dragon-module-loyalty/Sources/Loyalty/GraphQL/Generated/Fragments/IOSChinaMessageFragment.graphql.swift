// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMessageFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaMessageFragment on ResponseMessage { __typename details field id message }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResponseMessage }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("details", String?.self),
      .field("field", String?.self),
      .field("id", String?.self),
      .field("message", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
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
  }

}