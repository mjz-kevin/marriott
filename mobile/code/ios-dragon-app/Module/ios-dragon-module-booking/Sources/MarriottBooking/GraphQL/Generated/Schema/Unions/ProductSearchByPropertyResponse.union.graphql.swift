// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Unions {
  /// Various possible statuses on searching products/product offers
  static let ProductSearchByPropertyResponse = Union(
    name: "ProductSearchByPropertyResponse",
    possibleTypes: [
      BookingUXLGraph.Objects.ProductSearchByPropertyConnection.self,
      BookingUXLGraph.Objects.InvalidStartDateError.self,
      BookingUXLGraph.Objects.InvalidEndDateError.self,
      BookingUXLGraph.Objects.NoMatchingProductsAvailableError.self,
      BookingUXLGraph.Objects.DateRangeTooLongError.self,
      BookingUXLGraph.Objects.InvalidNumberOfGuestsError.self,
      BookingUXLGraph.Objects.InvalidNumOfChildrenError.self,
      BookingUXLGraph.Objects.InvalidDateFormatError.self,
      BookingUXLGraph.Objects.InvalidQuantityValueError.self,
      BookingUXLGraph.Objects.InvalidNumInPartyError.self,
      BookingUXLGraph.Objects.RatesTemporarilyUnavailableError.self,
      BookingUXLGraph.Objects.InvalidNumOfDaysError.self,
      BookingUXLGraph.Objects.NotFoundError.self,
      BookingUXLGraph.Objects.PreconditionFailedError.self,
      BookingUXLGraph.Objects.InvalidPropertyCodeError.self,
      BookingUXLGraph.Objects.EndDateLessThanStartDateError.self,
      BookingUXLGraph.Objects.InvalidAvailabilityDataFormatError.self,
      BookingUXLGraph.Objects.InvalidNumberOfAdultsError.self,
      BookingUXLGraph.Objects.ProvidedAdultAgeIgnoredError.self,
      BookingUXLGraph.Objects.AuthenticationError.self,
      BookingUXLGraph.Objects.UserInputError.self,
      BookingUXLGraph.Objects.ResponseError.self,
      BookingUXLGraph.Objects.InternalServerError.self
    ]
  )
}