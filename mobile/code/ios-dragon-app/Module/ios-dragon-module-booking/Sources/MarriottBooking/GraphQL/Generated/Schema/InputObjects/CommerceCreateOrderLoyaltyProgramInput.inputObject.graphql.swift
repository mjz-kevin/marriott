// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  /// External partner loyalty programs
  struct CommerceCreateOrderLoyaltyProgramInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      id: String,
      programId: GraphQLNullable<String> = nil,
      isPrimary: GraphQLNullable<Bool> = nil,
      name: GraphQLNullable<GraphQLEnum<LoyaltyPartnersRewardProgram>> = nil
    ) {
      __data = InputDict([
        "id": id,
        "programId": programId,
        "isPrimary": isPrimary,
        "name": name
      ])
    }

    /// Loyalty program number. (example: 123456789)
    public var id: String {
      get { __data["id"] }
      set { __data["id"] = newValue }
    }

    /// Loyalty program owner's code. (example: AA)
    public var programId: GraphQLNullable<String> {
      get { __data["programId"] }
      set { __data["programId"] = newValue }
    }

    /// Indicates whether this is the primary loyalty program
    public var isPrimary: GraphQLNullable<Bool> {
      get { __data["isPrimary"] }
      set { __data["isPrimary"] = newValue }
    }

    /// Name of the loyalty partner. (Example: AAdvantage)
    public var name: GraphQLNullable<GraphQLEnum<LoyaltyPartnersRewardProgram>> {
      get { __data["name"] }
      set { __data["name"] = newValue }
    }
  }

}