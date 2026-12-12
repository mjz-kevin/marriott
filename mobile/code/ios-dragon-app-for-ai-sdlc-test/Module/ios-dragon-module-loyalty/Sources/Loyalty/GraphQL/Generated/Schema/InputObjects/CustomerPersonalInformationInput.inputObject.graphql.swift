// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  struct CustomerPersonalInformationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      birthday: GraphQLNullable<String> = nil,
      preferredLanguage: GraphQLNullable<LookupInput> = nil,
      companyName: GraphQLNullable<String> = nil
    ) {
      __data = InputDict([
        "birthday": birthday,
        "preferredLanguage": preferredLanguage,
        "companyName": companyName
      ])
    }

    /// Date of birth MM-DD
    public var birthday: GraphQLNullable<String> {
      get { __data["birthday"] }
      set { __data["birthday"] = newValue }
    }

    /// Preferred language
    public var preferredLanguage: GraphQLNullable<LookupInput> {
      get { __data["preferredLanguage"] }
      set { __data["preferredLanguage"] = newValue }
    }

    /// Company name of the business address
    public var companyName: GraphQLNullable<String> {
      get { __data["companyName"] }
      set { __data["companyName"] = newValue }
    }
  }

}