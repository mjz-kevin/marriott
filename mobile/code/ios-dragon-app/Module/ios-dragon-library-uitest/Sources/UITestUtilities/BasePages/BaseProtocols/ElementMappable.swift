//
//  ElementMappable.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 9/12/25.
//

import XCTest

/// A page protocol that combines `Page` with typed element mapping.
///
/// Use this protocol for page objects that need type-safe element access through
/// enum-based element identifiers.
///
/// Example:
/// ```swift
/// struct ProfilePage: BasePage {
///     enum Elements: String, ElementMappable {
///         case nameField = "profile.nameField"
///         case emailField = "profile.emailField"
///         case saveButton = "profile.saveButton"
///
///         var elementType: XCUIElement.ElementType {
///             switch self {
///             case .nameField, .emailField: return .textField
///             case .saveButton: return .button
///             }
///         }
///     }
///
///     typealias PageElements = Elements
///     let app: XCUIApplication
/// }
/// ```
public protocol BasePage: Page {
    /// The enum type that defines all elements on this page
    associatedtype PageElements: ElementMappable

    /// Checks if the page is showing by verifying a specific set of elements.
    ///
    /// - Parameter elements: The set of elements that should be visible
    /// - Returns: `true` if all specified elements are showing
    /// - Throws: An error if verification fails
    func isShowing(_ elements: Set<PageElements>) throws -> Bool
}

/// Protocol for enum-based element identification with support for parent-child relationships.
///
/// Implement this protocol on an enum to create type-safe element identifiers for page objects.
/// Supports dot notation for child elements (e.g., "parent.child").
///
/// Requirements:
/// - Must be a String-based enum
/// - Must conform to `CaseIterable` and `Hashable`
/// - Must provide `elementType` for each case
///
/// Example:
/// ```swift
/// enum LoginElements: String, ElementMappable {
///     case emailField = "login.email"
///     case passwordField = "login.password"
///     case submitButton = "loginButton"
///
///     var elementType: XCUIElement.ElementType {
///         switch self {
///         case .emailField, .passwordField: return .textField
///         case .submitButton: return .button
///         }
///     }
/// }
/// ```
public protocol ElementMappable: RawRepresentable, CaseIterable, Hashable where RawValue == String {
    /// The XCUIElement type for this element (button, textField, etc.)
    var elementType: XCUIElement.ElementType { get }
}

/// Provides helper properties for parsing parent-child element relationships.
///
/// Elements can use dot notation (e.g., "parent.child") to represent nested UI hierarchies.
extension ElementMappable {
    /// Indicates whether this element is a child of another element.
    ///
    /// Returns `true` if the raw value contains a dot (e.g., "parent.child").
    var isChildElement: Bool {
        return rawValue.contains(".")
    }

    /// The parent element identifier for child elements.
    ///
    /// For "parent.child", returns "parent". Returns `nil` for top-level elements.
    var parentElementId: String? {
        guard isChildElement else { return nil }
        return rawValue.components(separatedBy: ".").first
    }

    /// The child element identifier for nested elements.
    ///
    /// For "parent.child", returns "child". Returns `nil` for top-level elements.
    var childElementId: String? {
        guard isChildElement else { return nil }
        return rawValue.components(separatedBy: ".").last
    }
}
