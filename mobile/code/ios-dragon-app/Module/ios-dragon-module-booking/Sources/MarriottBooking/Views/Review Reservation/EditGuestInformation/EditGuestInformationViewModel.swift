////
////  EditGuestInformationViewModel.swift
////  MarriottBooking
////
////  Created by mai092 on 2025/8/18.
////
//
import UXL
import Observation


struct GuestInfoFieldValidation {
    var givenNameError: String?
    var validateGivenName: Bool = false
    var surnameError: String?
    var validateSurname: Bool = false
    var phoneNumberError: String?
    var validatePhoneNumber: Bool = false
    var emailAddressError: String?
    var alternateEmailAddressError: String?
}
