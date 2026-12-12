// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Payment method(s) used for the order
  struct CommerceOrderPaymentMethodInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: ID,
      asPayment: GraphQLNullable<Bool> = nil,
      endDate: GraphQLNullable<Date> = nil,
      segment: GraphQLNullable<Int32> = nil,
      startDate: GraphQLNullable<Date> = nil
    ) {
      __data = InputDict([
        "id": id,
        "asPayment": asPayment,
        "endDate": endDate,
        "segment": segment,
        "startDate": startDate
      ])
    }

    /// Verified payment method identifier
    public var id: ID {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    /// Use this method as pre-payment, otherwise as guarantee only
    public var asPayment: GraphQLNullable<Bool> {
      get { __data["asPayment"] }
      set { __data["asPayment"] = newValue }
    }

    /// End date to apply payment method
    public var endDate: GraphQLNullable<Date> {
      get { __data["endDate"] }
      set { __data["endDate"] = newValue }
    }

    /// Which segment is this payment method for. Can be used to pay for NRP add-ons with a different payment method
    public var segment: GraphQLNullable<Int32> {
      get { __data["segment"] }
      set { __data["segment"] = newValue }
    }

    /// Start date to apply payment method
    public var startDate: GraphQLNullable<Date> {
      get { __data["startDate"] }
      set { __data["startDate"] = newValue }
    }
  }

}