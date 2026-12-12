// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension UXLCommonGraph.Unions {
  /// Various possible statuses on searching LAR by geolocation
  static let SearchLowestAvailableRatesByGeolocationStatus = Union(
    name: "SearchLowestAvailableRatesByGeolocationStatus",
    possibleTypes: [
      UXLCommonGraph.Objects.InvalidNumOfChildrenError.self,
      UXLCommonGraph.Objects.InvalidDateFormatError.self,
      UXLCommonGraph.Objects.InvalidQuantityValueError.self,
      UXLCommonGraph.Objects.InvalidNumInPartyError.self,
      UXLCommonGraph.Objects.ResponseError.self,
      UXLCommonGraph.Objects.ResponseSuccess.self,
      UXLCommonGraph.Objects.InvalidStartDateError.self,
      UXLCommonGraph.Objects.UnableToProcessRatesError.self,
      UXLCommonGraph.Objects.NoHotelsFoundInThisDestinationError.self,
      UXLCommonGraph.Objects.UserInputError.self,
      UXLCommonGraph.Objects.NotFoundError.self,
      UXLCommonGraph.Objects.InvalidDistanceError.self,
      UXLCommonGraph.Objects.InvalidLatitudeError.self,
      UXLCommonGraph.Objects.InvalidLongitudeError.self,
      UXLCommonGraph.Objects.InvalidNumOfDaysError.self,
      UXLCommonGraph.Objects.InvalidLimitError.self,
      UXLCommonGraph.Objects.InvalidTermsError.self,
      UXLCommonGraph.Objects.InvalidOffsetError.self
    ]
  )
}