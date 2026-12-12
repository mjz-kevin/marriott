// @generated
// This file was automatically generated and should not be edited.

@_exported import ApolloAPI
@_spi(Execution) @_spi(Unsafe) import ApolloAPI

public extension UXLCommonGraph {
  struct IOSChinaFacilitiesInformationFragment: UXLCommonGraph.SelectionSet, Fragment {
    public static var fragmentDefinition: StaticString {
      #"fragment iOSChinaFacilitiesInformationFragment on Property { __typename facilitiesAndServices { __typename categoryType { __typename code } description details { __typename key value lookupId } } }"#
    }

    @_spi(Unsafe) public let __data: DataDict
    @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

    @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Interfaces.Property }
    @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
      .field("__typename", String.self),
      .field("facilitiesAndServices", [FacilitiesAndService?]?.self),
    ] }
    @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
      IOSChinaFacilitiesInformationFragment.self
    ] }

    /// FacilitiesAndServices of the property
    public var facilitiesAndServices: [FacilitiesAndService?]? { __data["facilitiesAndServices"] }

    /// FacilitiesAndService
    ///
    /// Parent Type: `HotelFacilitiesAndServices`
    public struct FacilitiesAndService: UXLCommonGraph.SelectionSet {
      @_spi(Unsafe) public let __data: DataDict
      @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

      @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.HotelFacilitiesAndServices }
      @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
        .field("__typename", String.self),
        .field("categoryType", CategoryType?.self),
        .field("description", String?.self),
        .field("details", [Detail?]?.self),
      ] }
      @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
        IOSChinaFacilitiesInformationFragment.FacilitiesAndService.self
      ] }

      /// Indicates possible property facilities and services category types
      public var categoryType: CategoryType? { __data["categoryType"] }
      /// description of the facilities and services details
      public var description: String? { __data["description"] }
      /// Specific facilities and services descriptions
      public var details: [Detail?]? { __data["details"] }

      /// FacilitiesAndService.CategoryType
      ///
      /// Parent Type: `Lookup`
      public struct CategoryType: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.Lookup }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("code", String.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaFacilitiesInformationFragment.FacilitiesAndService.CategoryType.self
        ] }

        /// Unique language-independent identifier
        public var code: String { __data["code"] }
      }

      /// FacilitiesAndService.Detail
      ///
      /// Parent Type: `FacilitiesAndServicesDetails`
      public struct Detail: UXLCommonGraph.SelectionSet {
        @_spi(Unsafe) public let __data: DataDict
        @_spi(Unsafe) public init(_dataDict: DataDict) { __data = _dataDict }

        @_spi(Execution) public static var __parentType: any ApolloAPI.ParentType { UXLCommonGraph.Objects.FacilitiesAndServicesDetails }
        @_spi(Execution) public static var __selections: [ApolloAPI.Selection] { [
          .field("__typename", String.self),
          .field("key", String?.self),
          .field("value", String?.self),
          .field("lookupId", String?.self),
        ] }
        @_spi(Execution) public static var __fulfilledFragments: [any ApolloAPI.SelectionSet.Type] { [
          IOSChinaFacilitiesInformationFragment.FacilitiesAndService.Detail.self
        ] }

        /// Terms
        public var key: String? { __data["key"] }
        /// Details of key
        public var value: String? { __data["value"] }
        /// LookupId of key
        public var lookupId: String? { __data["lookupId"] }
      }
    }
  }

}