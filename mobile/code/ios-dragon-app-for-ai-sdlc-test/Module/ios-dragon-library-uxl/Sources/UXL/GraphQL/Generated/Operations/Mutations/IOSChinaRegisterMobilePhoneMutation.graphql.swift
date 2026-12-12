// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaRegisterMobilePhoneMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaRegisterMobilePhoneMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaRegisterMobilePhoneMutation($input: RegisterMobilePhoneInput!) { registerMobilePhone(input: $input) { __typename isPhoneUpdated rewardsNumber status { __typename ...iOSChinaUXLResponseStatusFragment } } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var input: RegisterMobilePhoneInput

    public init(input: RegisterMobilePhoneInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("registerMobilePhone", RegisterMobilePhone?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaRegisterMobilePhoneMutation.Data.self
      ] }

      /// Register a mobile phone number to rewards number to receive OTP
      public var registerMobilePhone: RegisterMobilePhone? { __data["registerMobilePhone"] }

      public init(
        registerMobilePhone: RegisterMobilePhone? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Mutation.typename,
          "registerMobilePhone": registerMobilePhone._fieldData,
        ])
      }

      /// RegisterMobilePhone
      ///
      /// Parent Type: `RegisterMobilePhoneResponse`
      nonisolated public struct RegisterMobilePhone: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.RegisterMobilePhoneResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("isPhoneUpdated", Bool?.self),
          .field("rewardsNumber", String?.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaRegisterMobilePhoneMutation.Data.RegisterMobilePhone.self
        ] }

        /// Indicates whether the new phone number was registered
        public var isPhoneUpdated: Bool? { __data["isPhoneUpdated"] }
        /// Bonvoy account number
        public var rewardsNumber: String? { __data["rewardsNumber"] }
        /// Response Status
        public var status: [Status?]? { __data["status"] }

        public init(
          isPhoneUpdated: Bool? = nil,
          rewardsNumber: String? = nil,
          status: [Status?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.RegisterMobilePhoneResponse.typename,
            "isPhoneUpdated": isPhoneUpdated,
            "rewardsNumber": rewardsNumber,
            "status": status._fieldData,
          ])
        }

        /// RegisterMobilePhone.Status
        ///
        /// Parent Type: `RegisterMobilePhoneResponseStatus`
        nonisolated public struct Status: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.RegisterMobilePhoneResponseStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaRegisterMobilePhoneMutation.Data.RegisterMobilePhone.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          public init(
            __typename: String
          ) {
            self.init(unsafelyWithData: [
              "__typename": __typename,
            ])
          }

          /// RegisterMobilePhone.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaRegisterMobilePhoneMutation.Data.RegisterMobilePhone.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaUXLResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaRegisterMobilePhoneMutation.Data.RegisterMobilePhone.Status.self,
              IOSChinaRegisterMobilePhoneMutation.Data.RegisterMobilePhone.Status.AsResponseStatus.self,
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