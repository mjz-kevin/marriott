// @generated
// This file was automatically generated and should not be edited.

import ApolloAPI

public extension BookingUXLGraph.Unions {
  /// The different kinds of responses possible when an order is being updated
  static let CommerceUpdateOrderLineItemResponse = Union(
    name: "CommerceUpdateOrderLineItemResponse",
    possibleTypes: [
      BookingUXLGraph.Objects.CommerceOrder.self,
      BookingUXLGraph.Objects.UserInputError.self,
      BookingUXLGraph.Objects.InvalidOrderIdError.self,
      BookingUXLGraph.Objects.InvalidOrderLineItemIdError.self,
      BookingUXLGraph.Objects.InvalidGuestsIdError.self,
      BookingUXLGraph.Objects.ReservationNotModifiableError.self,
      BookingUXLGraph.Objects.InvalidCartIdError.self,
      BookingUXLGraph.Objects.InvalidPaymentMethodError.self,
      BookingUXLGraph.Objects.InvalidCertificateNumError.self,
      BookingUXLGraph.Objects.PaymentMethodApplyError.self,
      BookingUXLGraph.Objects.InvalidNumOfChildrenError.self,
      BookingUXLGraph.Objects.InvalidCountryInformationError.self,
      BookingUXLGraph.Objects.InvalidEmailFormatError.self,
      BookingUXLGraph.Objects.InvalidPhoneInformationError.self,
      BookingUXLGraph.Objects.UnauthenticTravelAgentError.self,
      BookingUXLGraph.Objects.TravelAgentGenericError.self,
      BookingUXLGraph.Objects.InvalidArrivalDateFormatError.self,
      BookingUXLGraph.Objects.InvalidTravelAgentIdError.self,
      BookingUXLGraph.Objects.InvalidIataNumberError.self,
      BookingUXLGraph.Objects.InvalidIatanVerError.self,
      BookingUXLGraph.Objects.DoubleClickDetectedError.self,
      BookingUXLGraph.Objects.InvalidMarshaCodeFormatError.self,
      BookingUXLGraph.Objects.InvalidNumberOfNightsError.self,
      BookingUXLGraph.Objects.MaxBookArrivalError.self,
      BookingUXLGraph.Objects.MaxBookAccountError.self,
      BookingUXLGraph.Objects.InvalidGnrDateFormatError.self,
      BookingUXLGraph.Objects.UnknownConfirmationNumberError.self,
      BookingUXLGraph.Objects.MarshaCodeChangeNotAllowedError.self,
      BookingUXLGraph.Objects.InvalidCombinationOfConfirmationNoAndGnrDateError.self,
      BookingUXLGraph.Objects.NoCertificatesLeftError.self,
      BookingUXLGraph.Objects.HotelAlreadyBookedError.self,
      BookingUXLGraph.Objects.ModifyBookingNotAllowed.self,
      BookingUXLGraph.Objects.AuthenticationError.self,
      BookingUXLGraph.Objects.PreconditionFailedError.self,
      BookingUXLGraph.Objects.NotFoundError.self,
      BookingUXLGraph.Objects.InternalServerError.self,
      BookingUXLGraph.Objects.ServiceUnavailableError.self,
      BookingUXLGraph.Objects.ForbiddenError.self,
      BookingUXLGraph.Objects.ResponseError.self,
      BookingUXLGraph.Objects.BadRequest.self
    ]
  )
}