// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaPropertyPoliciesQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaPropertyPoliciesQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaPropertyPoliciesQuery($marshaCode: ID!) { property(id: $marshaCode) { __typename policies { __typename checkInTime checkOutTime petsAllowed petsPolicyDescription petsPolicyDetails { __typename refundableFee nonRefundableFee numberAllowed additionalPetFee maxWeight } } } }"#
      ))

    public var marshaCode: ID

    public init(marshaCode: ID) {
      self.marshaCode = marshaCode
    }

    @_spi(Unsafe) public var __variables: Variables? { ["marshaCode": marshaCode] }

    public struct Data: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("property", Property?.self, arguments: ["id": .variable("marshaCode")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyPoliciesQuery.Data.self
      ] }

      /// Retrieve data on a single property
      public var property: Property? { __data["property"] }

      /// Property
      ///
      /// Parent Type: `Property`
      public struct Property: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("policies", Policies?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyPoliciesQuery.Data.Property.self
        ] }

        /// Policies in place at the property
        public var policies: Policies? { __data["policies"] }

        /// Property.Policies
        ///
        /// Parent Type: `PropertyPolicies`
        public struct Policies: UXLCommonGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyPolicies }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("checkInTime", String?.self),
            .field("checkOutTime", String?.self),
            .field("petsAllowed", Bool?.self),
            .field("petsPolicyDescription", String?.self),
            .field("petsPolicyDetails", [PetsPolicyDetail?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyPoliciesQuery.Data.Property.Policies.self
          ] }

          /// Check-in time
          public var checkInTime: String? { __data["checkInTime"] }
          /// Check-out time
          public var checkOutTime: String? { __data["checkOutTime"] }
          /// Are pets allowed on this property?
          public var petsAllowed: Bool? { __data["petsAllowed"] }
          /// Pets policy description
          public var petsPolicyDescription: String? { __data["petsPolicyDescription"] }
          /// Pets policy details
          public var petsPolicyDetails: [PetsPolicyDetail?]? { __data["petsPolicyDetails"] }

          /// Property.Policies.PetsPolicyDetail
          ///
          /// Parent Type: `PropertyPetsPolicyDetails`
          public struct PetsPolicyDetail: UXLCommonGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyPetsPolicyDetails }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("refundableFee", Double?.self),
              .field("nonRefundableFee", Double?.self),
              .field("numberAllowed", Int?.self),
              .field("additionalPetFee", Double?.self),
              .field("maxWeight", Int?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaPropertyPoliciesQuery.Data.Property.Policies.PetsPolicyDetail.self
            ] }

            /// Refundable fee
            public var refundableFee: Double? { __data["refundableFee"] }
            /// Non-refundable fee
            public var nonRefundableFee: Double? { __data["nonRefundableFee"] }
            /// Number of pets allowed
            public var numberAllowed: Int? { __data["numberAllowed"] }
            /// Additional fee per pet
            public var additionalPetFee: Double? { __data["additionalPetFee"] }
            /// Maximum weight of pet allowed
            public var maxWeight: Int? { __data["maxWeight"] }
          }
        }
      }
    }
  }

}