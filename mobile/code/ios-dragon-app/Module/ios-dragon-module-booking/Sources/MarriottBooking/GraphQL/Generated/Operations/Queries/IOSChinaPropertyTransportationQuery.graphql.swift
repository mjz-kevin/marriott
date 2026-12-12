// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension BookingUXLGraph {
  struct IOSChinaPropertyTransportationQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaPropertyTransportationQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaPropertyTransportationQuery($marshaCode: ID!) { property(id: $marshaCode) { __typename transportation { __typename id attribute contactInformation { __typename address { __typename city country { __typename code description } line1 postalCode stateProvince } emails phones } description distance fees { __typename fee type { __typename code description } } name primaryAirport type { __typename code description } url vacationsByMarriottAirport } } }"#
      ))

    public var marshaCode: ID

    public init(marshaCode: ID) {
      self.marshaCode = marshaCode
    }

    @_spi(Unsafe) public var __variables: Variables? { ["marshaCode": marshaCode] }

    public struct Data: BookingUXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("property", Property?.self, arguments: ["id": .variable("marshaCode")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyTransportationQuery.Data.self
      ] }

      /// Retrieve data on a single property
      public var property: Property? { __data["property"] }

      public init(
        property: Property? = nil
      ) {
        self.init(unsafelyWithData: [
          "__typename": BookingUXLGraph.Objects.Query.typename,
          "property": property._fieldData,
        ])
      }

      /// Property
      ///
      /// Parent Type: `Property`
      public struct Property: BookingUXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Interfaces.Property }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("transportation", [Transportation?]?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyTransportationQuery.Data.Property.self
        ] }

        /// Details about any transportation available on/around the property
        public var transportation: [Transportation?]? { __data["transportation"] }

        public init(
          __typename: String,
          transportation: [Transportation?]? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": __typename,
            "transportation": transportation._fieldData,
          ])
        }

        /// Property.Transportation
        ///
        /// Parent Type: `PropertyTransportation`
        public struct Transportation: BookingUXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PropertyTransportation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("id", BookingUXLGraph.ID?.self),
            .field("attribute", String?.self),
            .field("contactInformation", ContactInformation?.self),
            .field("description", String?.self),
            .field("distance", String?.self),
            .field("fees", [Fee?]?.self),
            .field("name", String?.self),
            .field("primaryAirport", Bool?.self),
            .field("type", Type_SelectionSet?.self),
            .field("url", String?.self),
            .field("vacationsByMarriottAirport", Bool?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyTransportationQuery.Data.Property.Transportation.self
          ] }

          /// Transportion identifier
          public var id: BookingUXLGraph.ID? { __data["id"] }
          /// Attribute describing the transportation
          public var attribute: String? { __data["attribute"] }
          /// Transportation contact information
          public var contactInformation: ContactInformation? { __data["contactInformation"] }
          /// Description of this transportation
          public var description: String? { __data["description"] }
          /// Distance from this transportation
          public var distance: String? { __data["distance"] }
          /// Fees associated with this type of transportation
          public var fees: [Fee?]? { __data["fees"] }
          /// Name of the transportation
          public var name: String? { __data["name"] }
          /// Is this the primary airport for this location?
          public var primaryAirport: Bool? { __data["primaryAirport"] }
          /// Transportation type
          public var type: Type_SelectionSet? { __data["type"] }
          /// Web location for more details
          public var url: String? { __data["url"] }
          public var vacationsByMarriottAirport: Bool? { __data["vacationsByMarriottAirport"] }

          public init(
            id: BookingUXLGraph.ID? = nil,
            attribute: String? = nil,
            contactInformation: ContactInformation? = nil,
            description: String? = nil,
            distance: String? = nil,
            fees: [Fee?]? = nil,
            name: String? = nil,
            primaryAirport: Bool? = nil,
            type: Type_SelectionSet? = nil,
            url: String? = nil,
            vacationsByMarriottAirport: Bool? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": BookingUXLGraph.Objects.PropertyTransportation.typename,
              "id": id,
              "attribute": attribute,
              "contactInformation": contactInformation._fieldData,
              "description": description,
              "distance": distance,
              "fees": fees._fieldData,
              "name": name,
              "primaryAirport": primaryAirport,
              "type": type._fieldData,
              "url": url,
              "vacationsByMarriottAirport": vacationsByMarriottAirport,
            ])
          }

          /// Property.Transportation.ContactInformation
          ///
          /// Parent Type: `SimpleContactInformation`
          public struct ContactInformation: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.SimpleContactInformation }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("address", Address?.self),
              .field("emails", [String?]?.self),
              .field("phones", [String?]?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaPropertyTransportationQuery.Data.Property.Transportation.ContactInformation.self
            ] }

            /// Physical address of the property
            public var address: Address? { __data["address"] }
            /// Email addresses for the property
            public var emails: [String?]? { __data["emails"] }
            /// Phone numbers to contact the property
            public var phones: [String?]? { __data["phones"] }

            public init(
              address: Address? = nil,
              emails: [String?]? = nil,
              phones: [String?]? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": BookingUXLGraph.Objects.SimpleContactInformation.typename,
                "address": address._fieldData,
                "emails": emails,
                "phones": phones,
              ])
            }

            /// Property.Transportation.ContactInformation.Address
            ///
            /// Parent Type: `Address`
            public struct Address: BookingUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Address }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("city", String?.self),
                .field("country", Country?.self),
                .field("line1", String?.self),
                .field("postalCode", String?.self),
                .field("stateProvince", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaPropertyTransportationQuery.Data.Property.Transportation.ContactInformation.Address.self
              ] }

              /// City name
              public var city: String? { __data["city"] }
              /// Lookup country
              public var country: Country? { __data["country"] }
              /// First part of the address, for example, '10400 Fernwood Road'
              public var line1: String? { __data["line1"] }
              /// Postal (Zip) Code of property
              public var postalCode: String? { __data["postalCode"] }
              /// State or province abbreviation
              public var stateProvince: String? { __data["stateProvince"] }

              public init(
                city: String? = nil,
                country: Country? = nil,
                line1: String? = nil,
                postalCode: String? = nil,
                stateProvince: String? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.Address.typename,
                  "city": city,
                  "country": country._fieldData,
                  "line1": line1,
                  "postalCode": postalCode,
                  "stateProvince": stateProvince,
                ])
              }

              /// Property.Transportation.ContactInformation.Address.Country
              ///
              /// Parent Type: `Lookup`
              public struct Country: BookingUXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .field("code", String.self),
                  .field("description", String?.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaPropertyTransportationQuery.Data.Property.Transportation.ContactInformation.Address.Country.self
                ] }

                /// Unique language-independent identifier
                public var code: String { __data["code"] }
                /// In-language description
                public var description: String? { __data["description"] }

                public init(
                  code: String,
                  description: String? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": BookingUXLGraph.Objects.Lookup.typename,
                    "code": code,
                    "description": description,
                  ])
                }
              }
            }
          }

          /// Property.Transportation.Fee
          ///
          /// Parent Type: `PropertyTransportationFee`
          public struct Fee: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.PropertyTransportationFee }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("fee", Double?.self),
              .field("type", Type_SelectionSet?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaPropertyTransportationQuery.Data.Property.Transportation.Fee.self
            ] }

            /// Transportation fee details
            public var fee: Double? { __data["fee"] }
            /// Transportation fee types
            public var type: Type_SelectionSet? { __data["type"] }

            public init(
              fee: Double? = nil,
              type: Type_SelectionSet? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": BookingUXLGraph.Objects.PropertyTransportationFee.typename,
                "fee": fee,
                "type": type._fieldData,
              ])
            }

            /// Property.Transportation.Fee.Type_SelectionSet
            ///
            /// Parent Type: `Lookup`
            public struct Type_SelectionSet: BookingUXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("code", String.self),
                .field("description", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaPropertyTransportationQuery.Data.Property.Transportation.Fee.Type_SelectionSet.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }

              public init(
                code: String,
                description: String? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": BookingUXLGraph.Objects.Lookup.typename,
                  "code": code,
                  "description": description,
                ])
              }
            }
          }

          /// Property.Transportation.Type_SelectionSet
          ///
          /// Parent Type: `Lookup`
          public struct Type_SelectionSet: BookingUXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { BookingUXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("code", String.self),
              .field("description", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaPropertyTransportationQuery.Data.Property.Transportation.Type_SelectionSet.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language description
            public var description: String? { __data["description"] }

            public init(
              code: String,
              description: String? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": BookingUXLGraph.Objects.Lookup.typename,
                "code": code,
                "description": description,
              ])
            }
          }
        }
      }
    }
  }

}