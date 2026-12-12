// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension UXLCommonGraph {
  /// Lowest Available Rates Sort Options
  enum SearchLowestAvailableRatesSortField: String, EnumType {
    /// Booking start date
    case bookingStartDate = "BOOKING_START_DATE"
    /// Booking end date
    case bookingEndDate = "BOOKING_END_DATE"
    /// Brand
    case brand = "BRAND"
    /// City
    case city = "CITY"
    /// Country
    case country = "COUNTRY"
    /// Distance (from destination)
    case distance = "DISTANCE"
    /// Guest Rating
    case guestRatings = "GUEST_RATINGS"
    /// Hotel category
    case hotelCategory = "HOTEL_CATEGORY"
    /// Largest event room
    case largestEventSpace = "LARGEST_EVENT_SPACE"
    /// Number of Guest rooms
    case numGuestRooms = "NUM_GUEST_ROOMS"
    /// Meeting/event rooms
    case numMeetingRooms = "NUM_MEETING_ROOMS"
    /// Number of Reviews
    case numReviews = "NUM_REVIEWS"
    /// Distance from offer
    case offerDistance = "OFFER_DISTANCE"
    /// Rewards points
    case points = "POINTS"
    /// Points of Interest
    case pointsOfInterest = "POINTS_OF_INTEREST"
    /// Price
    case price = "PRICE"
    /// Property Name
    case propertyName = "PROPERTY_NAME"
    /// Recommended: Nearest Distance with Higher Stars Count
    case recommended = "RECOMMENDED"
    /// Relevancy
    case relevancy = "RELEVANCY"
    /// Status
    case status = "STATUS"
  }

}