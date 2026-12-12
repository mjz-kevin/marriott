// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  /// Represents the category and sub-category codes associated with a specific service request.
  struct HotelOpsCreateStayServiceInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      categoryCode: GraphQLNullable<GraphQLEnum<HotelOpsStayServiceCategoryType>> = nil,
      serviceCode: GraphQLNullable<GraphQLEnum<HotelOpsStayServiceCategoryType>> = nil
    ) {
      __data = InputDict([
        "categoryCode": categoryCode,
        "serviceCode": serviceCode
      ])
    }

    /// The code representing the category of the service request.
    public var categoryCode: GraphQLNullable<GraphQLEnum<HotelOpsStayServiceCategoryType>> {
      get { __data["categoryCode"] }
      set { __data["categoryCode"] = newValue }
    }

    /// The code representing the sub-category of the service request.
    public var serviceCode: GraphQLNullable<GraphQLEnum<HotelOpsStayServiceCategoryType>> {
      get { __data["serviceCode"] }
      set { __data["serviceCode"] = newValue }
    }
  }

}