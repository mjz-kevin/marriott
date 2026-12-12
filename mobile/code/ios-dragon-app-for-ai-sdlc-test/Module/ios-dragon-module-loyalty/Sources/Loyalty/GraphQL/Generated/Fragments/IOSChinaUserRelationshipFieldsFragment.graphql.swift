// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct IOSChinaUserRelationshipFieldsFragment: LoyaltyUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaUserRelationshipFieldsFragment on PartnerRelationshipConnection { __typename associations { __typename ritzCarltonClubMember { __typename relationshipId associationCode associationType } franchiseOwner { __typename relationshipId associationCode associationType } } residence { __typename relationshipId relationshipType type status } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.PartnerRelationshipConnection }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("associations", Associations?.self),
      .field("residence", Residence?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaUserRelationshipFieldsFragment.self
    ] }

    /// Non-Cobrand Associations
    public var associations: Associations? { __data["associations"] }
    /// Residence owner
    public var residence: Residence? { __data["residence"] }

    /// Associations
    ///
    /// Parent Type: `AssociationPartnerRelationshipByType`
    public struct Associations: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.AssociationPartnerRelationshipByType }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("ritzCarltonClubMember", RitzCarltonClubMember?.self),
        .field("franchiseOwner", FranchiseOwner?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaUserRelationshipFieldsFragment.Associations.self
      ] }

      public var ritzCarltonClubMember: RitzCarltonClubMember? { __data["ritzCarltonClubMember"] }
      public var franchiseOwner: FranchiseOwner? { __data["franchiseOwner"] }

      /// Associations.RitzCarltonClubMember
      ///
      /// Parent Type: `AssociationPartnerRelationship`
      public struct RitzCarltonClubMember: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.AssociationPartnerRelationship }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("relationshipId", String?.self),
          .field("associationCode", String?.self),
          .field("associationType", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaUserRelationshipFieldsFragment.Associations.RitzCarltonClubMember.self
        ] }

        /// The Relationship Id maintained within marriott landscape
        public var relationshipId: String? { __data["relationshipId"] }
        /// Code to identify the association
        public var associationCode: String? { __data["associationCode"] }
        /// Code to identify the type of association
        public var associationType: String? { __data["associationType"] }
      }

      /// Associations.FranchiseOwner
      ///
      /// Parent Type: `AssociationPartnerRelationship`
      public struct FranchiseOwner: LoyaltyUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.AssociationPartnerRelationship }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("relationshipId", String?.self),
          .field("associationCode", String?.self),
          .field("associationType", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaUserRelationshipFieldsFragment.Associations.FranchiseOwner.self
        ] }

        /// The Relationship Id maintained within marriott landscape
        public var relationshipId: String? { __data["relationshipId"] }
        /// Code to identify the association
        public var associationCode: String? { __data["associationCode"] }
        /// Code to identify the type of association
        public var associationType: String? { __data["associationType"] }
      }
    }

    /// Residence
    ///
    /// Parent Type: `ResidenceOwnerPartnerRelationship`
    public struct Residence: LoyaltyUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { LoyaltyUXLGraph.Objects.ResidenceOwnerPartnerRelationship }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("relationshipId", String?.self),
        .field("relationshipType", GraphQLEnum<LoyaltyUXLGraph.PartnerRelationshipType>?.self),
        .field("type", GraphQLEnum<LoyaltyUXLGraph.PartnerRelationshipResidenceOwnerType>?.self),
        .field("status", GraphQLEnum<LoyaltyUXLGraph.PartnerRelationshipResidenceOwnerStatus>?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaUserRelationshipFieldsFragment.Residence.self
      ] }

      /// The Relationship Id maintained within marriott landscape
      public var relationshipId: String? { __data["relationshipId"] }
      /// The type or the establishment to which the consumer has relation with
      public var relationshipType: GraphQLEnum<LoyaltyUXLGraph.PartnerRelationshipType>? { __data["relationshipType"] }
      /// Residence Owner Type
      public var type: GraphQLEnum<LoyaltyUXLGraph.PartnerRelationshipResidenceOwnerType>? { __data["type"] }
      /// Residence Owner Status
      public var status: GraphQLEnum<LoyaltyUXLGraph.PartnerRelationshipResidenceOwnerStatus>? { __data["status"] }
    }
  }

}