// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  struct IOSChinaMobileKeyResponseStatusFragment: MobileKeyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaMobileKeyResponseStatusFragment on ResponseStatus { __typename code httpStatus }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { MobileKeyUXLGraph.Interfaces.ResponseStatus }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String.self),
      .field("httpStatus", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaMobileKeyResponseStatusFragment.self
    ] }

    /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
    public var code: String { __data["code"] }
    /// httpStatus code like 422
    public var httpStatus: Int? { __data["httpStatus"] }

    public init(
      __typename: String,
      code: String,
      httpStatus: Int? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": __typename,
        "code": code,
        "httpStatus": httpStatus,
      ])
    }
  }

}