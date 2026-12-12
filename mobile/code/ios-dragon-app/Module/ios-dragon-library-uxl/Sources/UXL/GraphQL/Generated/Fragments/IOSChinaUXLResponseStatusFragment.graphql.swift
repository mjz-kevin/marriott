// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaUXLResponseStatusFragment: UXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaUXLResponseStatusFragment on ResponseStatus { __typename code httpStatus messages { __typename user { __typename ...iOSChinaResponseMessageFragment } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("code", String.self),
      .field("httpStatus", Int?.self),
      .field("messages", [Message].self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaUXLResponseStatusFragment.self
    ] }

    /// Name of the status - Not found, Unprocessable entity
    public var code: String { __data["code"] }
    /// httpStatus code like 422, 412
    public var httpStatus: Int? { __data["httpStatus"] }
    /// Response message from API response
    public var messages: [Message] { __data["messages"] }

    public init(
      __typename: String,
      code: String,
      httpStatus: Int? = nil,
      messages: [Message]
    ) {
      self.init(unsafelyWithData: [
        "__typename": __typename,
        "code": code,
        "httpStatus": httpStatus,
        "messages": messages._fieldData,
      ])
    }

    /// Message
    ///
    /// Parent Type: `ResponseMessageContainer`
    nonisolated public struct Message: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.ResponseMessageContainer }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("user", User?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaUXLResponseStatusFragment.Message.self
      ] }

      /// User response message
      public var user: User? { __data["user"] }

      public init(
        user: User? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.ResponseMessageContainer.typename,
          "user": user._fieldData,
        ])
      }

      /// Message.User
      ///
      /// Parent Type: `ResponseMessage`
      nonisolated public struct User: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.ResponseMessage }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaResponseMessageFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaUXLResponseStatusFragment.Message.User.self,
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

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaResponseMessageFragment: IOSChinaResponseMessageFragment { _toFragment() }
        }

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
  }

}