// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension ShopUXLGraph.Unions {
  /// Various possible statuses for calendar search
  static let CalendarSearchByPropertyResponseStatus = Union(
    name: "CalendarSearchByPropertyResponseStatus",
    possibleTypes: [
      ShopUXLGraph.Objects.ResponseSuccess.self,
      ShopUXLGraph.Objects.ResponseError.self,
      ShopUXLGraph.Objects.UserInputError.self,
      ShopUXLGraph.Objects.InvalidPropertyCodeError.self,
      ShopUXLGraph.Objects.InvalidStartDateError.self,
      ShopUXLGraph.Objects.InvalidEndDateError.self,
      ShopUXLGraph.Objects.InvalidEndDateRangeError.self,
      ShopUXLGraph.Objects.NoCalendarRatesAvailableError.self,
      ShopUXLGraph.Objects.DateRangeTooLongError.self,
      ShopUXLGraph.Objects.InvalidNumberOfGuestsError.self,
      ShopUXLGraph.Objects.InvalidNumOfChildrenError.self,
      ShopUXLGraph.Objects.InvalidDateFormatError.self,
      ShopUXLGraph.Objects.InvalidQuantityValueError.self,
      ShopUXLGraph.Objects.InvalidNumInPartyError.self,
      ShopUXLGraph.Objects.InvalidNumOfDaysError.self,
      ShopUXLGraph.Objects.EndDateLessThanStartDateError.self,
      ShopUXLGraph.Objects.InvalidAvailabilityDataFormatError.self,
      ShopUXLGraph.Objects.InvalidNumberOfAdultsError.self,
      ShopUXLGraph.Objects.ProvidedAdultAgeIgnoredError.self,
      ShopUXLGraph.Objects.WarningMessage.self
    ]
  )
}