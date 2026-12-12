// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// feature Customer PersonalInfo Preference and customerId
  struct SaveCustomerPreferencePersonalInfoInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: ID,
      preferredName: GraphQLNullable<String> = nil,
      partner: GraphQLNullable<String> = nil,
      pets: GraphQLNullable<[CustomerPreferencePersonalInfoPetInput?]> = nil,
      children: GraphQLNullable<[CustomerPreferencePersonalInfoChildrenInput]> = nil,
      industryOccupation: GraphQLNullable<GraphQLEnum<CustomerPreferencePersonalInfoIndustryOccupationOptionsCodes>> = nil
    ) {
      __data = InputDict([
        "customerId": customerId,
        "preferredName": preferredName,
        "partner": partner,
        "pets": pets,
        "children": children,
        "industryOccupation": industryOccupation
      ])
    }

    /// customerId for which feature needs to be added
    public var customerId: ID {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    /// customer feature type partner and value details
    public var preferredName: GraphQLNullable<String> {
      get { __data["preferredName"] }
      set { __data["preferredName"] = newValue }
    }

    /// customer feature type partner and value details
    public var partner: GraphQLNullable<String> {
      get { __data["partner"] }
      set { __data["partner"] = newValue }
    }

    /// customer feature type pets and value details
    public var pets: GraphQLNullable<[CustomerPreferencePersonalInfoPetInput?]> {
      get { __data["pets"] }
      set { __data["pets"] = newValue }
    }

    /// customer feature type children and value details
    public var children: GraphQLNullable<[CustomerPreferencePersonalInfoChildrenInput]> {
      get { __data["children"] }
      set { __data["children"] = newValue }
    }

    /// customer feature type industry-occupation and value details
    public var industryOccupation: GraphQLNullable<GraphQLEnum<CustomerPreferencePersonalInfoIndustryOccupationOptionsCodes>> {
      get { __data["industryOccupation"] }
      set { __data["industryOccupation"] = newValue }
    }
  }

}