// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension TripsUXLGraph {
  struct IOSChinaTripsMonetaryAmountFragment: TripsUXLGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaTripsMonetaryAmountFragment on MonetaryAmount { __typename amount currency decimalPoint }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { TripsUXLGraph.Objects.MonetaryAmount }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("amount", TripsUXLGraph.BigInt?.self),
      .field("currency", String.self),
      .field("decimalPoint", Int?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaTripsMonetaryAmountFragment.self
    ] }

    /// Big Value
    public var amount: TripsUXLGraph.BigInt? { __data["amount"] }
    /// Currency for the value
    public var currency: String { __data["currency"] }
    /// Number of decimal points to apply to the value
    public var decimalPoint: Int? { __data["decimalPoint"] }
  }

}