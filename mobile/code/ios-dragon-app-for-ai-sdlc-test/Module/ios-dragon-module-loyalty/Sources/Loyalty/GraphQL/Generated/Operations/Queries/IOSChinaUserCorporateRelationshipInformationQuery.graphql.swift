// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaUserCorporateRelationshipInformationQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaUserCorporateRelationshipInformation"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaUserCorporateRelationshipInformation($customerId: ID!) { customer(id: $customerId) { __typename qualifiedRateValidation { __typename ... on QualifiedRateValidation { corporate @contentError { __typename ... on QrvCorporateParticipant { corporatePartner @contentError { __typename ... on QrvCorporatePartner { companyName emailDomainValidated } ...iOSChinaStatusFragment } } } } } } }"#,
        fragments: [IOSChinaErrorMessageFragment.self, IOSChinaMessageContainerFragment.self, IOSChinaMessageFragment.self, IOSChinaStatusFragment.self, IOSChinaWarningFieldsFragment.self, IOSChinaWarningMessageFragment.self]
      ))

    public var customerId: ID

    public init(customerId: ID) {
      self.customerId = customerId
    }

    @_spi(Unsafe) public var __variables: Variables? { ["customerId": customerId] }

    public struct Data: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customer", Customer.self, arguments: ["id": .variable("customerId")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaUserCorporateRelationshipInformationQuery.Data.self
      ] }

      /// Retrieve a single customer's full information by ID or from bearer token
      public var customer: Customer { __data["customer"] }

      /// Customer
      ///
      /// Parent Type: `Customer`
      public struct Customer: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.Customer }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("qualifiedRateValidation", QualifiedRateValidation?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.self
        ] }

        /// qrv properties of customer
        public var qualifiedRateValidation: QualifiedRateValidation? { __data["qualifiedRateValidation"] }

        /// Customer.QualifiedRateValidation
        ///
        /// Parent Type: `QualifiedRateValidation`
        public struct QualifiedRateValidation: LoyaltyUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.QualifiedRateValidation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("corporate", Corporate?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.self
          ] }

          public var corporate: Corporate? { __data["corporate"] }

          /// Customer.QualifiedRateValidation.Corporate
          ///
          /// Parent Type: `QrvCorporateResponse`
          public struct Corporate: LoyaltyUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.QrvCorporateResponse }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .inlineFragment(AsQrvCorporateParticipant.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Corporate.self
            ] }

            public var asQrvCorporateParticipant: AsQrvCorporateParticipant? { _asInlineFragment() }

            /// Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant
            ///
            /// Parent Type: `QrvCorporateParticipant`
            public struct AsQrvCorporateParticipant: LoyaltyUXLGraph.InlineFragment {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public typealias RootEntityType = IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Corporate
              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.QrvCorporateParticipant }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("corporatePartner", CorporatePartner.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Corporate.self,
                IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant.self
              ] }

              public var corporatePartner: CorporatePartner { __data["corporatePartner"] }

              /// Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant.CorporatePartner
              ///
              /// Parent Type: `QrvCorporatePartnerResponse`
              public struct CorporatePartner: LoyaltyUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Unions.QrvCorporatePartnerResponse }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .inlineFragment(AsQrvCorporatePartner.self),
                  .inlineFragment(AsResponseStatus.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant.CorporatePartner.self
                ] }

                public var asQrvCorporatePartner: AsQrvCorporatePartner? { _asInlineFragment() }
                public var asResponseStatus: AsResponseStatus? { _asInlineFragment() }

                /// Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant.CorporatePartner.AsQrvCorporatePartner
                ///
                /// Parent Type: `QrvCorporatePartner`
                public struct AsQrvCorporatePartner: LoyaltyUXLGraph.InlineFragment {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public typealias RootEntityType = IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant.CorporatePartner
                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.QrvCorporatePartner }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .field("companyName", String.self),
                    .field("emailDomainValidated", Bool.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant.CorporatePartner.self,
                    IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant.CorporatePartner.AsQrvCorporatePartner.self
                  ] }

                  public var companyName: String { __data["companyName"] }
                  public var emailDomainValidated: Bool { __data["emailDomainValidated"] }
                }

                /// Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant.CorporatePartner.AsResponseStatus
                ///
                /// Parent Type: `ResponseStatus`
                public struct AsResponseStatus: LoyaltyUXLGraph.InlineFragment {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public typealias RootEntityType = IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant.CorporatePartner
                  @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Interfaces.ResponseStatus }
                  @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                    .fragment(IOSChinaStatusFragment.self),
                  ] }
                  @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                    IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant.CorporatePartner.self,
                    IOSChinaUserCorporateRelationshipInformationQuery.Data.Customer.QualifiedRateValidation.Corporate.AsQrvCorporateParticipant.CorporatePartner.AsResponseStatus.self,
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
              }
            }
          }
        }
      }
    }
  }

}