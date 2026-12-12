// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct CustomerAddressDetailsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      line1: GraphQLNullable<String> = nil,
      line2: GraphQLNullable<String> = nil,
      line3: GraphQLNullable<String> = nil,
      city: String,
      stateProvince: String,
      country: LookupInput,
      postalCode: String
    ) {
      __data = InputDict([
        "line1": line1,
        "line2": line2,
        "line3": line3,
        "city": city,
        "stateProvince": stateProvince,
        "country": country,
        "postalCode": postalCode
      ])
    }

    /// First part of the address, for example, '10400 Fernwood Road'
    public var line1: GraphQLNullable<String> {
      get { __data["line1"] }
      set { __data["line1"] = newValue }
    }

    /// Second part of the address, for example, 'Block no. or Area Name '
    public var line2: GraphQLNullable<String> {
      get { __data["line2"] }
      set { __data["line2"] = newValue }
    }

    /// Third part of the address, for example, 'Direction or Landmark'
    public var line3: GraphQLNullable<String> {
      get { __data["line3"] }
      set { __data["line3"] = newValue }
    }

    /// City
    public var city: String {
      get { __data["city"] }
      set { __data["city"] = newValue }
    }

    /// State or province
    public var stateProvince: String {
      get { __data["stateProvince"] }
      set { __data["stateProvince"] = newValue }
    }

    /// Country
    public var country: LookupInput {
      get { __data["country"] }
      set { __data["country"] = newValue }
    }

    /// Postal (Zip) code of customer
    public var postalCode: String {
      get { __data["postalCode"] }
      set { __data["postalCode"] = newValue }
    }
  }

}