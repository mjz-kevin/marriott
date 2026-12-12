// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaLoyaltyResponseStatusFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaLoyaltyResponseStatusFragment on ResponseStatus { __typename code httpStatus }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String.self),
      .field("httpStatus", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaLoyaltyResponseStatusFragment.self
    ] }

    /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
    public var code: String { __data["code"] }
    /// httpStatus code like 422
    public var httpStatus: Int? { __data["httpStatus"] }
  }

}