// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsCommercePaymentCreditCardExpirationDateFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsCommercePaymentCreditCardExpirationDateFragment on CommercePaymentCreditCardExpirationDate { __typename month year }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.CommercePaymentCreditCardExpirationDate }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("month", Int?.self),
      .field("year", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsCommercePaymentCreditCardExpirationDateFragment.self
    ] }

    /// Month in which the credit card expires
    public var month: Int? { __data["month"] }
    /// Year in which the credit card expires
    public var year: Int? { __data["year"] }
  }

}