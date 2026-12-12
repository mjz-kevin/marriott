// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension LoyaltyUXLGraph {
  /// feature code and value to add for consumer
  struct CustomerPreferenceExperienceInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      sports: [GraphQLEnum<CustomerPreferenceExperienceSportsOptionsCodes>?],
      music: [GraphQLEnum<CustomerPreferenceExperienceMusicOptionsCodes>?],
      otherEvents: [GraphQLEnum<CustomerPreferenceExperienceOtherEventsOptionsCodes>?]
    ) {
      __data = InputDict([
        "sports": sports,
        "music": music,
        "otherEvents": otherEvents
      ])
    }

    /// Customer add sports preferences
    public var sports: [GraphQLEnum<CustomerPreferenceExperienceSportsOptionsCodes>?] {
      get { __data["sports"] }
      set { __data["sports"] = newValue }
    }

    /// Customer add music preferences
    public var music: [GraphQLEnum<CustomerPreferenceExperienceMusicOptionsCodes>?] {
      get { __data["music"] }
      set { __data["music"] = newValue }
    }

    /// Customer add other preferences
    public var otherEvents: [GraphQLEnum<CustomerPreferenceExperienceOtherEventsOptionsCodes>?] {
      get { __data["otherEvents"] }
      set { __data["otherEvents"] = newValue }
    }
  }

}