// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaAemContentByQueryNameQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaAemContentByQueryNameQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaAemContentByQueryNameQuery($input: AemContentByQueryNameInput!) { content { __typename aemContentByQueryName(input: $input) { __typename ... on AemContentByQueryNameResponseSuccess { content } ...iOSChinaUXLResponseStatusFragment } } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var input: AemContentByQueryNameInput

    public init(input: AemContentByQueryNameInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("content", Content.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaAemContentByQueryNameQuery.Data.self
      ] }

      /// content management related queries
      public var content: Content { __data["content"] }

      public init(
        content: Content
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Query.typename,
          "content": content._fieldData,
        ])
      }

      /// Content
      ///
      /// Parent Type: `ContentQuery`
      nonisolated public struct Content: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.ContentQuery }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("aemContentByQueryName", AemContentByQueryName.self, arguments: ["input": .variable("input")]),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaAemContentByQueryNameQuery.Data.Content.self
        ] }

        public var aemContentByQueryName: AemContentByQueryName { __data["aemContentByQueryName"] }

        public init(
          aemContentByQueryName: AemContentByQueryName
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.ContentQuery.typename,
            "aemContentByQueryName": aemContentByQueryName._fieldData,
          ])
        }

        /// Content.AemContentByQueryName
        ///
        /// Parent Type: `AemContentByQueryNameResponse`
        nonisolated public struct AemContentByQueryName: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.AemContentByQueryNameResponse }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsAemContentByQueryNameResponseSuccess.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaAemContentByQueryNameQuery.Data.Content.AemContentByQueryName.self
          ] }

          public var asAemContentByQueryNameResponseSuccess: AsAemContentByQueryNameResponseSuccess? { _asInlineFragment() }
          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          public init(
            __typename: String
          ) {
            self.init(unsafelyWithData: [
              "__typename": __typename,
            ])
          }

          /// Content.AemContentByQueryName.AsAemContentByQueryNameResponseSuccess
          ///
          /// Parent Type: `AemContentByQueryNameResponseSuccess`
          nonisolated public struct AsAemContentByQueryNameResponseSuccess: UXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaAemContentByQueryNameQuery.Data.Content.AemContentByQueryName
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.AemContentByQueryNameResponseSuccess }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("content", UXLGraph.JSON?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaAemContentByQueryNameQuery.Data.Content.AemContentByQueryName.self,
              IOSChinaAemContentByQueryNameQuery.Data.Content.AemContentByQueryName.AsAemContentByQueryNameResponseSuccess.self
            ] }

            public var content: UXLGraph.JSON? { __data["content"] }

            public init(
              content: UXLGraph.JSON? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.AemContentByQueryNameResponseSuccess.typename,
                "content": content,
              ])
            }
          }

          /// Content.AemContentByQueryName.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaAemContentByQueryNameQuery.Data.Content.AemContentByQueryName
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaUXLResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaAemContentByQueryNameQuery.Data.Content.AemContentByQueryName.self,
              IOSChinaAemContentByQueryNameQuery.Data.Content.AemContentByQueryName.AsResponseStatus.self,
              IOSChinaUXLResponseStatusFragment.self
            ] }

            /// Name of the status - Not found, Unprocessable entity
            public var code: String { __data["code"] }
            /// httpStatus code like 422, 412
            public var httpStatus: Int? { __data["httpStatus"] }
            /// Response message from API response
            public var messages: [Message] { __data["messages"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaUXLResponseStatusFragment: IOSChinaUXLResponseStatusFragment { _toFragment() }
            }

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

            public typealias Message = IOSChinaUXLResponseStatusFragment.Message
          }
        }
      }
    }
  }

}