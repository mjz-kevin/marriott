// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension MobileKeyUXLGraph {
  /// Email input
  struct HotelOpsActiveStayEmailInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      address: GraphQLNullable<String> = nil,
      isTermsAndConditionsAccepted: Bool
    ) {
      __data = InputDict([
        "address": address,
        "isTermsAndConditionsAccepted": isTermsAndConditionsAccepted
      ])
    }

    /// Guest email address
    public var address: GraphQLNullable<String> {
      get { __data["address"] }
      set { __data["address"] = newValue }
    }

    /// Indicator if the guest has accepted the terms and conditions for sharing email address
    public var isTermsAndConditionsAccepted: Bool {
      get { __data["isTermsAndConditionsAccepted"] }
      set { __data["isTermsAndConditionsAccepted"] = newValue }
    }
  }

}