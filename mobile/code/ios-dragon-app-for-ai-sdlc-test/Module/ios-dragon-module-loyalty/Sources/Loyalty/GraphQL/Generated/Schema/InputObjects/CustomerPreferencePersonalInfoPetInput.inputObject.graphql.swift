// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct CustomerPreferencePersonalInfoPetInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      petName: String,
      petType: GraphQLNullable<GraphQLEnum<CustomerPreferencePersonalInfoPetList>> = nil,
      travelsWithPet: GraphQLNullable<GraphQLEnum<CustomerPreferencePersonalInfoPetTravelOptionsCodes>> = nil
    ) {
      __data = InputDict([
        "petName": petName,
        "petType": petType,
        "travelsWithPet": travelsWithPet
      ])
    }

    /// Name of Pet
    public var petName: String {
      get { __data["petName"] }
      set { __data["petName"] = newValue }
    }

    /// Type of Pet
    public var petType: GraphQLNullable<GraphQLEnum<CustomerPreferencePersonalInfoPetList>> {
      get { __data["petType"] }
      set { __data["petType"] = newValue }
    }

    /// Travel Option
    public var travelsWithPet: GraphQLNullable<GraphQLEnum<CustomerPreferencePersonalInfoPetTravelOptionsCodes>> {
      get { __data["travelsWithPet"] }
      set { __data["travelsWithPet"] = newValue }
    }
  }

}