// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMutateUserPersonalInformationMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMutateUserPersonalInformationMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMutateUserPersonalInformationMutation($payload: UpdateCustomerPersonalInformationInput!) { updateCustomerPersonalInformation(input: $payload) { __typename personalInformation { __typename birthday preferredLanguage { __typename code } } status { __typename ...iOSChinaLoyaltyResponseStatusFragment } } }"#,
        fragments: [IOSChinaLoyaltyResponseStatusFragment.self]
      ))

    public var payload: UpdateCustomerPersonalInformationInput

    public init(payload: UpdateCustomerPersonalInformationInput) {
      self.payload = payload
    }

    @_spi(Unsafe) public var __variables: Variables? { ["payload": payload] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("updateCustomerPersonalInformation", UpdateCustomerPersonalInformation?.self, arguments: ["input": .variable("payload")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMutateUserPersonalInformationMutation.Data.self
      ] }

      /// Update customer's personal information only birthday and preferred language currently allowed
      public var updateCustomerPersonalInformation: UpdateCustomerPersonalInformation? { __data["updateCustomerPersonalInformation"] }

      /// UpdateCustomerPersonalInformation
      ///
      /// Parent Type: `UpdateCustomerPersonalInformationResponse`
      public struct UpdateCustomerPersonalInformation: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.UpdateCustomerPersonalInformationResponse }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("personalInformation", PersonalInformation?.self),
          .field("status", [Status?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMutateUserPersonalInformationMutation.Data.UpdateCustomerPersonalInformation.self
        ] }

        /// Personal information attributes
        public var personalInformation: PersonalInformation? { __data["personalInformation"] }
        /// Error or success status
        public var status: [Status?]? { __data["status"] }

        /// UpdateCustomerPersonalInformation.PersonalInformation
        ///
        /// Parent Type: `UpdatedCustomerPersonalInformation`
        public struct PersonalInformation: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.UpdatedCustomerPersonalInformation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("birthday", String?.self),
            .field("preferredLanguage", PreferredLanguage?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMutateUserPersonalInformationMutation.Data.UpdateCustomerPersonalInformation.PersonalInformation.self
          ] }

          /// Date of birth MM-DD
          public var birthday: String? { __data["birthday"] }
          /// Preferred language
          public var preferredLanguage: PreferredLanguage? { __data["preferredLanguage"] }

          /// UpdateCustomerPersonalInformation.PersonalInformation.PreferredLanguage
          ///
          /// Parent Type: `Lookup`
          public struct PreferredLanguage: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("code", String.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateUserPersonalInformationMutation.Data.UpdateCustomerPersonalInformation.PersonalInformation.PreferredLanguage.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
          }
        }

        /// UpdateCustomerPersonalInformation.Status
        ///
        /// Parent Type: `UpdateCustomerPersonalInformationStatus`
        public struct Status: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.UpdateCustomerPersonalInformationStatus }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsResponseStatus.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMutateUserPersonalInformationMutation.Data.UpdateCustomerPersonalInformation.Status.self
          ] }

          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

          /// UpdateCustomerPersonalInformation.Status.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateUserPersonalInformationMutation.Data.UpdateCustomerPersonalInformation.Status
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaLoyaltyResponseStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateUserPersonalInformationMutation.Data.UpdateCustomerPersonalInformation.Status.self,
              IOSChinaMutateUserPersonalInformationMutation.Data.UpdateCustomerPersonalInformation.Status.AsResponseStatus.self,
              IOSChinaLoyaltyResponseStatusFragment.self
            ] }

            /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
            public var code: String { __data["code"] }
            /// httpStatus code like 422
            public var httpStatus: Int? { __data["httpStatus"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaLoyaltyResponseStatusFragment: IOSChinaLoyaltyResponseStatusFragment { _toFragment() }
            }
          }
        }
      }
    }
  }

}