// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// feature details and customerId
  struct AddCustomerFeaturesInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      customerId: ID,
      customerFeatures: [CustomerFeaturesInput]
    ) {
      __data = InputDict([
        "customerId": customerId,
        "customerFeatures": customerFeatures
      ])
    }

    /// customerId for which feature needs to be added
    public var customerId: ID {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    /// feature type code and value details
    public var customerFeatures: [CustomerFeaturesInput] {
      get { __data["customerFeatures"] }
      set { __data["customerFeatures"] = newValue }
    }
  }

}