// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaGenerateAccountOTPQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaGenerateAccountOTPQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaGenerateAccountOTPQuery($input: GenerateAccountOneTimePasswordInput!) { generateAccountOneTimePassword(input: $input) { __typename ... on GenerateAccountOneTimePasswordSuccessResponse { emailAddress phoneNumber transactionId } ...iOSChinaUXLResponseStatusFragment } }"#,
        fragments: [IOSChinaResponseMessageFragment.self, IOSChinaUXLResponseStatusFragment.self]
      ))

    public var input: GenerateAccountOneTimePasswordInput

    public init(input: GenerateAccountOneTimePasswordInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("generateAccountOneTimePassword", GenerateAccountOneTimePassword?.self, arguments: ["input": .variable("input")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaGenerateAccountOTPQuery.Data.self
      ] }

      /// For third party and direct channels, verifies if the provided phone/email is already associated to any existing account and if not then generates an OTP only for phone. 
      public var generateAccountOneTimePassword: GenerateAccountOneTimePassword? { __data["generateAccountOneTimePassword"] }

      public init(
        generateAccountOneTimePassword: GenerateAccountOneTimePassword? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Query.typename,
          "generateAccountOneTimePassword": generateAccountOneTimePassword._fieldData,
        ])
      }

      /// GenerateAccountOneTimePassword
      ///
      /// Parent Type: `GenerateAccountOneTimePasswordResponse`
      nonisolated public struct GenerateAccountOneTimePassword: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Unions.GenerateAccountOneTimePasswordResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .inlineFragment(AsGenerateAccountOneTimePasswordSuccessResponse.self),
          .inlineFragment(AsResponseStatus.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaGenerateAccountOTPQuery.Data.GenerateAccountOneTimePassword.self
        ] }

        public var asGenerateAccountOneTimePasswordSuccessResponse: AsGenerateAccountOneTimePasswordSuccessResponse? { _asInlineFragment() }
        public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

        public init(
          __typename: String
        ) {
          self.init(unsafelyWithData: [
            "__typename": __typename,
          ])
        }

        /// GenerateAccountOneTimePassword.AsGenerateAccountOneTimePasswordSuccessResponse
        ///
        /// Parent Type: `GenerateAccountOneTimePasswordSuccessResponse`
        nonisolated public struct AsGenerateAccountOneTimePasswordSuccessResponse: UXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaGenerateAccountOTPQuery.Data.GenerateAccountOneTimePassword
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.GenerateAccountOneTimePasswordSuccessResponse }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("emailAddress", String?.self),
            .field("phoneNumber", String?.self),
            .field("transactionId", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGenerateAccountOTPQuery.Data.GenerateAccountOneTimePassword.self,
            IOSChinaGenerateAccountOTPQuery.Data.GenerateAccountOneTimePassword.AsGenerateAccountOneTimePasswordSuccessResponse.self
          ] }

          /// Email address associated with a specific consumer profile
          public var emailAddress: String? { __data["emailAddress"] }
          /// Phone number associated with a specific consumer profile, for which OTP has been generated
          public var phoneNumber: String? { __data["phoneNumber"] }
          /// Transaction ID, to be echoed back in /otp APIs
          public var transactionId: String? { __data["transactionId"] }

          public init(
            emailAddress: String? = nil,
            phoneNumber: String? = nil,
            transactionId: String? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": UXLGraph.Objects.GenerateAccountOneTimePasswordSuccessResponse.typename,
              "emailAddress": emailAddress,
              "phoneNumber": phoneNumber,
              "transactionId": transactionId,
            ])
          }
        }

        /// GenerateAccountOneTimePassword.AsResponseStatus
        ///
        /// Parent Type: `ResponseStatus`
        nonisolated public struct AsResponseStatus: UXLGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaGenerateAccountOTPQuery.Data.GenerateAccountOneTimePassword
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Interfaces.ResponseStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .fragment(IOSChinaUXLResponseStatusFragment.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGenerateAccountOTPQuery.Data.GenerateAccountOneTimePassword.self,
            IOSChinaGenerateAccountOTPQuery.Data.GenerateAccountOneTimePassword.AsResponseStatus.self,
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