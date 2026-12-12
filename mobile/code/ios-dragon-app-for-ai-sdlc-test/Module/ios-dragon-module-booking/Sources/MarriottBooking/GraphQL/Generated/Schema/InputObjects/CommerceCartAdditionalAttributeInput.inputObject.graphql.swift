// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// The additional attributes to be passed to cart input as a key value pair
  struct CommerceCartAdditionalAttributeInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      key: String,
      value: String
    ) {
      __data = InputDict([
        "key": key,
        "value": value
      ])
    }

    /// The key of the additional attribute, for example, isMBOPFlow, isMembersOnlyRate, rateCategory, etc.
    public var key: String {
      get { __data["key"] }
      set { __data["key"] = newValue }
    }

    /// The value for the key used as additional attribute
    public var value: String {
      get { __data["value"] }
      set { __data["value"] = newValue }
    }
  }

}