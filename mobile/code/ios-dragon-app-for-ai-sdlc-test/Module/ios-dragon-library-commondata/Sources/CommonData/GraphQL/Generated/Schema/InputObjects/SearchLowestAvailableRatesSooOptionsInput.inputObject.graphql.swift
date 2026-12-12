// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Search SOO Request Options - works in combination with sort=recommended
  struct SearchLowestAvailableRatesSooOptionsInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      deviceType: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesSooOptionsDeviceType>> = nil,
      rewardsLevel: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesSooOptionsCustomerRewardsLevel>> = nil,
      searchCity: GraphQLNullable<String> = nil,
      searchCountry: GraphQLNullable<String> = nil,
      searchDestinationType: GraphQLEnum<SearchLowestAvailableRatesSooOptionsDestinationType>,
      searchState: GraphQLNullable<String> = nil,
      sooModel: String,
      weekType: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesSooOptionsWeekType>> = nil
    ) {
      __data = InputDict([
        "deviceType": deviceType,
        "rewardsLevel": rewardsLevel,
        "searchCity": searchCity,
        "searchCountry": searchCountry,
        "searchDestinationType": searchDestinationType,
        "searchState": searchState,
        "sooModel": sooModel,
        "weekType": weekType
      ])
    }

    /// Represents device type
    public var deviceType: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesSooOptionsDeviceType>> {
      get { __data["deviceType"] }
      set { __data["deviceType"] = newValue }
    }

    /// Represents member type login details
    public var rewardsLevel: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesSooOptionsCustomerRewardsLevel>> {
      get { __data["rewardsLevel"] }
      set { __data["rewardsLevel"] = newValue }
    }

    /// Represents city - Example: Lynnwood
    public var searchCity: GraphQLNullable<String> {
      get { __data["searchCity"] }
      set { __data["searchCity"] = newValue }
    }

    /// Represents country - Example: US
    public var searchCountry: GraphQLNullable<String> {
      get { __data["searchCountry"] }
      set { __data["searchCountry"] = newValue }
    }

    /// Represents type of destination
    public var searchDestinationType: GraphQLEnum<SearchLowestAvailableRatesSooOptionsDestinationType> {
      get { __data["searchDestinationType"] }
      set { __data["searchDestinationType"] = newValue }
    }

    /// Represents state - Example: WA
    public var searchState: GraphQLNullable<String> {
      get { __data["searchState"] }
      set { __data["searchState"] = newValue }
    }

    /// Represents soo model
    public var sooModel: String {
      get { __data["sooModel"] }
      set { __data["sooModel"] = newValue }
    }

    /// Represents week type
    public var weekType: GraphQLNullable<GraphQLEnum<SearchLowestAvailableRatesSooOptionsWeekType>> {
      get { __data["weekType"] }
      set { __data["weekType"] = newValue }
    }
  }

}