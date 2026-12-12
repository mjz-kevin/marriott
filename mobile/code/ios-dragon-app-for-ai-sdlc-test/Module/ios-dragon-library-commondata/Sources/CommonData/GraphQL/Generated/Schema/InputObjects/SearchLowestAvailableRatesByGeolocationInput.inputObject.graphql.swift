// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  /// Search by geolocation
  struct SearchLowestAvailableRatesByGeolocationInput: InputObject {
    @_spi(Unsafe) public private(set) var __data: InputDict

    @_spi(Unsafe) public init(_ data: InputDict) {
      __data = data
    }

    public init(
      latitude: Double,
      longitude: Double,
      distance: GraphQLNullable<Double> = nil,
      distanceUnit: GraphQLNullable<GraphQLEnum<DistanceUnit>> = nil,
      options: SearchLowestAvailableRatesOptionsInput,
      promote: GraphQLNullable<SearchPromote> = nil,
      facets: GraphQLNullable<SearchLowestAvailableRatesFacetInput> = nil,
      sooOptions: GraphQLNullable<SearchLowestAvailableRatesSooOptionsInput> = nil
    ) {
      __data = InputDict([
        "latitude": latitude,
        "longitude": longitude,
        "distance": distance,
        "distanceUnit": distanceUnit,
        "options": options,
        "promote": promote,
        "facets": facets,
        "sooOptions": sooOptions
      ])
    }

    /// Latitude for location search
    public var latitude: Double {
      get { __data["latitude"] }
      set { __data["latitude"] = newValue }
    }

    /// Longitude for location search
    public var longitude: Double {
      get { __data["longitude"] }
      set { __data["longitude"] = newValue }
    }

    /// Search distance from lat/long location in meters, default = 50 miles
    public var distance: GraphQLNullable<Double> {
      get { __data["distance"] }
      set { __data["distance"] = newValue }
    }

    /// The distance unit in miles/meters/kilometers. The default unit is meters.
    public var distanceUnit: GraphQLNullable<GraphQLEnum<DistanceUnit>> {
      get { __data["distanceUnit"] }
      set { __data["distanceUnit"] = newValue }
    }

    /// Search options
    public var options: SearchLowestAvailableRatesOptionsInput {
      get { __data["options"] }
      set { __data["options"] = newValue }
    }

    /// Types to promote (brands, etc.)
    public var promote: GraphQLNullable<SearchPromote> {
      get { __data["promote"] }
      set { __data["promote"] = newValue }
    }

    /// Search facets
    public var facets: GraphQLNullable<SearchLowestAvailableRatesFacetInput> {
      get { __data["facets"] }
      set { __data["facets"] = newValue }
    }

    /// SOO Request Options- works in combination with sort=recommended
    public var sooOptions: GraphQLNullable<SearchLowestAvailableRatesSooOptionsInput> {
      get { __data["sooOptions"] }
      set { __data["sooOptions"] = newValue }
    }
  }

}