//
//  ConditionalAssignment.swift
//  MarriottTrips
//
//  Created by Paul Kim on 7/6/25.
//

import Foundation

/// Safe conditional assignment operator that assigns only when values differ and are non-nil.
///
/// **Use Case**: Reduces unnecessary SwiftUI view updates and property observer triggers
/// by only assigning when values differ, while preventing accidental data clearing.
///
/// # Examples
///
/// ```swift
/// var name = "Alice"
/// name =? "Alice"  // No assignment - values are equal
/// name =? "Bob"    // Assigns "Bob"
///
/// var status: String? = "active"
/// status =? nil    // No assignment - preserves "active" (safe default)
/// status =? "pending"  // Assigns "pending"
///
/// var count = 5
/// let optionalCount: Int? = 10
/// count =? optionalCount  // Assigns 10 (unwraps optional)
///
/// let nilCount: Int? = nil
/// count =? nilCount  // No assignment - preserves 5 (safe)
/// ```
infix operator =?: AssignmentPrecedence

/// Assigns when values differ (both non-optional).
/// - Parameters:
///   - lhs: Non-optional variable to update
///   - rhs: Non-optional value to assign
public func =? <T: Equatable>(lhs: inout T, rhs: T) {
    if lhs != rhs {
        lhs = rhs
    }
}

/// Assigns when values differ and RHS is non-nil (safe default).
/// - Parameters:
///   - lhs: Optional variable to update
///   - rhs: Optional value to assign
public func =? <T: Equatable>(lhs: inout T?, rhs: T?) {
    if let rhs, lhs != rhs {
        lhs = rhs
    }
}

/// Assigns when RHS is non-nil and differs from LHS.
/// - Parameters:
///   - lhs: Non-optional variable to update
///   - rhs: Optional value to assign
public func =? <T: Equatable>(lhs: inout T, rhs: T?) {
    if let rhs, lhs != rhs {
        lhs = rhs
    }
}

/// Assigns when values differ (wraps RHS in Optional).
/// - Parameters:
///   - lhs: Optional variable to update
///   - rhs: Non-optional value to assign
public func =? <T: Equatable>(lhs: inout T?, rhs: T) {
    if lhs != rhs {
        lhs = rhs
    }
}


/// Conditional assignment operator that allows nil assignments when values differ.
///
/// **Use Case**: Reduces unnecessary SwiftUI view updates and property observer triggers
/// by only assigning when values differ, including nil assignments for intentional data clearing.
///
/// # Examples
///
/// ```swift
/// var status: String? = "active"
/// status =?! nil       // Assigns nil (clears status)
/// status =?! "pending" // Assigns "pending"
///
/// var config: String? = "default"
/// let update: String? = nil
/// config =?! update  // Assigns nil (intentional clear)
///
/// // Use when you need to explicitly clear values
/// userProfile.bio =?! apiResponse.bio  // Clears bio if response is nil
/// ```
infix operator =?!: AssignmentPrecedence

/// Assigns when values differ (both non-optional).
/// - Parameters:
///   - lhs: Non-optional variable to update
///   - rhs: Non-optional value to assign
public func =?! <T: Equatable>(lhs: inout T, rhs: T) {
    if lhs != rhs {
        lhs = rhs
    }
}

/// Assigns when values differ, including nil assignments.
/// - Parameters:
///   - lhs: Optional variable to update
///   - rhs: Optional value to assign (can be nil)
public func =?! <T: Equatable>(lhs: inout T?, rhs: T?) {
    if lhs != rhs {
        lhs = rhs
    }
}

/// Assigns when RHS is non-nil and differs from LHS.
/// - Parameters:
///   - lhs: Non-optional variable to update
///   - rhs: Optional value to assign
public func =?! <T: Equatable>(lhs: inout T, rhs: T?) {
    if let rhs, lhs != rhs {
        lhs = rhs
    }
}

/// Assigns when values differ (wraps RHS in Optional).
/// - Parameters:
///   - lhs: Optional variable to update
///   - rhs: Non-optional value to assign
public func =?! <T: Equatable>(lhs: inout T?, rhs: T) {
    if lhs != rhs {
        lhs = rhs
    }
}
