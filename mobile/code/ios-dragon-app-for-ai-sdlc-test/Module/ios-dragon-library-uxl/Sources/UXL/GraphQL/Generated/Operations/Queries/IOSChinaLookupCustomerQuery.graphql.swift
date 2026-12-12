// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaLookupCustomerQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaLookupCustomerQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaLookupCustomerQuery($input: LookupCustomerProfilesInput!) { lookupCustomerProfiles(input: $input) { __typename ...iOSChinaUXLResponseStatusFragment } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var input: LookupCustomerProfilesInput

    public init(input: LookupCustomerProfilesInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("lookupCustomerProfiles", LookupCustomerProfiles?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaLookupCustomerQuery.Data.self
      ] }

      /// To lookup Customer profiles
      public var lookupCustomerProfiles: LookupCustomerProfiles? { __data["lookupCustomerProfiles"] }

      public init(
        lookupCustomerProfiles: LookupCustomerProfiles? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Query.typename,
          "lookupCustomerProfiles": lookupCustomerProfiles._fieldData,
        ])
      }

      /// LookupCustomerProfiles
      ///
      /// Parent Type: `LookupCustomerProfilesResponse`
      nonisolated public struct LookupCustomerProfiles: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.LookupCustomerProfilesResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsResponseStatus.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaLookupCustomerQuery.Data.LookupCustomerProfiles.self
        ] }

        public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

        public init(
          __typename: String
        ) {
          self.init(unsafelyWithData: [
            "__typename": __typename,
          ])
        }

        /// LookupCustomerProfiles.AsResponseStatus
        ///
        /// Parent Type: `ResponseStatus`
        nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaLookupCustomerQuery.Data.LookupCustomerProfiles
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaUXLResponseStatusFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaLookupCustomerQuery.Data.LookupCustomerProfiles.self,
            IOSChinaLookupCustomerQuery.Data.LookupCustomerProfiles.AsResponseStatus.self,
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