//
//  ElementQueryUtility.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 2/28/25.
//

import XCTest

// MARK: - Element Query Extensions

/// Provides convenient query methods for finding UI elements in the element hierarchy.
///
/// These extensions simplify common element lookup patterns, offering type-safe queries
/// with predicates for identifiers, labels, and values.
extension XCUIElement {

    // MARK: - Single Element Queries

    /// Finds any descendant element with the specified label text.
    ///
    /// Example:
    /// ```swift
    /// let welcomeText = app.descendant(withText: "Welcome")
    /// ```
    ///
    /// - Parameter text: The exact label text to match
    /// - Returns: The first element containing the specified label
    public func descendant(withText text: String) -> XCUIElement {
        let predicate = NSPredicate(format: "label == %@", text)
        return descendants(matching: .any).containing(predicate).element
    }

    /// Finds a descendant element by type and identifier.
    ///
    /// Example:
    /// ```swift
    /// let loginButton = app.descendant(withType: .button, id: "loginButton")
    /// let emailField = app.descendant(withType: .textField, id: "email")
    /// ```
    ///
    /// - Parameters:
    ///   - type: The element type (button, textField, etc.)
    ///   - id: The accessibility identifier
    /// - Returns: The first matching element
    public func descendant(withType type: XCUIElement.ElementType, id: String) -> XCUIElement {
        let predicate = NSPredicate(format: "identifier == %@", id)
        return descendants(matching: type).matching(predicate).firstMatch
    }

    // MARK: - Multiple Element Queries

    /// Finds all descendant elements containing the specified text.
    ///
    /// Searches label, value, and identifier fields for matches.
    ///
    /// Example:
    /// ```swift
    /// let hotelCards = app.descendantsArray(withText: "Hotel")
    /// ```
    ///
    /// - Parameter text: The text to search for
    /// - Returns: Array of all matching elements
    public func descendantsArray(withText text: String) -> [XCUIElement] {
        let elements = descendants(matching: .any).contains(text: text)
        return elements.allElementsBoundByIndex
    }

    /// Finds all descendant elements matching type and identifier.
    ///
    /// Example:
    /// ```swift
    /// let allStarIcons = app.descendantsArray(withType: .image, id: "starIcon")
    /// ```
    ///
    /// - Parameters:
    ///   - type: The element type
    ///   - id: The accessibility identifier
    /// - Returns: Array of all matching elements
    public func descendantsArray(withType type: XCUIElement.ElementType, id: String) -> [XCUIElement] {
        let predicate = NSPredicate(format: "identifier == %@", id)
        return descendants(matching: type).matching(predicate).allElementsBoundByIndex
    }

    /// Returns a query for all descendant elements matching type and identifier.
    ///
    /// Use this when you need to further refine the query or access query-specific properties.
    ///
    /// - Parameters:
    ///   - type: The element type
    ///   - id: The accessibility identifier
    /// - Returns: Element query for further refinement
    public func descendants(withType type: XCUIElement.ElementType, id: String) -> XCUIElementQuery {
        let predicate = NSPredicate(format: "identifier == %@", id)
        return descendants(matching: type).matching(predicate)
    }

    /// Finds a button with the specified label.
    ///
    /// Example:
    /// ```swift
    /// let submitButton = app.button(withLabel: "Submit")
    /// ```
    ///
    /// - Parameter label: The button's label text
    /// - Returns: The first matching button
    public func button(withlabel label: String) -> XCUIElement {
        let predicate = NSPredicate(format: "label == %@", label)
        return descendants(matching: .button).matching(predicate).firstMatch
    }
    
    // MARK: - Child Element Queries

    /// Finds a direct child element with the specified identifier.
    ///
    /// Only searches immediate children, not all descendants.
    ///
    /// Example:
    /// ```swift
    /// let childElement = parentElement.child(withId: "childButton")
    /// ```
    ///
    /// - Parameter id: The accessibility identifier
    /// - Returns: The first matching child element
    public func child(withId id: String) -> XCUIElement {
        let predicate = NSPredicate(format: "identifier == %@", id)
        return children(matching: .any).matching(predicate).firstMatch
    }

    /// Finds a direct child element with the specified label.
    ///
    /// Only searches immediate children, not all descendants.
    ///
    /// Example:
    /// ```swift
    /// let childElement = parentElement.child(withLabel: "Save")
    /// ```
    ///
    /// - Parameter label: The element's label text
    /// - Returns: The first matching child element
    public func child(withLabel label: String) -> XCUIElement {
        let predicate = NSPredicate(format: "label == %@", label)
        return children(matching: .any).matching(predicate).firstMatch
    }

    // MARK: - Container Queries

    /// Finds an element of a specific type that contains an element with the given label.
    ///
    /// Useful for finding containers based on their content.
    ///
    /// Example:
    /// ```swift
    /// let hotelCard = app.contains(withType: .cell, label: "Marriott Hotel")
    /// ```
    ///
    /// - Parameters:
    ///   - type: The element type of the container
    ///   - label: The label to search for within the container
    /// - Returns: The first matching container element
    public func contains(withType type: XCUIElement.ElementType, label: String) -> XCUIElement {
        let predicate = NSPredicate(format: "label == %@", label)
        return descendants(matching: type).containing(predicate).firstMatch
    }

    // MARK: - Multi-Attribute Queries

    /// Finds an element matching multiple optional attributes.
    ///
    /// Combines identifier, label, and value criteria with AND logic.
    /// Provide only the attributes you want to match.
    ///
    /// Example:
    /// ```swift
    /// let element = app.elements(
    ///     withType: .textField,
    ///     id: "emailField",
    ///     label: "Email Address"
    /// )
    /// ```
    ///
    /// - Parameters:
    ///   - type: The element type
    ///   - id: Optional accessibility identifier
    ///   - label: Optional label text
    ///   - value: Optional value
    /// - Returns: The first element matching all specified attributes
    public func elements(withType type: XCUIElement.ElementType,
                      id: String? = nil,
                      label: String? = nil,
                      value: String? = nil) -> XCUIElement {
        var predicateStrings: [String] = []
        var predicateArguments: [String] = []

        if let id = id {
            predicateStrings.append("identifier == %@")
            predicateArguments.append(id)
        }

        if let label = label {
            predicateStrings.append("label == %@")
            predicateArguments.append(label)
        }

        if let value = value {
            predicateStrings.append("value == %@")
            predicateArguments.append(value)
        }

        let predicateFormat = predicateStrings.joined(separator: " AND ")
        let predicate = NSPredicate(format: predicateFormat, argumentArray: predicateArguments)
        return descendants(matching: type).matching(predicate).firstMatch
    }

    // MARK: - Type-Specific Array Queries

    /// Finds all buttons with the specified label.
    ///
    /// Example:
    /// ```swift
    /// let allBookButtons = app.buttons(withLabel: "Book Now")
    /// ```
    ///
    /// - Parameter label: The button label to search for
    /// - Returns: Array of all matching buttons
    public func buttons(withlabel label: String) -> [XCUIElement] {
        let predicate = NSPredicate(format: "label == %@", label)
        return descendants(matching: .button).matching(predicate).allElementsBoundByIndex
    }

    /// Returns all image elements in the hierarchy.
    ///
    /// - Returns: Array of all image elements
    public func allImages() -> [XCUIElement] {
        return descendants(matching: .image).allElementsBoundByIndex
    }

    /// Returns all text field elements in the hierarchy.
    ///
    /// - Returns: Array of all text field elements
    public func allTextFields() -> [XCUIElement] {
        return descendants(matching: .textField).allElementsBoundByIndex
    }

}

// MARK: - Element Query Extensions

/// Provides visibility filtering and text containment queries for element queries.
///
/// These extensions help filter query results based on visibility state and
/// perform fuzzy text matching across multiple element attributes.
extension XCUIElementQuery {

    /// Returns the first visible element from the query.
    ///
    /// Waits up to 1 second for the element to become visible.
    ///
    /// Example:
    /// ```swift
    /// if let visibleButton = app.buttons.firstVisible {
    ///     visibleButton.tap()
    /// }
    /// ```
    ///
    /// - Returns: The first visible element, or `nil` if none are visible within the timeout
    var firstVisible: XCUIElement? {
        let element = self.firstMatch
        return element.waitForState(.visible, timeout: 1) ? element : nil
    }

    /// Returns all visible elements from the query.
    ///
    /// Filters out elements that are not currently visible on screen.
    ///
    /// Example:
    /// ```swift
    /// let visibleCells = app.cells.allVisible
    /// print("Found \(visibleCells.count) visible cells")
    /// ```
    ///
    /// - Returns: Array of visible elements
    var allVisible: [XCUIElement] {
        self.allElementsBoundByIndex.filter { $0.waitForState(.visible) }
    }

    /// Returns the count of visible elements in the query.
    ///
    /// Example:
    /// ```swift
    /// let visibleHotels = app.cells.visibleCount
    /// XCTAssertEqual(visibleHotels, 10, "Should display 10 hotels")
    /// ```
    ///
    /// - Returns: The number of visible elements
    var visibleCount: Int {
        self.allVisible.count
    }

    /// Filters query to elements containing the specified text in any attribute.
    ///
    /// Searches across label, value, and identifier fields using a CONTAINS predicate.
    ///
    /// Example:
    /// ```swift
    /// let marriottElements = app.descendants(matching: .any).contains(text: "Marriott")
    /// ```
    ///
    /// - Parameter text: The text to search for
    /// - Returns: Filtered query containing only matching elements
    func contains(text: String) -> XCUIElementQuery {
        let predicate = NSPredicate(format: "label CONTAINS %@ OR value CONTAINS %@ OR identifier CONTAINS %@", text, text, text)
        return self.containing(predicate)
    }
}
