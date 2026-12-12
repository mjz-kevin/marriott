// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Guest address input parameters
  struct CommerceGuestAddressLocalInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      line1: GraphQLNullable<String> = nil,
      line2: GraphQLNullable<String> = nil,
      line3: GraphQLNullable<String> = nil,
      city: GraphQLNullable<String> = nil,
      stateProvinceCode: GraphQLNullable<String> = nil,
      countryCode: GraphQLNullable<String> = nil,
      localeCode: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "line1": line1,
        "line2": line2,
        "line3": line3,
        "city": city,
        "stateProvinceCode": stateProvinceCode,
        "countryCode": countryCode,
        "localeCode": localeCode
      ])
    }

    /// Street address line (example: 123 Main St)
    public var line1: GraphQLNullable<String> {
      get { __data["line1"] }
      set { __data["line1"] = newValue }
    }

    /// Apartment number/ PO box line (example: Suite 200)
    public var line2: GraphQLNullable<String> {
      get { __data["line2"] }
      set { __data["line2"] = newValue }
    }

    /// Additional info for address
    public var line3: GraphQLNullable<String> {
      get { __data["line3"] }
      set { __data["line3"] = newValue }
    }

    /// City (example: Bethesda)
    public var city: GraphQLNullable<String> {
      get { __data["city"] }
      set { __data["city"] = newValue }
    }

    /// State/province (example: MD)
    public var stateProvinceCode: GraphQLNullable<String> {
      get { __data["stateProvinceCode"] }
      set { __data["stateProvinceCode"] = newValue }
    }

    /// Country code (example: US)
    public var countryCode: GraphQLNullable<String> {
      get { __data["countryCode"] }
      set { __data["countryCode"] = newValue }
    }

    /// Locale code to identify local language (example: zh)
    public var localeCode: GraphQLNullable<String> {
      get { __data["localeCode"] }
      set { __data["localeCode"] = newValue }
    }
  }

}