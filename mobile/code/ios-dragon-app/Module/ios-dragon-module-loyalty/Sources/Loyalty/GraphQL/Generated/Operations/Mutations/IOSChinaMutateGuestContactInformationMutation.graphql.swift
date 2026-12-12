// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaMutateGuestContactInformationMutation: GraphQLMutation {
    public static let operationName: String = "iOSChinaMutateGuestContactInformationMutation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"mutation iOSChinaMutateGuestContactInformationMutation($input: HrtUpdateCustomerContactInformationInput!) { highRiskTransaction { __typename updateCustomerContactInformation(input: $input) { __typename ... on HrtUpdateCustomerContactInformationSuccessResponse { contactInformation { __typename phones { __typename country { __typename code } number type { __typename code } } emails { __typename address primary } addresses { __typename type address { __typename line1 line2 city stateProvince country { __typename code } postalCode } } } } ...iOSChinaStatusFragment ...iOSChinaElevatedTokenRequiredErrorFragment } } }"#,
        fragments: [IOSChinaElevatedTokenRequiredErrorFragment.self, IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var input: HrtUpdateCustomerContactInformationInput

    public init(input: HrtUpdateCustomerContactInformationInput) {
      self.input = input
    }

    @_spi(Unsafe) public var __variables: Variables? { ["input": input] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Mutation }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("highRiskTransaction", HighRiskTransaction?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaMutateGuestContactInformationMutation.Data.self
      ] }

      /// High Risk Transaction
      public var highRiskTransaction: HighRiskTransaction? { __data["highRiskTransaction"] }

      /// HighRiskTransaction
      ///
      /// Parent Type: `HighRiskTransactionMutation`
      public struct HighRiskTransaction: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.HighRiskTransactionMutation }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("updateCustomerContactInformation", UpdateCustomerContactInformation?.self, arguments: ["input": .variable("input")]),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.self
        ] }

        /// Update customer contact information for Hrt
        public var updateCustomerContactInformation: UpdateCustomerContactInformation? { __data["updateCustomerContactInformation"] }

        /// HighRiskTransaction.UpdateCustomerContactInformation
        ///
        /// Parent Type: `HrtUpdateCustomerContactInformationResponse`
        public struct UpdateCustomerContactInformation: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.HrtUpdateCustomerContactInformationResponse }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .inlineFragment(AsHrtUpdateCustomerContactInformationSuccessResponse.self),
            .inlineFragment(AsResponseStatus.self),
            .inlineFragment(AsElevatedTokenRequiredError.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.self
          ] }

          public var asHrtUpdateCustomerContactInformationSuccessResponse: AsHrtUpdateCustomerContactInformationSuccessResponse? { _asInlineFragment() }
          public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }
          public var asElevatedTokenRequiredError: AsElevatedTokenRequiredError? { _asInlineFragment() }

          /// HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse
          ///
          /// Parent Type: `HrtUpdateCustomerContactInformationSuccessResponse`
          public struct AsHrtUpdateCustomerContactInformationSuccessResponse: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.HrtUpdateCustomerContactInformationSuccessResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("contactInformation", ContactInformation?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.self,
              IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.self
            ] }

            /// Contact information
            public var contactInformation: ContactInformation? { __data["contactInformation"] }

            /// HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation
            ///
            /// Parent Type: `CustomerContactInformation`
            public struct ContactInformation: LoyaltyUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerContactInformation }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("phones", [Phone?]?.self),
                .field("emails", [Email?]?.self),
                .field("addresses", [Address?]?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.self
              ] }

              /// Phone numbers
              public var phones: [Phone?]? { __data["phones"] }
              /// Email addresses
              public var emails: [Email?]? { __data["emails"] }
              /// Physical addresses
              public var addresses: [Address?]? { __data["addresses"] }

              /// HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Phone
              ///
              /// Parent Type: `CustomerPhone`
              public struct Phone: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerPhone }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("country", Country?.self),
                  .field("number", String?.self),
                  .field("type", Type_SelectionSet?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Phone.self
                ] }

                /// list of countries, to choose the code (prefix) number - ex: India - +91, Canada - +1
                public var country: Country? { __data["country"] }
                /// Phone number
                public var number: String? { __data["number"] }
                /// Type of the phone number
                public var type: Type_SelectionSet? { __data["type"] }

                /// HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Phone.Country
                ///
                /// Parent Type: `Lookup`
                public struct Country: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("code", String.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Phone.Country.self
                  ] }

                  /// Unique language-independent identifier
                  public var code: String { __data["code"] }
                }

                /// HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Phone.Type_SelectionSet
                ///
                /// Parent Type: `Lookup`
                public struct Type_SelectionSet: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("code", String.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Phone.Type_SelectionSet.self
                  ] }

                  /// Unique language-independent identifier
                  public var code: String { __data["code"] }
                }
              }

              /// HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Email
              ///
              /// Parent Type: `CustomerEmailAddress`
              public struct Email: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerEmailAddress }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("address", String.self),
                  .field("primary", Bool?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Email.self
                ] }

                /// Email address
                public var address: String { __data["address"] }
                /// Is this primary email address
                public var primary: Bool? { __data["primary"] }
              }

              /// HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Address
              ///
              /// Parent Type: `CustomerAddress`
              public struct Address: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerAddress }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("type", GraphQLEnum<LoyaltyUXLGraph.AddressType>?.self),
                  .field("address", Address?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Address.self
                ] }

                /// Address type - Home or Business - enum AddressType
                public var type: GraphQLEnum<LoyaltyUXLGraph.AddressType>? { __data["type"] }
                /// Address details
                public var address: Address? { __data["address"] }

                /// HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Address.Address
                ///
                /// Parent Type: `CustomerAddressDetails`
                public struct Address: LoyaltyUXLGraph.SelectionSet {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.CustomerAddressDetails }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("__typename", String.self),
                    .field("line1", String?.self),
                    .field("line2", String?.self),
                    .field("city", String?.self),
                    .field("stateProvince", String?.self),
                    .field("country", Country?.self),
                    .field("postalCode", String?.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Address.Address.self
                  ] }

                  /// First part of the address, for example, '10400 Fernwood Road'
                  public var line1: String? { __data["line1"] }
                  /// Second line for additional address information
                  public var line2: String? { __data["line2"] }
                  /// City
                  public var city: String? { __data["city"] }
                  /// State or province
                  public var stateProvince: String? { __data["stateProvince"] }
                  /// Country
                  public var country: Country? { __data["country"] }
                  /// Postal (Zip) code of customer
                  public var postalCode: String? { __data["postalCode"] }

                  /// HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Address.Address.Country
                  ///
                  /// Parent Type: `Lookup`
                  public struct Country: LoyaltyUXLGraph.SelectionSet {
                    @_spi(Unsafe) public let __data: DataDict
                    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Lookup }
                    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                      .field("__typename", String.self),
                      .field("code", String.self),
                    ] }
                    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                      IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.AsHrtUpdateCustomerContactInformationSuccessResponse.ContactInformation.Address.Address.Country.self
                    ] }

                    /// Unique language-independent identifier
                    public var code: String { __data["code"] }
                  }
                }
              }
            }
          }

          /// HighRiskTransaction.UpdateCustomerContactInformation.AsResponseStatus
          ///
          /// Parent Type: `ResponseStatus`
          public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaStatusFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.self,
              IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.AsResponseStatus.self,
              IOSChinaStatusFragment.self
            ] }

            /// Unique identifier for each error, for example: ENTITY-NOT-FOUND
            public var code: String { __data["code"] }
            /// httpStatus code like 422
            public var httpStatus: Int? { __data["httpStatus"] }
            /// Response message from API response
            public var messages: [Message] { __data["messages"] }
            /// Errors from MGP domain services
            public var errors: [Error_SelectionSet]? { __data["errors"] }
            /// DTT warnings
            public var warnings: [Warning]? { __data["warnings"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaStatusFragment: IOSChinaStatusFragment { _toFragment() }
            }

            public typealias Message = IOSChinaStatusFragment.Message

            public typealias Error_SelectionSet = IOSChinaStatusFragment.Error_SelectionSet

            public typealias Warning = IOSChinaStatusFragment.Warning
          }

          /// HighRiskTransaction.UpdateCustomerContactInformation.AsElevatedTokenRequiredError
          ///
          /// Parent Type: `ElevatedTokenRequiredError`
          public struct AsElevatedTokenRequiredError: LoyaltyUXLGraph.InlineFragment {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public typealias RootEntityType = IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation
            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ElevatedTokenRequiredError }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .fragment(IOSChinaElevatedTokenRequiredErrorFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.self,
              IOSChinaMutateGuestContactInformationMutation.Data.HighRiskTransaction.UpdateCustomerContactInformation.AsElevatedTokenRequiredError.self,
              IOSChinaElevatedTokenRequiredErrorFragment.self
            ] }

            /// Customer mailAddress
            public var emailAddress: String? { __data["emailAddress"] }
            /// Type of credentials for authentication
            public var mfaOptions: [String?]? { __data["mfaOptions"] }
            /// Customer Phone Numbers
            public var phones: [Phone?]? { __data["phones"] }
            /// Session id
            public var sessionId: String? { __data["sessionId"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaElevatedTokenRequiredErrorFragment: IOSChinaElevatedTokenRequiredErrorFragment { _toFragment() }
            }

            public typealias Phone = IOSChinaElevatedTokenRequiredErrorFragment.Phone
          }
        }
      }
    }
  }

}