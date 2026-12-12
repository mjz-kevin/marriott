// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaPropertyAttributesQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaPropertyAttributesQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaPropertyAttributesQuery($marshaCode: ID!) { property(id: $marshaCode) { __typename ... on Hotel { attributes { __typename attribute attributeCategory description fee feeDetails { __typename amount { __typename currency amount decimalPoint } description } groupId groupName name type { __typename code description } } } } }"#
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
        IOSChinaPropertyAttributesQuery.Data.self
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
          .inlineFragment(AsHotel.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyAttributesQuery.Data.Property.self
        ] }

        public var asHotel: AsHotel? { _asInlineFragment() }

        /// Property.AsHotel
        ///
        /// Parent Type: `Hotel`
        public struct AsHotel: UXLCommonGraph.InlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaPropertyAttributesQuery.Data.Property
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Hotel }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("attributes", [Attribute?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyAttributesQuery.Data.Property.self,
            IOSChinaPropertyAttributesQuery.Data.Property.AsHotel.self
          ] }

          /// Attributes of the property
          public var attributes: [Attribute?]? { __data["attributes"] }

          /// Property.AsHotel.Attribute
          ///
          /// Parent Type: `PropertyAttribute`
          public struct Attribute: UXLCommonGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyAttribute }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("attribute", String?.self),
              .field("attributeCategory", String?.self),
              .field("description", String?.self),
              .field("fee", Double?.self),
              .field("feeDetails", FeeDetails?.self),
              .field("groupId", String?.self),
              .field("groupName", String?.self),
              .field("name", String?.self),
              .field("type", Type_SelectionSet?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaPropertyAttributesQuery.Data.Property.AsHotel.Attribute.self
            ] }

            /// Property attribute value
            public var attribute: String? { __data["attribute"] }
            /// Property attribute category
            public var attributeCategory: String? { __data["attributeCategory"] }
            /// Property attribute description
            public var description: String? { __data["description"] }
            /// The fee associated with this attribute
            public var fee: Double? { __data["fee"] }
            /// Details of any associated fees
            public var feeDetails: FeeDetails? { __data["feeDetails"] }
            /// Group identifier
            public var groupId: String? { __data["groupId"] }
            /// Group name
            public var groupName: String? { __data["groupName"] }
            /// Property attribute name
            public var name: String? { __data["name"] }
            /// Property attribute type
            public var type: Type_SelectionSet? { __data["type"] }

            /// Property.AsHotel.Attribute.FeeDetails
            ///
            /// Parent Type: `FeeDetails`
            public struct FeeDetails: UXLCommonGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.FeeDetails }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("amount", Amount?.self),
                .field("description", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaPropertyAttributesQuery.Data.Property.AsHotel.Attribute.FeeDetails.self
              ] }

              /// Amount required for this fee
              public var amount: Amount? { __data["amount"] }
              /// Fee description
              public var description: String? { __data["description"] }

              /// Property.AsHotel.Attribute.FeeDetails.Amount
              ///
              /// Parent Type: `MonetaryAmount`
              public struct Amount: UXLCommonGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.MonetaryAmount }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("currency", String.self),
                  .field("amount", UXLCommonGraph.BigInt?.self),
                  .field("decimalPoint", Int?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaPropertyAttributesQuery.Data.Property.AsHotel.Attribute.FeeDetails.Amount.self
                ] }

                /// Currency for the value
                public var currency: String { __data["currency"] }
                /// Big Value
                public var amount: UXLCommonGraph.BigInt? { __data["amount"] }
                /// Number of decimal points to apply to the value
                public var decimalPoint: Int? { __data["decimalPoint"] }
              }
            }

            /// Property.AsHotel.Attribute.Type_SelectionSet
            ///
            /// Parent Type: `Lookup`
            public struct Type_SelectionSet: UXLCommonGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String.self),
                .field("description", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaPropertyAttributesQuery.Data.Property.AsHotel.Attribute.Type_SelectionSet.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }
            }
          }
        }
      }
    }
  }

}