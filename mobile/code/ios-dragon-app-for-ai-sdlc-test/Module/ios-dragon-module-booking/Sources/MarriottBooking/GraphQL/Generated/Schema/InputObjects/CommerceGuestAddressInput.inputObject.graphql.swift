// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Guest address input parameters
  struct CommerceGuestAddressInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      addressType: GraphQLNullable<GraphQLEnum<CommerceGuestAddressType>> = nil,
      isPrimary: GraphQLNullable<Bool> = nil,
      line1: GraphQLNullable<String> = nil,
      line2: GraphQLNullable<String> = nil,
      line3: GraphQLNullable<String> = nil,
      companyName: GraphQLNullable<String> = nil,
      city: GraphQLNullable<String> = nil,
      stateProvinceCode: GraphQLNullable<String> = nil,
      postalCode: GraphQLNullable<String> = nil,
      countryCode: GraphQLNullable<String> = nil,
      local: GraphQLNullable<CommerceGuestAddressLocalInput> = nil
    ) {
      __data = InputDict([
        "addressType": addressType,
        "isPrimary": isPrimary,
        "line1": line1,
        "line2": line2,
        "line3": line3,
        "companyName": companyName,
        "city": city,
        "stateProvinceCode": stateProvinceCode,
        "postalCode": postalCode,
        "countryCode": countryCode,
        "local": local
      ])
    }

    @available(*, deprecated, message: "Argument 'type' is deprecated.")
    public init(
      type: GraphQLNullable<String> = nil,
      addressType: GraphQLNullable<GraphQLEnum<CommerceGuestAddressType>> = nil,
      isPrimary: GraphQLNullable<Bool> = nil,
      line1: GraphQLNullable<String> = nil,
      line2: GraphQLNullable<String> = nil,
      line3: GraphQLNullable<String> = nil,
      companyName: GraphQLNullable<String> = nil,
      city: GraphQLNullable<String> = nil,
      stateProvinceCode: GraphQLNullable<String> = nil,
      postalCode: GraphQLNullable<String> = nil,
      countryCode: GraphQLNullable<String> = nil,
      local: GraphQLNullable<CommerceGuestAddressLocalInput> = nil
    ) {
      __data = InputDict([
        "type": type,
        "addressType": addressType,
        "isPrimary": isPrimary,
        "line1": line1,
        "line2": line2,
        "line3": line3,
        "companyName": companyName,
        "city": city,
        "stateProvinceCode": stateProvinceCode,
        "postalCode": postalCode,
        "countryCode": countryCode,
        "local": local
      ])
    }

    /// Address type - Home, business, etc.
    @available(*, deprecated, message: "Use addressType instead.")
    public var type: GraphQLNullable<String> {
      get { __data["type"] }
      set { __data["type"] = newValue }
    }

    /// Address type - HOME, BUSINESS, etc.
    public var addressType: GraphQLNullable<GraphQLEnum<CommerceGuestAddressType>> {
      get { __data["addressType"] }
      set { __data["addressType"] = newValue }
    }

    /// Whether the address is guest's primary
    public var isPrimary: GraphQLNullable<Bool> {
      get { __data["isPrimary"] }
      set { __data["isPrimary"] = newValue }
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

    /// Company name (example: Marriott International)
    public var companyName: GraphQLNullable<String> {
      get { __data["companyName"] }
      set { __data["companyName"] = newValue }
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

    /// Postal code (example: 20814)
    public var postalCode: GraphQLNullable<String> {
      get { __data["postalCode"] }
      set { __data["postalCode"] = newValue }
    }

    /// Country code (example: US)
    public var countryCode: GraphQLNullable<String> {
      get { __data["countryCode"] }
      set { __data["countryCode"] = newValue }
    }

    /// Guest address in local language
    public var local: GraphQLNullable<CommerceGuestAddressLocalInput> {
      get { __data["local"] }
      set { __data["local"] = newValue }
    }
  }

}