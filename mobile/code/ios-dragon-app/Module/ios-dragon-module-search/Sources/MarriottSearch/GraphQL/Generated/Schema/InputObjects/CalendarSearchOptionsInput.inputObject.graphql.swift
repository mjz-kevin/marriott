// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension ShopUXLGraph {
  /// Details for calendar search options input
  struct CalendarSearchOptionsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      startDate: Date,
      endDate: Date,
      numberOfDays: Int32,
      numberOfRooms: GraphQLNullable<Int32> = nil,
      numberInParty: GraphQLNullable<Int32> = nil,
      childAges: GraphQLNullable<[Int32?]> = nil,
      rateRequestTypes: [CalendarSearchRateRequestTypeOption],
      agent: GraphQLNullable<[CalendarSearchAgentInput?]> = nil,
      customerId: GraphQLNullable<String> = nil,
      includeTaxesAndFees: GraphQLNullable<Bool> = nil
    ) {
      __data = InputDict([
        "startDate": startDate,
        "endDate": endDate,
        "numberOfDays": numberOfDays,
        "numberOfRooms": numberOfRooms,
        "numberInParty": numberInParty,
        "childAges": childAges,
        "rateRequestTypes": rateRequestTypes,
        "agent": agent,
        "customerId": customerId,
        "includeTaxesAndFees": includeTaxesAndFees
      ])
    }

    /// Start date of stay
    public var startDate: Date {
      get { __data["startDate"] }
      set { __data["startDate"] = newValue }
    }

    /// End date of stay
    public var endDate: Date {
      get { __data["endDate"] }
      set { __data["endDate"] = newValue }
    }

    /// Number of days/nights for the requested stay
    public var numberOfDays: Int32 {
      get { __data["numberOfDays"] }
      set { __data["numberOfDays"] = newValue }
    }

    /// Number of rooms - only 1 room for cash scenario
    public var numberOfRooms: GraphQLNullable<Int32> {
      get { __data["numberOfRooms"] }
      set { __data["numberOfRooms"] = newValue }
    }

    /// Guests count
    public var numberInParty: GraphQLNullable<Int32> {
      get { __data["numberInParty"] }
      set { __data["numberInParty"] = newValue }
    }

    /// Child Ages
    public var childAges: GraphQLNullable<[Int32?]> {
      get { __data["childAges"] }
      set { __data["childAges"] = newValue }
    }

    /// Rate request type
    public var rateRequestTypes: [CalendarSearchRateRequestTypeOption] {
      get { __data["rateRequestTypes"] }
      set { __data["rateRequestTypes"] = newValue }
    }

    /// Agent input details
    public var agent: GraphQLNullable<[CalendarSearchAgentInput?]> {
      get { __data["agent"] }
      set { __data["agent"] = newValue }
    }

    /// Customer identifier - pass altCustId for mgp flow
    public var customerId: GraphQLNullable<String> {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    /// Include taxes and fees
    public var includeTaxesAndFees: GraphQLNullable<Bool> {
      get { __data["includeTaxesAndFees"] }
      set { __data["includeTaxesAndFees"] = newValue }
    }
  }

}