// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaResponseMessageFragment: UXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaResponseMessageFragment on ResponseMessage { __typename id details field message type }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.ResponseMessage }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("id", String?.self),
      .field("details", String?.self),
      .field("field", String?.self),
      .field("message", String?.self),
      .field("type", String?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaResponseMessageFragment.self
    ] }

    /// Response message id
    public var id: String? { __data["id"] }
    /// Response message description
    public var details: String? { __data["details"] }
    /// Field name for which response message is passed
    public var field: String? { __data["field"] }
    /// Response message for the field
    public var message: String? { __data["message"] }
    /// Field type for which response message is passed
    public var type: String? { __data["type"] }

    public init(
      id: String? = nil,
      details: String? = nil,
      field: String? = nil,
      message: String? = nil,
      type: String? = nil
    ) {
      self.init(unsafelyWithData: [
        "__typename": UXLGraph.Objects.ResponseMessage.typename,
        "id": id,
        "details": details,
        "field": field,
        "message": message,
        "type": type,
      ])
    }
  }

}