// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLGraph {
  nonisolated struct IOSChinaGuestInformationQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaGuestInformationQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaGuestInformationQuery($id: ID!) { customer(id: $id) { __typename id mfaOptIn communicationOptions { __typename method { __typename ...iOSChinaUXLLookupFragment } subscribed type { __typename ...iOSChinaUXLLookupFragment } } preferences { __typename preferences { __typename category { __typename ...iOSChinaUXLLookupFragment } description id scope { __typename type { __typename ...iOSChinaUXLLookupFragment } value } } roomPreferencePriority { __typename ...iOSChinaUXLLookupFragment } } profile { __typename name { __typename givenName surname middleName } localizedLanguage { __typename ...iOSChinaUXLLookupFragment } } contactInformation { __typename addresses { __typename address { __typename line1 line2 line3 city stateProvince postalCode country { __typename ...iOSChinaUXLLookupFragment } } localizedAddress { __typename line1 line2 line3 city stateProvince postalCode country { __typename ...iOSChinaUXLLookupFragment } } } emails { __typename address primary } phones { __typename country { __typename ...iOSChinaUXLLookupFragment } number type { __typename ...iOSChinaUXLLookupFragment } } } qrCode { __typename encryptedPayLoad } revisionToken } }"#,
        fragments: [IOSChinaUXLLookupFragment.self]
      ))

    public var id: ID

    public init(id: ID) {
      self.id = id
    }

    @_spi(Unsafe) public var __variables: Variables? { ["id": id] }

    nonisolated public struct Data: UXLGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("customer", Customer.self, arguments: ["id": .variable("id")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaGuestInformationQuery.Data.self
      ] }

      /// Retrieve a single customer's full information by ID or from bearer token
      public var customer: Customer { __data["customer"] }

      public init(
        customer: Customer
      ) {
        self.init(unsafelyWithData: [
          "__typename": UXLGraph.Objects.Query.typename,
          "customer": customer._fieldData,
        ])
      }

      /// Customer
      ///
      /// Parent Type: `Customer`
      nonisolated public struct Customer: UXLGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Customer }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("id", UXLGraph.ID?.self),
          .field("mfaOptIn", Bool?.self),
          .field("communicationOptions", [CommunicationOption?]?.self),
          .field("preferences", Preferences?.self),
          .field("profile", Profile?.self),
          .field("contactInformation", ContactInformation?.self),
          .field("qrCode", QrCode?.self),
          .field("revisionToken", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaGuestInformationQuery.Data.Customer.self
        ] }

        /// Alternate customer id
        public var id: UXLGraph.ID? { __data["id"] }
        /// MFA Opt-in option indicator
        public var mfaOptIn: Bool? { __data["mfaOptIn"] }
        /// Communication options
        public var communicationOptions: [CommunicationOption?]? { __data["communicationOptions"] }
        /// Preferences
        public var preferences: Preferences? { __data["preferences"] }
        /// Profile attributes
        public var profile: Profile? { __data["profile"] }
        /// Contact information
        public var contactInformation: ContactInformation? { __data["contactInformation"] }
        /// QR Code of user
        public var qrCode: QrCode? { __data["qrCode"] }
        /// Customer revisionToken for update flows. Currently this is the ETag that is returned by API and is changed with every update of the customer object.
        public var revisionToken: String? { __data["revisionToken"] }

        public init(
          id: UXLGraph.ID? = nil,
          mfaOptIn: Bool? = nil,
          communicationOptions: [CommunicationOption?]? = nil,
          preferences: Preferences? = nil,
          profile: Profile? = nil,
          contactInformation: ContactInformation? = nil,
          qrCode: QrCode? = nil,
          revisionToken: String? = nil
        ) {
          self.init(unsafelyWithData: [
            "__typename": UXLGraph.Objects.Customer.typename,
            "id": id,
            "mfaOptIn": mfaOptIn,
            "communicationOptions": communicationOptions._fieldData,
            "preferences": preferences._fieldData,
            "profile": profile._fieldData,
            "contactInformation": contactInformation._fieldData,
            "qrCode": qrCode._fieldData,
            "revisionToken": revisionToken,
          ])
        }

        /// Customer.CommunicationOption
        ///
        /// Parent Type: `CustomerCommunicationOption`
        nonisolated public struct CommunicationOption: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.CustomerCommunicationOption }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("method", Method?.self),
            .field("subscribed", Bool?.self),
            .field("type", Type_SelectionSet?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestInformationQuery.Data.Customer.CommunicationOption.self
          ] }

          public var method: Method? { __data["method"] }
          public var subscribed: Bool? { __data["subscribed"] }
          public var type: Type_SelectionSet? { __data["type"] }

          public init(
            method: Method? = nil,
            subscribed: Bool? = nil,
            type: Type_SelectionSet? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": UXLGraph.Objects.CustomerCommunicationOption.typename,
              "method": method._fieldData,
              "subscribed": subscribed,
              "type": type._fieldData,
            ])
          }

          /// Customer.CommunicationOption.Method
          ///
          /// Parent Type: `Lookup`
          nonisolated public struct Method: UXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaUXLLookupFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestInformationQuery.Data.Customer.CommunicationOption.Method.self,
              IOSChinaUXLLookupFragment.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language description
            public var description: String? { __data["description"] }
            /// The enumeration code for this lookup value
            public var enumCode: String? { __data["enumCode"] }
            /// In-language  label
            public var label: String? { __data["label"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaUXLLookupFragment: IOSChinaUXLLookupFragment { _toFragment() }
            }

            public init(
              code: String,
              description: String? = nil,
              enumCode: String? = nil,
              label: String? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.Lookup.typename,
                "code": code,
                "description": description,
                "enumCode": enumCode,
                "label": label,
              ])
            }
          }

          /// Customer.CommunicationOption.Type_SelectionSet
          ///
          /// Parent Type: `Lookup`
          nonisolated public struct Type_SelectionSet: UXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaUXLLookupFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestInformationQuery.Data.Customer.CommunicationOption.Type_SelectionSet.self,
              IOSChinaUXLLookupFragment.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language description
            public var description: String? { __data["description"] }
            /// The enumeration code for this lookup value
            public var enumCode: String? { __data["enumCode"] }
            /// In-language  label
            public var label: String? { __data["label"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaUXLLookupFragment: IOSChinaUXLLookupFragment { _toFragment() }
            }

            public init(
              code: String,
              description: String? = nil,
              enumCode: String? = nil,
              label: String? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.Lookup.typename,
                "code": code,
                "description": description,
                "enumCode": enumCode,
                "label": label,
              ])
            }
          }
        }

        /// Customer.Preferences
        ///
        /// Parent Type: `CustomerPreferences`
        nonisolated public struct Preferences: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.CustomerPreferences }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("preferences", [Preference?]?.self),
            .field("roomPreferencePriority", RoomPreferencePriority?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestInformationQuery.Data.Customer.Preferences.self
          ] }

          /// List of preferences - ex: 'amenity, newsapaper etc
          public var preferences: [Preference?]? { __data["preferences"] }
          /// Priority of the room details- ex: 'Bed Type', 'Default'
          public var roomPreferencePriority: RoomPreferencePriority? { __data["roomPreferencePriority"] }

          public init(
            preferences: [Preference?]? = nil,
            roomPreferencePriority: RoomPreferencePriority? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": UXLGraph.Objects.CustomerPreferences.typename,
              "preferences": preferences._fieldData,
              "roomPreferencePriority": roomPreferencePriority._fieldData,
            ])
          }

          /// Customer.Preferences.Preference
          ///
          /// Parent Type: `CustomerPreference`
          nonisolated public struct Preference: UXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.CustomerPreference }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("category", Category?.self),
              .field("description", String?.self),
              .field("id", UXLGraph.ID.self),
              .field("scope", Scope?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestInformationQuery.Data.Customer.Preferences.Preference.self
            ] }

            /// Category of the preference - ex: ViewType, BedType
            public var category: Category? { __data["category"] }
            /// Description of the preference ex:'King bed for K1'
            public var description: String? { __data["description"] }
            /// id of the preference ex:'K1'
            public var id: UXLGraph.ID { __data["id"] }
            /// Scope of the preference - ex: property level, brand level
            public var scope: Scope? { __data["scope"] }

            public init(
              category: Category? = nil,
              description: String? = nil,
              id: UXLGraph.ID,
              scope: Scope? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.CustomerPreference.typename,
                "category": category._fieldData,
                "description": description,
                "id": id,
                "scope": scope._fieldData,
              ])
            }

            /// Customer.Preferences.Preference.Category
            ///
            /// Parent Type: `Lookup`
            nonisolated public struct Category: UXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaUXLLookupFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestInformationQuery.Data.Customer.Preferences.Preference.Category.self,
                IOSChinaUXLLookupFragment.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }
              /// The enumeration code for this lookup value
              public var enumCode: String? { __data["enumCode"] }
              /// In-language  label
              public var label: String? { __data["label"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaUXLLookupFragment: IOSChinaUXLLookupFragment { _toFragment() }
              }

              public init(
                code: String,
                description: String? = nil,
                enumCode: String? = nil,
                label: String? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": UXLGraph.Objects.Lookup.typename,
                  "code": code,
                  "description": description,
                  "enumCode": enumCode,
                  "label": label,
                ])
              }
            }

            /// Customer.Preferences.Preference.Scope
            ///
            /// Parent Type: `CustomerPreferenceScope`
            nonisolated public struct Scope: UXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.CustomerPreferenceScope }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("type", Type_SelectionSet?.self),
                .field("value", String?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestInformationQuery.Data.Customer.Preferences.Preference.Scope.self
              ] }

              public var type: Type_SelectionSet? { __data["type"] }
              public var value: String? { __data["value"] }

              public init(
                type: Type_SelectionSet? = nil,
                value: String? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": UXLGraph.Objects.CustomerPreferenceScope.typename,
                  "type": type._fieldData,
                  "value": value,
                ])
              }

              /// Customer.Preferences.Preference.Scope.Type_SelectionSet
              ///
              /// Parent Type: `Lookup`
              nonisolated public struct Type_SelectionSet: UXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .fragment(IOSChinaUXLLookupFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestInformationQuery.Data.Customer.Preferences.Preference.Scope.Type_SelectionSet.self,
                  IOSChinaUXLLookupFragment.self
                ] }

                /// Unique language-independent identifier
                public var code: String { __data["code"] }
                /// In-language description
                public var description: String? { __data["description"] }
                /// The enumeration code for this lookup value
                public var enumCode: String? { __data["enumCode"] }
                /// In-language  label
                public var label: String? { __data["label"] }

                public struct Fragments: FragmentContainer {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public var iOSChinaUXLLookupFragment: IOSChinaUXLLookupFragment { _toFragment() }
                }

                public init(
                  code: String,
                  description: String? = nil,
                  enumCode: String? = nil,
                  label: String? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": UXLGraph.Objects.Lookup.typename,
                    "code": code,
                    "description": description,
                    "enumCode": enumCode,
                    "label": label,
                  ])
                }
              }
            }
          }

          /// Customer.Preferences.RoomPreferencePriority
          ///
          /// Parent Type: `Lookup`
          nonisolated public struct RoomPreferencePriority: UXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaUXLLookupFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestInformationQuery.Data.Customer.Preferences.RoomPreferencePriority.self,
              IOSChinaUXLLookupFragment.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language description
            public var description: String? { __data["description"] }
            /// The enumeration code for this lookup value
            public var enumCode: String? { __data["enumCode"] }
            /// In-language  label
            public var label: String? { __data["label"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaUXLLookupFragment: IOSChinaUXLLookupFragment { _toFragment() }
            }

            public init(
              code: String,
              description: String? = nil,
              enumCode: String? = nil,
              label: String? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.Lookup.typename,
                "code": code,
                "description": description,
                "enumCode": enumCode,
                "label": label,
              ])
            }
          }
        }

        /// Customer.Profile
        ///
        /// Parent Type: `CustomerProfile`
        nonisolated public struct Profile: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.CustomerProfile }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("name", Name?.self),
            .field("localizedLanguage", LocalizedLanguage?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestInformationQuery.Data.Customer.Profile.self
          ] }

          /// Name
          public var name: Name? { __data["name"] }
          /// Local language
          public var localizedLanguage: LocalizedLanguage? { __data["localizedLanguage"] }

          public init(
            name: Name? = nil,
            localizedLanguage: LocalizedLanguage? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": UXLGraph.Objects.CustomerProfile.typename,
              "name": name._fieldData,
              "localizedLanguage": localizedLanguage._fieldData,
            ])
          }

          /// Customer.Profile.Name
          ///
          /// Parent Type: `CustomerName`
          nonisolated public struct Name: UXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.CustomerName }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("givenName", String.self),
              .field("surname", String.self),
              .field("middleName", String?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestInformationQuery.Data.Customer.Profile.Name.self
            ] }

            /// Given name or first name
            public var givenName: String { __data["givenName"] }
            /// Surname or last name
            public var surname: String { __data["surname"] }
            /// Middle name
            public var middleName: String? { __data["middleName"] }

            public init(
              givenName: String,
              surname: String,
              middleName: String? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.CustomerName.typename,
                "givenName": givenName,
                "surname": surname,
                "middleName": middleName,
              ])
            }
          }

          /// Customer.Profile.LocalizedLanguage
          ///
          /// Parent Type: `Lookup`
          nonisolated public struct LocalizedLanguage: UXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .fragment(IOSChinaUXLLookupFragment.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestInformationQuery.Data.Customer.Profile.LocalizedLanguage.self,
              IOSChinaUXLLookupFragment.self
            ] }

            /// Unique language-independent identifier
            public var code: String { __data["code"] }
            /// In-language description
            public var description: String? { __data["description"] }
            /// The enumeration code for this lookup value
            public var enumCode: String? { __data["enumCode"] }
            /// In-language  label
            public var label: String? { __data["label"] }

            public struct Fragments: FragmentContainer {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              public var iOSChinaUXLLookupFragment: IOSChinaUXLLookupFragment { _toFragment() }
            }

            public init(
              code: String,
              description: String? = nil,
              enumCode: String? = nil,
              label: String? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.Lookup.typename,
                "code": code,
                "description": description,
                "enumCode": enumCode,
                "label": label,
              ])
            }
          }
        }

        /// Customer.ContactInformation
        ///
        /// Parent Type: `CustomerContactInformation`
        nonisolated public struct ContactInformation: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.CustomerContactInformation }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("addresses", [Address?]?.self),
            .field("emails", [Email?]?.self),
            .field("phones", [Phone?]?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestInformationQuery.Data.Customer.ContactInformation.self
          ] }

          /// Physical addresses
          public var addresses: [Address?]? { __data["addresses"] }
          /// Email addresses
          public var emails: [Email?]? { __data["emails"] }
          /// Phone numbers
          public var phones: [Phone?]? { __data["phones"] }

          public init(
            addresses: [Address?]? = nil,
            emails: [Email?]? = nil,
            phones: [Phone?]? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": UXLGraph.Objects.CustomerContactInformation.typename,
              "addresses": addresses._fieldData,
              "emails": emails._fieldData,
              "phones": phones._fieldData,
            ])
          }

          /// Customer.ContactInformation.Address
          ///
          /// Parent Type: `CustomerAddress`
          nonisolated public struct Address: UXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.CustomerAddress }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("address", Address?.self),
              .field("localizedAddress", LocalizedAddress?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestInformationQuery.Data.Customer.ContactInformation.Address.self
            ] }

            /// Address details
            public var address: Address? { __data["address"] }
            /// Localized Address
            public var localizedAddress: LocalizedAddress? { __data["localizedAddress"] }

            public init(
              address: Address? = nil,
              localizedAddress: LocalizedAddress? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.CustomerAddress.typename,
                "address": address._fieldData,
                "localizedAddress": localizedAddress._fieldData,
              ])
            }

            /// Customer.ContactInformation.Address.Address
            ///
            /// Parent Type: `CustomerAddressDetails`
            nonisolated public struct Address: UXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.CustomerAddressDetails }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("line1", String?.self),
                .field("line2", String?.self),
                .field("line3", String?.self),
                .field("city", String?.self),
                .field("stateProvince", String?.self),
                .field("postalCode", String?.self),
                .field("country", Country?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestInformationQuery.Data.Customer.ContactInformation.Address.Address.self
              ] }

              /// First part of the address, for example, '10400 Fernwood Road'
              public var line1: String? { __data["line1"] }
              /// Second line for additional address information
              public var line2: String? { __data["line2"] }
              /// Third line for additional address information
              public var line3: String? { __data["line3"] }
              /// City
              public var city: String? { __data["city"] }
              /// State or province
              public var stateProvince: String? { __data["stateProvince"] }
              /// Postal (Zip) code of customer
              public var postalCode: String? { __data["postalCode"] }
              /// Country
              public var country: Country? { __data["country"] }

              public init(
                line1: String? = nil,
                line2: String? = nil,
                line3: String? = nil,
                city: String? = nil,
                stateProvince: String? = nil,
                postalCode: String? = nil,
                country: Country? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": UXLGraph.Objects.CustomerAddressDetails.typename,
                  "line1": line1,
                  "line2": line2,
                  "line3": line3,
                  "city": city,
                  "stateProvince": stateProvince,
                  "postalCode": postalCode,
                  "country": country._fieldData,
                ])
              }

              /// Customer.ContactInformation.Address.Address.Country
              ///
              /// Parent Type: `Lookup`
              nonisolated public struct Country: UXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .fragment(IOSChinaUXLLookupFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestInformationQuery.Data.Customer.ContactInformation.Address.Address.Country.self,
                  IOSChinaUXLLookupFragment.self
                ] }

                /// Unique language-independent identifier
                public var code: String { __data["code"] }
                /// In-language description
                public var description: String? { __data["description"] }
                /// The enumeration code for this lookup value
                public var enumCode: String? { __data["enumCode"] }
                /// In-language  label
                public var label: String? { __data["label"] }

                public struct Fragments: FragmentContainer {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public var iOSChinaUXLLookupFragment: IOSChinaUXLLookupFragment { _toFragment() }
                }

                public init(
                  code: String,
                  description: String? = nil,
                  enumCode: String? = nil,
                  label: String? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": UXLGraph.Objects.Lookup.typename,
                    "code": code,
                    "description": description,
                    "enumCode": enumCode,
                    "label": label,
                  ])
                }
              }
            }

            /// Customer.ContactInformation.Address.LocalizedAddress
            ///
            /// Parent Type: `CustomerAddressDetails`
            nonisolated public struct LocalizedAddress: UXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.CustomerAddressDetails }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .field("line1", String?.self),
                .field("line2", String?.self),
                .field("line3", String?.self),
                .field("city", String?.self),
                .field("stateProvince", String?.self),
                .field("postalCode", String?.self),
                .field("country", Country?.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestInformationQuery.Data.Customer.ContactInformation.Address.LocalizedAddress.self
              ] }

              /// First part of the address, for example, '10400 Fernwood Road'
              public var line1: String? { __data["line1"] }
              /// Second line for additional address information
              public var line2: String? { __data["line2"] }
              /// Third line for additional address information
              public var line3: String? { __data["line3"] }
              /// City
              public var city: String? { __data["city"] }
              /// State or province
              public var stateProvince: String? { __data["stateProvince"] }
              /// Postal (Zip) code of customer
              public var postalCode: String? { __data["postalCode"] }
              /// Country
              public var country: Country? { __data["country"] }

              public init(
                line1: String? = nil,
                line2: String? = nil,
                line3: String? = nil,
                city: String? = nil,
                stateProvince: String? = nil,
                postalCode: String? = nil,
                country: Country? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": UXLGraph.Objects.CustomerAddressDetails.typename,
                  "line1": line1,
                  "line2": line2,
                  "line3": line3,
                  "city": city,
                  "stateProvince": stateProvince,
                  "postalCode": postalCode,
                  "country": country._fieldData,
                ])
              }

              /// Customer.ContactInformation.Address.LocalizedAddress.Country
              ///
              /// Parent Type: `Lookup`
              nonisolated public struct Country: UXLGraph.SelectionSet {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
                @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                  .field("__typename", String.self),
                  .fragment(IOSChinaUXLLookupFragment.self),
                ] }
                @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                  IOSChinaGuestInformationQuery.Data.Customer.ContactInformation.Address.LocalizedAddress.Country.self,
                  IOSChinaUXLLookupFragment.self
                ] }

                /// Unique language-independent identifier
                public var code: String { __data["code"] }
                /// In-language description
                public var description: String? { __data["description"] }
                /// The enumeration code for this lookup value
                public var enumCode: String? { __data["enumCode"] }
                /// In-language  label
                public var label: String? { __data["label"] }

                public struct Fragments: FragmentContainer {
                  @_spi(Unsafe) public let __data: DataDict
                  @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                  public var iOSChinaUXLLookupFragment: IOSChinaUXLLookupFragment { _toFragment() }
                }

                public init(
                  code: String,
                  description: String? = nil,
                  enumCode: String? = nil,
                  label: String? = nil
                ) {
                  self.init(unsafelyWithData: [
                    "__typename": UXLGraph.Objects.Lookup.typename,
                    "code": code,
                    "description": description,
                    "enumCode": enumCode,
                    "label": label,
                  ])
                }
              }
            }
          }

          /// Customer.ContactInformation.Email
          ///
          /// Parent Type: `CustomerEmailAddress`
          nonisolated public struct Email: UXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.CustomerEmailAddress }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("address", String.self),
              .field("primary", Bool?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestInformationQuery.Data.Customer.ContactInformation.Email.self
            ] }

            /// Email address
            public var address: String { __data["address"] }
            /// Is this primary email address
            public var primary: Bool? { __data["primary"] }

            public init(
              address: String,
              primary: Bool? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.CustomerEmailAddress.typename,
                "address": address,
                "primary": primary,
              ])
            }
          }

          /// Customer.ContactInformation.Phone
          ///
          /// Parent Type: `CustomerPhone`
          nonisolated public struct Phone: UXLGraph.SelectionSet {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.CustomerPhone }
            @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
              .field("__typename", String.self),
              .field("country", Country?.self),
              .field("number", String?.self),
              .field("type", Type_SelectionSet?.self),
            ] }
            @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
              IOSChinaGuestInformationQuery.Data.Customer.ContactInformation.Phone.self
            ] }

            /// list of countries, to choose the code (prefix) number - ex: India - +91, Canada - +1
            public var country: Country? { __data["country"] }
            /// Phone number
            public var number: String? { __data["number"] }
            /// Type of the phone number
            public var type: Type_SelectionSet? { __data["type"] }

            public init(
              country: Country? = nil,
              number: String? = nil,
              type: Type_SelectionSet? = nil
            ) {
              self.init(unsafelyWithData: [
                "__typename": UXLGraph.Objects.CustomerPhone.typename,
                "country": country._fieldData,
                "number": number,
                "type": type._fieldData,
              ])
            }

            /// Customer.ContactInformation.Phone.Country
            ///
            /// Parent Type: `Lookup`
            nonisolated public struct Country: UXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaUXLLookupFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestInformationQuery.Data.Customer.ContactInformation.Phone.Country.self,
                IOSChinaUXLLookupFragment.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }
              /// The enumeration code for this lookup value
              public var enumCode: String? { __data["enumCode"] }
              /// In-language  label
              public var label: String? { __data["label"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaUXLLookupFragment: IOSChinaUXLLookupFragment { _toFragment() }
              }

              public init(
                code: String,
                description: String? = nil,
                enumCode: String? = nil,
                label: String? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": UXLGraph.Objects.Lookup.typename,
                  "code": code,
                  "description": description,
                  "enumCode": enumCode,
                  "label": label,
                ])
              }
            }

            /// Customer.ContactInformation.Phone.Type_SelectionSet
            ///
            /// Parent Type: `Lookup`
            nonisolated public struct Type_SelectionSet: UXLGraph.SelectionSet {
              @_spi(Unsafe) public let __data: DataDict
              @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

              @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.Lookup }
              @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
                .field("__typename", String.self),
                .fragment(IOSChinaUXLLookupFragment.self),
              ] }
              @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
                IOSChinaGuestInformationQuery.Data.Customer.ContactInformation.Phone.Type_SelectionSet.self,
                IOSChinaUXLLookupFragment.self
              ] }

              /// Unique language-independent identifier
              public var code: String { __data["code"] }
              /// In-language description
              public var description: String? { __data["description"] }
              /// The enumeration code for this lookup value
              public var enumCode: String? { __data["enumCode"] }
              /// In-language  label
              public var label: String? { __data["label"] }

              public struct Fragments: FragmentContainer {
                @_spi(Unsafe) public let __data: DataDict
                @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

                public var iOSChinaUXLLookupFragment: IOSChinaUXLLookupFragment { _toFragment() }
              }

              public init(
                code: String,
                description: String? = nil,
                enumCode: String? = nil,
                label: String? = nil
              ) {
                self.init(unsafelyWithData: [
                  "__typename": UXLGraph.Objects.Lookup.typename,
                  "code": code,
                  "description": description,
                  "enumCode": enumCode,
                  "label": label,
                ])
              }
            }
          }
        }

        /// Customer.QrCode
        ///
        /// Parent Type: `AccountQrCode`
        nonisolated public struct QrCode: UXLGraph.SelectionSet {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLGraph.Objects.AccountQrCode }
          @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
            .field("__typename", String.self),
            .field("encryptedPayLoad", String?.self),
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaGuestInformationQuery.Data.Customer.QrCode.self
          ] }

          /// Encrypted Payload
          public var encryptedPayLoad: String? { __data["encryptedPayLoad"] }

          public init(
            encryptedPayLoad: String? = nil
          ) {
            self.init(unsafelyWithData: [
              "__typename": UXLGraph.Objects.AccountQrCode.typename,
              "encryptedPayLoad": encryptedPayLoad,
            ])
          }
        }
      }
    }
  }

}