// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension UXLCommonGraph {
  enum OffersSearchFacetType: String, EnumType {
    /// Brands
    case brands = "BRANDS"
    /// City
    case cities = "CITIES"
    /// Countries / Regions
    case countries = "COUNTRIES"
    /// States / Provinces
    case states = "STATES"
    /// Offer Flag associated during offer creation
    case offerFlags = "OFFER_FLAGS"
    /// Offer Tag associated during offer creation
    case offerTags = "OFFER_TAGS"
    /// Audience associated
    ///
    /// **Deprecated**: As per Requirement
    case audience = "AUDIENCE"
    /// Offer Member level for associated to the offer
    case memberLevel = "MEMBER_LEVEL"
    /// Max of two values can be specied. It will consider as range. If only one is provide, it will be applied as radius. This facet will be applied only when the lat/long is present in the queries
    case distanceRange = "DISTANCE_RANGE"
    /// Locale for associated to the offer
    case locale = "LOCALE"
    /// Sub-brands associated to the offer
    case subBrands = "SUB_BRANDS"
    /// Outlet-types associated to the offer
    case outletType = "OUTLET_TYPE"
    /// Outlet-cuisines associated to the offer
    case outletCuisine = "OUTLET_CUISINE"
    /// amenities associated to the offer
    case amenities = "AMENITIES"
    /// property-types associated to the offer
    case propertyTypes = "PROPERTY_TYPES"
    /// activities-on-site associated to the offer
    case activities = "ACTIVITIES"
    /// meetings-and-events associated to the offer
    case meetingsEvents = "MEETINGS_EVENTS"
    /// transportation-types associated to the offer
    case transportationTypes = "TRANSPORTATION_TYPES"
    /// leisure-region associated to the offer
    case leisureRegions = "LEISURE_REGIONS"
  }

}