// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaPropertyBasicInformationListQuery: GraphQLQuery {
    public static let operationName: String = "iOSChinaPropertyBasicInformationListQuery"
    public static let operationDocument: ApolloAPI.OperationDocument = .init(
      definition: .init(
        #"query iOSChinaPropertyBasicInformationListQuery($ids: [ID!]!) { propertiesByIds(ids: $ids) { __typename ...iOSChinaPropertyInformationFragment } contactlessFeatures(propertyIds: $ids) { __typename ...iOSChinaCommonDataContactlessFeaturesFragment } }"#,
        fragments: [IOSChinaCommonDataContactlessFeaturesFragment.self, IOSChinaCommonDataDacImageFragment.self, IOSChinaCommonDataMediaGalleryFragment.self, IOSChinaCommonDataProductImageFragment.self, IOSChinaPropertyInformationFragment.self]
      ))

    public var ids: [ID]

    public init(ids: [ID]) {
      self.ids = ids
    }

    @_spi(Unsafe) public var __variables: Variables? { ["ids": ids] }

    public struct Data: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Query }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("propertiesByIds", [PropertiesById?]?.self, arguments: ["ids": .variable("ids")]),
        .field("contactlessFeatures", [ContactlessFeature?]?.self, arguments: ["propertyIds": .variable("ids")]),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaPropertyBasicInformationListQuery.Data.self
      ] }

      /// Retrieve data on a list of properties
      public var propertiesByIds: [PropertiesById?]? { __data["propertiesByIds"] }
      public var contactlessFeatures: [ContactlessFeature?]? { __data["contactlessFeatures"] }

      /// PropertiesById
      ///
      /// Parent Type: `Property`
      public struct PropertiesById: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .fragment(IOSChinaPropertyInformationFragment.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaPropertyBasicInformationListQuery.Data.PropertiesById.self,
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

        /// PropertiesById.AsHotel
        ///
        /// Parent Type: `Hotel`
        public struct AsHotel: UXLCommonGraph.InlineFragment, ApolloAPI.CompositeInlineFragment {
          @_spi(Unsafe) public let __data: DataDict
          @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

          public typealias RootEntityType = IOSChinaPropertyBasicInformationListQuery.Data.PropertiesById
          @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Hotel }
          @_spi(Execution) public static var __mergedSources: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInformationListQuery.Data.PropertiesById.self,
            IOSChinaPropertyInformationFragment.self,
            IOSChinaPropertyInformationFragment.AsHotel.self
          ] }
          @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
            IOSChinaPropertyBasicInformationListQuery.Data.PropertiesById.self,
            IOSChinaPropertyBasicInformationListQuery.Data.PropertiesById.AsHotel.self,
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
          IOSChinaPropertyBasicInformationListQuery.Data.ContactlessFeature.self,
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