//
//  TestUserData.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 3/25/25.
//

import Foundation

/// Represents test user account data for loyalty program members.
///
/// Use this structure to define test users with specific member attributes
/// for UI testing scenarios.
public struct TestUserData {
    /// User's first name
    public let firstName: String

    /// User's last name
    public let lastName: String

    /// User's email address
    public let email: String

    /// Loyalty member number
    public let memberNumber: String

    /// Account password
    public let password: String

    /// Loyalty tier level (e.g., "Silver Elite", "Gold Elite", "Platinum Elite")
    public let tierLevel: String

    /// Formatted points balance (e.g., "99,999,999")
    public let points: String

    /// Creates a new test user.
    ///
    /// - Parameters:
    ///   - firstName: User's first name
    ///   - lastName: User's last name
    ///   - email: User's email address
    ///   - memberNumber: Loyalty member number
    ///   - password: Account password
    ///   - tierLevel: Loyalty tier level
    ///   - points: Formatted points balance
    public init(firstName: String, lastName: String, email: String, memberNumber: String, password: String, tierLevel: String, points: String) {
        self.firstName = firstName
        self.lastName = lastName
        self.email = email
        self.memberNumber = memberNumber
        self.password = password
        self.tierLevel = tierLevel
        self.points = points
    }
}

/// Predefined test users for loyalty program testing scenarios.
///
/// Provides ready-to-use test accounts across different tier levels,
/// from base Member to Ambassador Elite.
///
/// Example:
/// ```swift
/// // Use a Platinum Elite test user
/// let user = TestUsers.platinumElite
/// loginPage.login(email: user.email, password: user.password)
/// ```
@MainActor
public enum TestUsers {
    /// Silver Elite tier test user with 99,999,999 points
    public static let silverElite = TestUserData(
        firstName: "Sullivan",
        lastName: "Cuevas",
        email: "Sullivan_C@yopmail.com",
        memberNumber: "522021080",
        password: "Marriott#1",
        tierLevel: "Silver Elite",
        points: "99,999,999"
    )

    /// Gold Elite tier test user with 99,642,209 points
    public static let goldElite = TestUserData(
        firstName: "Cynthia",
        lastName: "Stafford",
        email: "Cynthia_S@yopmail.com",
        memberNumber: "525860336",
        password: "Marriott#1",
        tierLevel: "Gold Elite",
        points: "99,642,209"
    )

    /// Platinum Elite tier test user with 99,684,999 points
    public static let platinumElite = TestUserData(
        firstName: "Lilianna",
        lastName: "Yu",
        email: "Lilianna_Y@yopmail.com",
        memberNumber: "523301614",
        password: "Marriott#1",
        tierLevel: "Platinum Elite",
        points: "99,684,999"
    )

    /// Titanium Elite tier test user with 99,876,832 points
    public static let titaniumElite = TestUserData(
        firstName: "Kameron",
        lastName: "Schneider",
        email: "Kameron_S@yopmail.com",
        memberNumber: "525235638",
        password: "Marriott#1",
        tierLevel: "Titanium Elite",
        points: "99,876,832"
    )

    /// Ambassador Elite tier test user with 99,926,832 points
    public static let ambassadorElite = TestUserData(
        firstName: "Ajay",
        lastName: "Pandey",
        email: "ajay_p@yopmail.com",
        memberNumber: "526964228",
        password: "Marriott@123",
        tierLevel: "Ambassador Elite",
        points: "99,926,832"
    )

    /// Base member tier test user with 955,500 points (less than 1 million)
    public static let memberLessThan1M = TestUserData(
        firstName: "Charles",
        lastName: "Xavier",
        email: "charles.x@yopmail.com",
        memberNumber: "562165292",
        password: "Marriott@123",
        tierLevel: "Member",
        points: "955,500"
    )

    /// Base member tier test user with exactly 1,000,000 points
    public static let member1M = TestUserData(
        firstName: "Scott",
        lastName: "Summers",
        email: "scott.summers@yopmail.com",
        memberNumber: "561763980",
        password: "Marriott@123",
        tierLevel: "Member",
        points: "1,000,000"
    )

    /// Base member tier test user with 200,000 points
    public static let member200K = TestUserData(
        firstName: "Tony",
        lastName: "Finau",
        email: "tony.f@yopmail.com",
        memberNumber: "562359580",
        password: "Marriott@123",
        tierLevel: "Member",
        points: "200,000"
    )
}
