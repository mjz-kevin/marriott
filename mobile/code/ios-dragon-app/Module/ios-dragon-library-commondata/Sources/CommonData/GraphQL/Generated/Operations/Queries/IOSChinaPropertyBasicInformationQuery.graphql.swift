// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaPropertyBasicInformationQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaPropertyBasicInformationQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaPropertyBasicInformationQuery($marshaCode: ID!) { property(id: $marshaCode) { __typename ...iOSChinaPropertyInformationFragment } contactlessFeatures(propertyIds: [$marshaCode]) { __typename ...iOSChinaCommonDataContactlessFeaturesFragment } }"#,
        fragments: [IOSChinaCommonDataContactlessFeaturesFragment.self, IOSChinaCommonDataDacImageFragment.self, IOSChinaCommonDataMediaGalleryFragment.self, IOSChinaCommonDataProductImageFragment.self, IOSChinaPropertyInformationFragment.self]
      ))

    public var marshaCode: ID

    public init(marshaCode: ID) {
      self.marshaCode = marshaCode
    }

    @_spi(Unsafe) public var __variables: Variables? { ["marshaCode": marshaCode] }

    public struct Data: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("property", Property?.self, arguments: ["id": .variable("marshaCode")]),
        .field("contactlessFeatures", [ContactlessFeature?]?.self, arguments: ["propertyIds": [.variable("marshaCode")]]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyBasicInformationQuery.Data.self
      ] }

      /// Retrieve data on a single property
      public var property: Property? { __data["property"] }
      public var contactlessFeatures: [ContactlessFeature?]? { __data["contactlessFeatures"] }

      /// Property
      ///
      /// Parent Type: `Property`
      public struct Property: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaPropertyInformationFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInformationQuery.Data.Property.self,
          IOSChinaPropertyInformationFragment.self
        ] }

        /// Unique property code
        public var id: UXLCommonGraph.ID { __data["id"] }
        /// Essential information about the property
        public var basicInformation: BasicInformation? { __data["basicInformation"] }
        /// Contact information for the property
        public var contactInformation: ContactInformation? { __data["contactInformation"] }
        /// Review of the property
        public var reviews: Reviews? { __data["reviews"] }
        /// Types of payment methods that can be used to pay at this property, for example credit cards.
        public var acceptedPaymentMethods: AcceptedPaymentMethods? { __data["acceptedPaymentMethods"] }
        /// Search facets tagged to the property
        public var matchingSearchFacets: [MatchingSearchFacet?]? { __data["matchingSearchFacets"] }

        public var asHotel: AsHotel? { _asInlineFragment() }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaPropertyInformationFragment: IOSChinaPropertyInformationFragment { _toFragment() }
        }

        public typealias BasicInformation = IOSChinaPropertyInformationFragment.BasicInformation

        public typealias ContactInformation = IOSChinaPropertyInformationFragment.ContactInformation

        public typealias Reviews = IOSChinaPropertyInformationFragment.Reviews

        public typealias AcceptedPaymentMethods = IOSChinaPropertyInformationFragment.AcceptedPaymentMethods

        public typealias MatchingSearchFacet = IOSChinaPropertyInformationFragment.MatchingSearchFacet

        /// Property.AsHotel
        ///
        /// Parent Type: `Hotel`
        public struct AsHotel: UXLCommonGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaPropertyBasicInformationQuery.Data.Property
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Hotel }
          @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInformationQuery.Data.Property.self,
            IOSChinaPropertyInformationFragment.self,
            IOSChinaPropertyInformationFragment.AsHotel.self
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInformationQuery.Data.Property.self,
            IOSChinaPropertyBasicInformationQuery.Data.Property.AsHotel.self,
            IOSChinaPropertyInformationFragment.self,
            IOSChinaPropertyInformationFragment.AsHotel.self
          ] }

          /// Unique property code
          public var id: UXLCommonGraph.ID { __data["id"] }
          /// Essential information about the property
          public var basicInformation: BasicInformation? { __data["basicInformation"] }
          /// Contact information for the property
          public var contactInformation: ContactInformation? { __data["contactInformation"] }
          /// Review of the property
          public var reviews: Reviews? { __data["reviews"] }
          /// Types of payment methods that can be used to pay at this property, for example credit cards.
          public var acceptedPaymentMethods: AcceptedPaymentMethods? { __data["acceptedPaymentMethods"] }
          /// Search facets tagged to the property
          public var matchingSearchFacets: [MatchingSearchFacet?]? { __data["matchingSearchFacets"] }
          /// Media content for the property
          public var media: Media? { __data["media"] }

          public struct Fragments: FragmentContainer {
            @_spi(Unsafe) public let __data: DataDict
            @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

            public var iOSChinaPropertyInformationFragment: IOSChinaPropertyInformationFragment { _toFragment() }
          }

          public typealias BasicInformation = IOSChinaPropertyInformationFragment.BasicInformation

          public typealias ContactInformation = IOSChinaPropertyInformationFragment.ContactInformation

          public typealias Reviews = IOSChinaPropertyInformationFragment.Reviews

          public typealias AcceptedPaymentMethods = IOSChinaPropertyInformationFragment.AcceptedPaymentMethods

          public typealias MatchingSearchFacet = IOSChinaPropertyInformationFragment.MatchingSearchFacet

          public typealias Media = IOSChinaPropertyInformationFragment.AsHotel.Media
        }
      }

      /// ContactlessFeature
      ///
      /// Parent Type: `PropertyContactlessFeatures`
      public struct ContactlessFeature: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.PropertyContactlessFeatures }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaCommonDataContactlessFeaturesFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInformationQuery.Data.ContactlessFeature.self,
          IOSChinaCommonDataContactlessFeaturesFragment.self
        ] }

        /// MARSHA/DSP Code
        public var propertyCode: String? { __data["propertyCode"] }
        /// Whether mobile key is enabled
        public var mobileKeyEnabled: Bool? { __data["mobileKeyEnabled"] }

        public struct Fragments: FragmentContainer {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public var iOSChinaCommonDataContactlessFeaturesFragment: IOSChinaCommonDataContactlessFeaturesFragment { _toFragment() }
        }
      }
    }
  }

}