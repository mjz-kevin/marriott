// @generated
// This file was automatically generated and should not be edited.

@_spi(Internal) import ApolloAPI

public extension TripsUXLGraph {
  /// Type of house keeping service level
  enum HotelOpsHouseKeepingService: String, EnumType {
    /// Indicates that housekeeping services have been declined
    case decline = "DECLINE"
    /// Indicates that full housekeeping services are provided
    case full = "FULL"
    /// Denotes limited housekeeping services
    case limited = "LIMITED"
    /// Indicates that no housekeeping services are provided
    case noService = "NO_SERVICE"
    /// Refers to housekeeping services aimed at refreshing the room
    case refresh = "REFRESH"
  }

}