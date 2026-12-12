//
//  PageObject.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 2/28/25.
//

import XCTest

/// Base class for simple page objects without typed element mapping.
///
/// Use this class when you don't need enum-based element definitions and prefer
/// direct element queries. For type-safe element access, use `BasePageObject` instead.
///
/// The optional `container` allows scoping element queries to a specific UI region,
/// useful for modals, sheets, or custom containers.
///
/// Example:
/// ```swift
/// class SimpleProfilePage: PageObject {
///     override func isShowing() throws -> Bool {
///         return app.navigationBars["Profile"].exists
///     }
///
///     func tapEditButton() {
///         app.buttons["editProfile"].tap()
///     }
/// }
/// ```
open class PageObject: Page {
    /// The XCUIApplication instance being tested
    public var app: XCUIApplication

    /// Optional container element to scope queries within
    public let container: XCUIElement?

    /// Creates a new page object.
    ///
    /// - Parameters:
    ///   - app: The XCUIApplication instance
    ///   - container: Optional container element to scope queries. Default is `nil`.
    public init(app: XCUIApplication, container: XCUIElement? = nil) {
        self.app = app
        self.container = container
    }

    /// Determines whether this page is currently visible.
    ///
    /// Subclasses must override this method to provide page-specific verification logic.
    ///
    /// - Returns: `true` if the page is showing
    /// - Throws: An error if verification fails
    open func isShowing() throws -> Bool {
        preconditionFailure("override")
    }

}

/// Generic page object base class with type-safe element access.
///
/// Provides enum-based element mapping with automatic resolution of parent-child
/// relationships using dot notation. This is the recommended base class for most page objects.
///
/// Features:
/// - Type-safe element access through enum conforming to `ElementMappable`
/// - Automatic parent-child element resolution (e.g., "parent.child")
/// - Container scoping for modals and sheets
/// - Built-in element existence checking
/// - Label text extraction
///
/// Example:
/// ```swift
/// class HotelDetailsPage: BasePageObject<HotelDetailsPage.Elements> {
///     enum Elements: String, ElementMappable {
///         case hotelName = "hotel.name"
///         case bookButton = "bookButton"
///         case priceLabel = "hotel.price"
///
///         var elementType: XCUIElement.ElementType {
///             switch self {
///             case .hotelName, .priceLabel: return .staticText
///             case .bookButton: return .button
///             }
///         }
///     }
///
///     override func isShowing() throws -> Bool {
///         return element(.hotelName).exists
///     }
///
///     func tapBookButton() {
///         element(.bookButton).tap()
///     }
///
///     func getHotelPrice() -> String {
///         return getText(for: .priceLabel)
///     }
/// }
/// ```
@MainActor
open class BasePageObject<T: ElementMappable>: PageObject, BasePage {

    public typealias PageElements = T

    /// Returns the XCUIElement for the specified element identifier.
    ///
    /// Automatically handles:
    /// - Parent-child relationships (dot notation like "parent.child")
    /// - Container scoping (uses container if provided, otherwise app)
    /// - Element type-specific queries
    ///
    /// - Parameter id: The element identifier from the enum
    /// - Returns: The corresponding XCUIElement
    public func element(_ id: T) -> XCUIElement {
        let root = container ?? app
        if id.isChildElement,
           let parentId = id.parentElementId,
           let childId = id.childElementId {
            let parent = root.descendant(withType: .any, id: parentId)
            return parent.descendant(withType: id.elementType, id: childId)
        } else {
            switch id.elementType {
                case .button:
                    return root.descendant(withType: .button, id: id.rawValue)
                case .staticText:
                    return root.descendant(withType: .staticText, id: id.rawValue)
                case .image:
                    return root.descendant(withType: .image, id: id.rawValue)
                case .textField:
                    return root.descendant(withType: .textField, id: id.rawValue)
                case .secureTextField:
                    return root.descendant(withType: .secureTextField, id: id.rawValue)
                case .other:
                    return root.descendant(withType: .other, id: id.rawValue)
                default:
                    return root.elements(withType: .any, id: id.rawValue)
            }
        }
    }

    private func resolveChildElement(from parent: XCUIElement, for id: T)
        -> XCUIElement
    {
        return parent.descendant(withType: id.elementType, id: id.rawValue)
    }

    /// Checks if the page is showing by verifying a set of elements exist.
    ///
    /// - Parameter elements: Set of element identifiers that should all exist
    /// - Returns: `true` if all specified elements exist
    /// - Throws: An error if verification fails
    public func isShowing(_ elements: Set<T>) throws -> Bool {
        return elements.allSatisfy { element in
            self.element(element).exists
        }
    }

    /// Gets the label text for an element.
    ///
    /// - Parameter element: The element identifier
    /// - Returns: The element's label text
    public func getText(for element: T) -> String {
        return self.element(element).label
    }
}
