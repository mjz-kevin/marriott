// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// Details for product search options input
  struct ProductSearchOptionsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      startDate: Date,
      flexibleDates: GraphQLNullable<Bool> = nil,
      endDate: GraphQLNullable<Date> = nil,
      numberOfDays: GraphQLNullable<Int32> = nil,
      quantity: GraphQLNullable<Int32> = nil,
      productRoomType: GraphQLNullable<[GraphQLEnum<ProductRoomType>?]> = nil,
      rateRequestTypes: GraphQLNullable<[RateRequestTypeOption?]> = nil,
      relatedTo: GraphQLNullable<[String?]> = nil,
      agent: GraphQLNullable<[ProductSearchAgentInput?]> = nil,
      callMarsha: GraphQLNullable<Bool> = nil,
      numberInParty: GraphQLNullable<Int32> = nil,
      confirmationNumber: GraphQLNullable<String> = nil,
      childAges: GraphQLNullable<[Int32?]> = nil,
      productStatusType: GraphQLNullable<[GraphQLEnum<ProductStatusType>?]> = nil,
      productType: GraphQLNullable<String> = nil,
      rateRequestPatterns: GraphQLNullable<[RateRequestPatternOption?]> = nil,
      customerId: GraphQLNullable<String> = nil,
      isErsProperty: GraphQLNullable<Bool> = nil,
      disabilityRequest: GraphQLNullable<GraphQLEnum<ProductSearchOptionsDisabilityRequestInput>> = nil
    ) {
      __data = InputDict([
        "startDate": startDate,
        "flexibleDates": flexibleDates,
        "endDate": endDate,
        "numberOfDays": numberOfDays,
        "quantity": quantity,
        "productRoomType": productRoomType,
        "rateRequestTypes": rateRequestTypes,
        "relatedTo": relatedTo,
        "agent": agent,
        "callMarsha": callMarsha,
        "numberInParty": numberInParty,
        "confirmationNumber": confirmationNumber,
        "childAges": childAges,
        "productStatusType": productStatusType,
        "productType": productType,
        "rateRequestPatterns": rateRequestPatterns,
        "customerId": customerId,
        "isErsProperty": isErsProperty,
        "disabilityRequest": disabilityRequest
      ])
    }

    @available(*, deprecated, message: "Argument 'orderId' is deprecated.")
    public init(
      startDate: Date,
      flexibleDates: GraphQLNullable<Bool> = nil,
      endDate: GraphQLNullable<Date> = nil,
      numberOfDays: GraphQLNullable<Int32> = nil,
      quantity: GraphQLNullable<Int32> = nil,
      productRoomType: GraphQLNullable<[GraphQLEnum<ProductRoomType>?]> = nil,
      rateRequestTypes: GraphQLNullable<[RateRequestTypeOption?]> = nil,
      relatedTo: GraphQLNullable<[String?]> = nil,
      agent: GraphQLNullable<[ProductSearchAgentInput?]> = nil,
      callMarsha: GraphQLNullable<Bool> = nil,
      numberInParty: GraphQLNullable<Int32> = nil,
      confirmationNumber: GraphQLNullable<String> = nil,
      orderId: GraphQLNullable<String> = nil,
      childAges: GraphQLNullable<[Int32?]> = nil,
      productStatusType: GraphQLNullable<[GraphQLEnum<ProductStatusType>?]> = nil,
      productType: GraphQLNullable<String> = nil,
      rateRequestPatterns: GraphQLNullable<[RateRequestPatternOption?]> = nil,
      customerId: GraphQLNullable<String> = nil,
      isErsProperty: GraphQLNullable<Bool> = nil,
      disabilityRequest: GraphQLNullable<GraphQLEnum<ProductSearchOptionsDisabilityRequestInput>> = nil
    ) {
      __data = InputDict([
        "startDate": startDate,
        "flexibleDates": flexibleDates,
        "endDate": endDate,
        "numberOfDays": numberOfDays,
        "quantity": quantity,
        "productRoomType": productRoomType,
        "rateRequestTypes": rateRequestTypes,
        "relatedTo": relatedTo,
        "agent": agent,
        "callMarsha": callMarsha,
        "numberInParty": numberInParty,
        "confirmationNumber": confirmationNumber,
        "orderId": orderId,
        "childAges": childAges,
        "productStatusType": productStatusType,
        "productType": productType,
        "rateRequestPatterns": rateRequestPatterns,
        "customerId": customerId,
        "isErsProperty": isErsProperty,
        "disabilityRequest": disabilityRequest
      ])
    }

    /// Start date
    public var startDate: Date {
      get { __data["startDate"] }
      set { __data["startDate"] = newValue }
    }

    /// If flexibleDates is true,the endDate below is used in the Flexible rates screen where the lowest rate for 'each date' mentioned on the date range is fetched. (for ADF calendar function)
    public var flexibleDates: GraphQLNullable<Bool> {
      get { __data["flexibleDates"] }
      set { __data["flexibleDates"] = newValue }
    }

    /// End date of product reservation
    public var endDate: GraphQLNullable<Date> {
      get { __data["endDate"] }
      set { __data["endDate"] = newValue }
    }

    /// Number of days for the requested stay
    public var numberOfDays: GraphQLNullable<Int32> {
      get { __data["numberOfDays"] }
      set { __data["numberOfDays"] = newValue }
    }

    /// Product quantity
    public var quantity: GraphQLNullable<Int32> {
      get { __data["quantity"] }
      set { __data["quantity"] = newValue }
    }

    /// Room type
    public var productRoomType: GraphQLNullable<[GraphQLEnum<ProductRoomType>?]> {
      get { __data["productRoomType"] }
      set { __data["productRoomType"] = newValue }
    }

    /// Rate request type
    public var rateRequestTypes: GraphQLNullable<[RateRequestTypeOption?]> {
      get { __data["rateRequestTypes"] }
      set { __data["rateRequestTypes"] = newValue }
    }

    /// Related ERS property ids
    public var relatedTo: GraphQLNullable<[String?]> {
      get { __data["relatedTo"] }
      set { __data["relatedTo"] = newValue }
    }

    /// Agent input details
    public var agent: GraphQLNullable<[ProductSearchAgentInput?]> {
      get { __data["agent"] }
      set { __data["agent"] = newValue }
    }

    /// flag to check callMarsha
    public var callMarsha: GraphQLNullable<Bool> {
      get { __data["callMarsha"] }
      set { __data["callMarsha"] = newValue }
    }

    /// Party size
    public var numberInParty: GraphQLNullable<Int32> {
      get { __data["numberInParty"] }
      set { __data["numberInParty"] = newValue }
    }

    /// Confirmation number of the room for which update is required (DTT only)
    public var confirmationNumber: GraphQLNullable<String> {
      get { __data["confirmationNumber"] }
      set { __data["confirmationNumber"] = newValue }
    }

    /// This is the confirmationNumber (in each line item), can differ from the order id
    @available(*, deprecated, message: "Do not use for DTT, use confirmationNumber instead")
    public var orderId: GraphQLNullable<String> {
      get { __data["orderId"] }
      set { __data["orderId"] = newValue }
    }

    /// Child Ages
    public var childAges: GraphQLNullable<[Int32?]> {
      get { __data["childAges"] }
      set { __data["childAges"] = newValue }
    }

    /// Status type
    public var productStatusType: GraphQLNullable<[GraphQLEnum<ProductStatusType>?]> {
      get { __data["productStatusType"] }
      set { __data["productStatusType"] = newValue }
    }

    /// Room Type of specific property
    public var productType: GraphQLNullable<String> {
      get { __data["productType"] }
      set { __data["productType"] = newValue }
    }

    /// Rate request pattern
    public var rateRequestPatterns: GraphQLNullable<[RateRequestPatternOption?]> {
      get { __data["rateRequestPatterns"] }
      set { __data["rateRequestPatterns"] = newValue }
    }

    /// Customer identifier
    public var customerId: GraphQLNullable<String> {
      get { __data["customerId"] }
      set { __data["customerId"] = newValue }
    }

    /// Flag to check ers property
    public var isErsProperty: GraphQLNullable<Bool> {
      get { __data["isErsProperty"] }
      set { __data["isErsProperty"] = newValue }
    }

    /// Shop based on whether rooms are accessible
    public var disabilityRequest: GraphQLNullable<GraphQLEnum<ProductSearchOptionsDisabilityRequestInput>> {
      get { __data["disabilityRequest"] }
      set { __data["disabilityRequest"] = newValue }
    }
  }

}