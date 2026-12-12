// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Input for the vendor that provides the digital key.
  struct HotelOpsDigitalAccessVendorInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      name: GraphQLEnum<HotelOpsDigitalKeyVendorType>,
      sdkVersion: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "name": name,
        "sdkVersion": sdkVersion
      ])
    }

    /// The name of the digital key vendor
    public var name: GraphQLEnum<HotelOpsDigitalKeyVendorType> {
      get { __data["name"] }
      set { __data["name"] = newValue }
    }

    /// version of the software development kit (SDK)
    public var sdkVersion: GraphQLNullable<String> {
      get { __data["sdkVersion"] }
      set { __data["sdkVersion"] = newValue }
    }
  }

}