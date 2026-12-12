// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension ShopUXLGraph {
  struct IOSChinaShopSuggestionDetailsQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaShopSuggestionDetailsQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaShopSuggestionDetailsQuery($placeId: ID!, $sessionId: String) { suggestedPlaceDetails(placeId: $placeId, sessionId: $sessionId) { __typename placeId description types distance location { __typename latitude longitude address city state country countryName } url } }"#
      ))

    public var placeId: ID
    public var sessionId: GraphQLNullable<String>

    public init(
      placeId: ID,
      sessionId: GraphQLNullable<String>
    ) {
      self.placeId = placeId
      self.sessionId = sessionId
    }

    @_spi(Unsafe) public var __variables: Variables? { [
      "placeId": placeId,
      "sessionId": sessionId
    ] }

    public struct Data: ShopUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("suggestedPlaceDetails", SuggestedPlaceDetails?.self, arguments: [
          "placeId": .variable("placeId"),
          "sessionId": .variable("sessionId")
        ]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaShopSuggestionDetailsQuery.Data.self
      ] }

      /// Get suggested place details
      public var suggestedPlaceDetails: SuggestedPlaceDetails? { __data["suggestedPlaceDetails"] }

      public init(
        suggestedPlaceDetails: SuggestedPlaceDetails? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": ShopUXLGraph.Objects.Query.typename,
          "suggestedPlaceDetails": suggestedPlaceDetails._fieldData,
        ])
      }

      /// SuggestedPlaceDetails
      ///
      /// Parent Type: `SuggestedPlaceDetails`
      public struct SuggestedPlaceDetails: ShopUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.SuggestedPlaceDetails }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("placeId", ShopUXLGraph.ID.self),
          .field("description", String?.self),
          .field("types", [String?]?.self),
          .field("distance", Double?.self),
          .field("location", Location?.self),
          .field("url", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaShopSuggestionDetailsQuery.Data.SuggestedPlaceDetails.self
        ] }

        /// Identifier for this place
        public var placeId: ShopUXLGraph.ID { __data["placeId"] }
        /// Description
        public var description: String? { __data["description"] }
        /// Type of suggestion
        public var types: [String?]? { __data["types"] }
        /// Suggested search distance
        public var distance: Double? { __data["distance"] }
        /// Location information
        public var location: Location? { __data["location"] }
        /// The website associated with the suggestion
        public var url: String? { __data["url"] }

        public init(
          placeId: ShopUXLGraph.ID,
          description: String? = nil,
          types: [String?]? = nil,
          distance: Double? = nil,
          location: Location? = nil,
          url: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": ShopUXLGraph.Objects.SuggestedPlaceDetails.typename,
            "placeId": placeId,
            "description": description,
            "types": types,
            "distance": distance,
            "location": location._fieldData,
            "url": url,
          ])
        }

        /// SuggestedPlaceDetails.Location
        ///
        /// Parent Type: `SuggestedPlaceLocation`
        public struct Location: ShopUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { ShopUXLGraph.Objects.SuggestedPlaceLocation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("latitude", Double?.self),
            .field("longitude", Double?.self),
            .field("address", String?.self),
            .field("city", String?.self),
            .field("state", String?.self),
            .field("country", String?.self),
            .field("countryName", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaShopSuggestionDetailsQuery.Data.SuggestedPlaceDetails.Location.self
          ] }

          /// Latitude
          public var latitude: Double? { __data["latitude"] }
          /// Longitude
          public var longitude: Double? { __data["longitude"] }
          /// Address
          public var address: String? { __data["address"] }
          /// City
          public var city: String? { __data["city"] }
          /// State
          public var state: String? { __data["state"] }
          /// Country abbreviation
          public var country: String? { __data["country"] }
          /// Country name
          public var countryName: String? { __data["countryName"] }

          public init(
            latitude: Double? = nil,
            longitude: Double? = nil,
            address: String? = nil,
            city: String? = nil,
            state: String? = nil,
            country: String? = nil,
            countryName: String? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": ShopUXLGraph.Objects.SuggestedPlaceLocation.typename,
              "latitude": latitude,
              "longitude": longitude,
              "address": address,
              "city": city,
              "state": state,
              "country": country,
              "countryName": countryName,
            ])
          }
        }
      }
    }
  }

}