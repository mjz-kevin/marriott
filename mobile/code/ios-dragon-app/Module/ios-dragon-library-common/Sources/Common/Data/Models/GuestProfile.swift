//
//  GuestProfile.swift
// 
//
//  Created by mai092 on 2025/11/26.
//

import Observation
import Common

@Observable
public final class GuestProfile: Hashable {
    public var id: String? = nil
    public var memberNo: String?
    public var familyName: String
    public var transliteratedfamilyName: String?
    public var givenName: String
    public var transliteratedGivenName: String?
    public var phoneNumber: String
    public var email: String
    public var alternateEmail: String?
    public var state: String?
    public var city: String?
    public var transliteratedCity: String?
    public var address1: String?
    public var transliteratedAddress1: String?
    public var address2: String?
    public var transliteratedAddress2: String?
    public var postalCode: String?
    public var currentPointsBalance: Int = 0

    public init(memberNo: String? = nil,
         familyName: String,
         givenName: String,
         transliteratedfamilyName: String? = nil,
         transliteratedGivenName: String? = nil,
         phoneNumber: String,
         email: String,
         alternateEmail: String? = nil,
         state: String? = nil,
         city: String? = nil,
         address1: String? = nil,
         address2: String? = nil,
         postalCode: String? = nil,
         currentPointsBalance: Int = 0
    ) {
        self.memberNo = memberNo
        self.familyName = familyName
        self.givenName = givenName
        self.transliteratedfamilyName = transliteratedfamilyName
        self.transliteratedGivenName = transliteratedGivenName
        self.phoneNumber = phoneNumber
        self.email = email
        self.alternateEmail = alternateEmail
        self.state = state
        self.city = city
        self.address1 = address1
        self.address2 = address2
        self.postalCode = postalCode
        self.currentPointsBalance = currentPointsBalance
    }

    static public var `default`: GuestProfile {
        GuestProfile(familyName: "", givenName: "", phoneNumber: "", email: "")
    }

    public var isEmpty: Bool {
        familyName.isEmpty && givenName.isEmpty && phoneNumber.isEmpty
    }

    public func copy() -> GuestProfile {
        .init(memberNo: memberNo,
              familyName: familyName,
              givenName: givenName,
              transliteratedfamilyName: transliteratedfamilyName,
              transliteratedGivenName: transliteratedGivenName,
              phoneNumber: phoneNumber,
              email: email,
              alternateEmail: alternateEmail,
              state: state,
              city: city,
              address1: address1,
              address2: address2,
              postalCode: postalCode,
              currentPointsBalance: currentPointsBalance
        )
    }

    public func copyValues(from profile: GuestProfile) {
        self.id = profile.id
        self.memberNo = profile.memberNo
        self.familyName = profile.familyName
        self.transliteratedfamilyName = profile.transliteratedfamilyName
        self.givenName = profile.givenName
        self.transliteratedGivenName = profile.transliteratedGivenName
        self.phoneNumber = profile.phoneNumber
        self.email = profile.email
        self.alternateEmail = profile.alternateEmail
        self.state = profile.state
        self.city = profile.city
        self.transliteratedCity = profile.transliteratedCity
        self.address1 = profile.address1
        self.transliteratedAddress1 = profile.transliteratedAddress1
        self.address2 = profile.address2
        self.transliteratedAddress2 = profile.transliteratedAddress2
        self.postalCode = profile.postalCode
        self.currentPointsBalance = profile.currentPointsBalance
    }

    public static func == (lhs: GuestProfile, rhs: GuestProfile) -> Bool {
        return lhs === rhs
    }

    public func hash(into hasher: inout Hasher) {
        hasher.combine(ObjectIdentifier(self))
    }
}
