// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsPmsMonetaryAmountFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsPmsMonetaryAmountFragment on PmsMonetaryAmount { __typename amount currency decimalPoint }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.PmsMonetaryAmount }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("amount", Int?.self),
      .field("currency", String?.self),
      .field("decimalPoint", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsPmsMonetaryAmountFragment.self
    ] }

    /// The monetary amount i.e. 10000
    public var amount: Int? { __data["amount"] }
    /// The currency used i.e. USD
    public var currency: String? { __data["currency"] }
    /// Because the value is an integer, this value indicates how many decimal places to use i.e. 2
    public var decimalPoint: Int? { __data["decimalPoint"] }
  }

}