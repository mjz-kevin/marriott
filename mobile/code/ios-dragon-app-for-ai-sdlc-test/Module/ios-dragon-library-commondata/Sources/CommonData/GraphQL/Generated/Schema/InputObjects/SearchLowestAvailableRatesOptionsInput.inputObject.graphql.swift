// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Search options
  struct SearchLowestAvailableRatesOptionsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      startDate: Date,
      endDate: GraphQLNullable<Date> = nil,
      numberOfDays: GraphQLNullable<Int32> = nil,
      quantity: GraphQLNullable<Int32> = nil,
      numberInParty: GraphQLNullable<Int32> = nil,
      childAges: GraphQLNullable<[Int32?]> = nil,
      includeTaxesAndFees: GraphQLNullable<Bool> = nil,
      includeUnavailableProperties: GraphQLNullable<Bool> = nil,
      rateRequestTypes: GraphQLNullable<[SearchLowestAvailableRatesRateRequestOption?]> = nil,
      customerId: GraphQLNullable<ID> = nil,
      agent: GraphQLNullable<SearchLowestAvailableRatesAgentInput> = nil,
      includeMandatoryFees: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "startDate": startDate,
        "endDate": endDate,
        "numberOfDays": numberOfDays,
        "quantity": quantity,
        "numberInParty": numberInParty,
        "childAges": childAges,
        "includeTaxesAndFees": includeTaxesAndFees,
        "includeUnavailableProperties": includeUnavailableProperties,
        "rateRequestTypes": rateRequestTypes,
        "customerId": customerId,
        "agent": agent,
        "includeMandatoryFees": includeMandatoryFees
      ])
    }

    /// Start date
    public var startDate: Date {
      get { __data["startDate"] }
      set { __data["startDate"] = newValue }
    }

    /// End date
    public var endDate: GraphQLNullable<Date> {
      get { __data["endDate"] }
      set { __data["endDate"] = newValue }
    }

    /// Number of days for the requested stay
    public var numberOfDays: GraphQLNullable<Int32> {
      get { __data["numberOfDays"] }
      set { __data["numberOfDays"] = newValue }
    }

    /// Number of rooms requested
    public var quantity: GraphQLNullable<Int32> {
      get { __data["quantity"] }
      set { __data["quantity"] = newValue }
    }

    /// Only return properties that can support this number in a party, per room
    public var numberInParty: GraphQLNullable<Int32> {
      get { __data["numberInParty"] }
      set { __data["numberInParty"] = newValue }
    }

    /// List of any children's ages
    public var childAges: GraphQLNullable<[Int32?]> {
      get { __data["childAges"] }
      set { __data["childAges"] = newValue }
    }

    /// Include taxes and fees
    public var includeTaxesAndFees: GraphQLNullable<Bool> {
      get { __data["includeTaxesAndFees"] }
      set { __data["includeTaxesAndFees"] = newValue }
    }

    /// Include unavailable properties?
    public var includeUnavailableProperties: GraphQLNullable<Bool> {
      get { __data["includeUnavailableProperties"] }
      set { __data["includeUnavailableProperties"] = newValue }
    }

    /// Rate types requested
    public var rateRequestTypes: GraphQLNullable<[SearchLowestAvailableRatesRateRequestOption?]> {
      get { __data["rateRequestTypes"] }
      set { __data["rateRequestTypes"] = newValue }
    }

    /// Customer Id
    public var customerId: GraphQLNullable<ID> {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    /// Travel Planner Type from lookup accompanied by Travel Planner ID 'value'
    public var agent: GraphQLNullable<SearchLowestAvailableRatesAgentInput> {
      get { __data["agent"] }
      set { __data["agent"] = newValue }
    }

    /// Include taxes and fees
    public var includeMandatoryFees: GraphQLNullable<Bool> {
      get { __data["includeMandatoryFees"] }
      set { __data["includeMandatoryFees"] = newValue }
    }
  }

}