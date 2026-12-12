//
//  OrderVerifiable.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 10/14/25.
//

import XCTest

/// Defines the orientation for element order verification.
public enum ElementOrientation {
    /// Elements are arranged vertically (top to bottom)
    case vertical

    /// Elements are arranged horizontally (left to right)
    case horizontal
}

/// Protocol for verifying the visual order of UI elements on screen.
///
/// Implement this protocol on page objects that need to verify element positioning,
/// such as ensuring items appear in a specific sequence.
///
/// Example:
/// ```swift
/// struct HotelListPage: OrderVerifiable {
///     enum Elements: String, ElementMappable {
///         case hotelName
///         case hotelRating
///         case hotelPrice
///         // ...
///         var elementType: XCUIElement.ElementType { .staticText }
///     }
///
///     typealias PageElements = Elements
///     let app: XCUIApplication
///
///     func element(_ id: Elements) -> XCUIElement {
///         return app.staticTexts[id.rawValue]
///     }
///
///     func verifyHotelInfoOrder() {
///         verifyOrder([.hotelName, .hotelRating, .hotelPrice], orientation: .vertical)
///     }
/// }
/// ```
public protocol OrderVerifiable {
    /// The enum type defining elements on this page
    associatedtype PageElements: ElementMappable

    /// The XCUIApplication instance being tested
    var app: XCUIApplication { get }

    /// Returns the XCUIElement for a given element identifier.
    ///
    /// - Parameter id: The element identifier
    /// - Returns: The corresponding XCUIElement
    func element(_ id: PageElements) -> XCUIElement
}

/// Provides default implementations for element order verification.
@MainActor
public extension OrderVerifiable {

    /// Asserts that elements appear in the specified order on screen.
    ///
    /// Verifies that elements exist and are positioned sequentially based on the specified orientation.
    /// For horizontal orientation, checks left-to-right positioning using midX coordinates.
    /// For vertical orientation, checks top-to-bottom positioning using midY coordinates.
    ///
    /// - Parameters:
    ///   - pageElements: Array of elements in the expected order
    ///   - orientation: The layout direction (horizontal or vertical). Defaults to horizontal.
    func assertElementOrder(_ pageElements: [PageElements], orientation: ElementOrientation = .horizontal) {
        let elements = pageElements.map { element($0) }

        for i in 0..<elements.count - 1 {
            let current = elements[i]
            let next = elements[i + 1]

            XCTAssertTrue(current.exists, "\(pageElements[i]) should exist")
            XCTAssertTrue(next.exists, "\(pageElements[i + 1]) should exist")

            switch orientation {
                case .vertical:
                    XCTAssertLessThan(current.frame.midY, next.frame.midY, "\(current) should be above \(next)")
                case .horizontal:
                    XCTAssertLessThan(current.frame.midX, next.frame.midX, "\(current) should be before \(next)")
            }
        }
    }

    /// Verifies element order in a chainable, fluent style.
    ///
    /// Example:
    /// ```swift
    /// hotelPage
    ///     .verifyOrder([.name, .rating, .price], orientation: .vertical)
    ///     .verifyOrder([.prevButton, .pageNumber, .nextButton], orientation: .horizontal)
    /// ```
    ///
    /// - Parameters:
    ///   - items: Array of elements in the expected order
    ///   - orientation: The layout direction (horizontal or vertical). Defaults to horizontal.
    /// - Returns: `self` for method chaining
    @discardableResult
    func verifyOrder(_ items: [PageElements], orientation: ElementOrientation = .horizontal) -> Self {
        assertElementOrder(items, orientation: orientation)
        return self
    }
}
