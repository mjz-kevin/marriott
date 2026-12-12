// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Feature Ambassador Preference details and customerId
  struct SaveCustomerPreferenceAmbassadorInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: ID,
      contactMethod: GraphQLNullable<GraphQLEnum<CustomerPreferenceAmbassadorContactMethodOptionsCodes>> = nil,
      bestContactTime: GraphQLNullable<[GraphQLEnum<CustomerPreferenceAmbassadorContactTimeOptionsCodes>]> = nil,
      favoriteBusinessBrands: GraphQLNullable<[GraphQLEnum<BrandCodes>]> = nil,
      favoriteLeisureBrands: GraphQLNullable<[GraphQLEnum<BrandCodes>]> = nil
    ) {
      __data = InputDict([
        "customerId": customerId,
        "contactMethod": contactMethod,
        "bestContactTime": bestContactTime,
        "favoriteBusinessBrands": favoriteBusinessBrands,
        "favoriteLeisureBrands": favoriteLeisureBrands
      ])
    }

    /// customerId for which feature needs to be added
    public var customerId: ID {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    /// customer feature type contact-method and value details
    public var contactMethod: GraphQLNullable<GraphQLEnum<CustomerPreferenceAmbassadorContactMethodOptionsCodes>> {
      get { __data["contactMethod"] }
      set { __data["contactMethod"] = newValue }
    }

    /// customer feature type bestContactTime and value details
    public var bestContactTime: GraphQLNullable<[GraphQLEnum<CustomerPreferenceAmbassadorContactTimeOptionsCodes>]> {
      get { __data["bestContactTime"] }
      set { __data["bestContactTime"] = newValue }
    }

    /// customer feature type favorite-business-brands and value details
    public var favoriteBusinessBrands: GraphQLNullable<[GraphQLEnum<BrandCodes>]> {
      get { __data["favoriteBusinessBrands"] }
      set { __data["favoriteBusinessBrands"] = newValue }
    }

    /// customer feature type favorite-leisure-brands and value details
    public var favoriteLeisureBrands: GraphQLNullable<[GraphQLEnum<BrandCodes>]> {
      get { __data["favoriteLeisureBrands"] }
      set { __data["favoriteLeisureBrands"] = newValue }
    }
  }

}