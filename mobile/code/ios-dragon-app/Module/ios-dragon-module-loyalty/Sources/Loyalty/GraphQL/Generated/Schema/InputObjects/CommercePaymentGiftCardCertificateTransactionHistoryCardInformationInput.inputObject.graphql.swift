// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// Card information for certificate transaction history
  struct CommercePaymentGiftCardCertificateTransactionHistoryCardInformationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      cardISO: String,
      endDate: GraphQLNullable<Date> = nil,
      offset: GraphQLNullable<Int32> = nil,
      serialNumber: String,
      showCurrency: GraphQLNullable<Bool> = nil,
      startDate: GraphQLNullable<Date> = nil
    ) {
      __data = InputDict([
        "cardISO": cardISO,
        "endDate": endDate,
        "offset": offset,
        "serialNumber": serialNumber,
        "showCurrency": showCurrency,
        "startDate": startDate
      ])
    }

    /// Card ISO
    public var cardISO: String {
      get { __data["cardISO"] }
      set { __data["cardISO"] = newValue }
    }

    /// End date (format: yyyy-MM-dd)
    public var endDate: GraphQLNullable<Date> {
      get { __data["endDate"] }
      set { __data["endDate"] = newValue }
    }

    /// Offset for pagination
    public var offset: GraphQLNullable<Int32> {
      get { __data["offset"] }
      set { __data["offset"] = newValue }
    }

    /// Serial number
    public var serialNumber: String {
      get { __data["serialNumber"] }
      set { __data["serialNumber"] = newValue }
    }

    /// Show currency
    public var showCurrency: GraphQLNullable<Bool> {
      get { __data["showCurrency"] }
      set { __data["showCurrency"] = newValue }
    }

    /// Start date (format: yyyy-MM-dd)
    public var startDate: GraphQLNullable<Date> {
      get { __data["startDate"] }
      set { __data["startDate"] = newValue }
    }
  }

}