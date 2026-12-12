//
//  BonvoyButtonStyle.swift
//  CommonUI
//
//  Created by Bain Kennedy on 10/30/24.
//

import SwiftUI

/// A type that applies standard interaction behavior and a custom appearance to
/// all buttons within a view hierarchy.
///
/// To configure the current button style for a view hierarchy, use the
/// ``View/buttonStyle(_:)`` modifier. Specify a style that conforms to
/// `ButtonStyle` when creating a button that uses the standard button
/// interaction behavior defined for each platform. To create a button with
//@available(iOS 13.0, macOS 10.15, tvOS 13.0, watchOS 6.0, *)
//@MainActor @preconcurrency public protocol BonvoyButtonStyle {
//
//    /// A view that represents the body of a button.
//    associatedtype Body : View
//
//    /// Creates a view that represents the body of a button.
//    ///
//    /// The system calls this method for each ``Button`` instance in a view
//    /// hierarchy where this style is the current button style.
//    ///
//    /// - Parameter configuration : The properties of the button.
//    @ViewBuilder @MainActor @preconcurrency func makeBody(configuration: Self.Configuration) -> Self.Body
//
//    /// The properties of a button.
//    typealias Configuration = ButtonStyleConfiguration
//    
//    var colorTheme: Theme { get }
//    var colorScheme: ColorScheme { get }
//    var pressedColor: Color { get }
//    var foregroundColor: Color { get }
//    var paddingVertical: CGFloat { get }
//    var paddingHorizontal: CGFloat { get }
//    var frameWidth: CGFloat? { get }
//}
//
//extension ButtonStyle {
//}


public protocol BonvoyButtonStyle {
    var paddingVertical: CGFloat { get }
    var paddingHorizontal: CGFloat { get }
    var frameWidth: CGFloat? { get }
}

public extension BonvoyButtonStyle {
    var paddingVertical: CGFloat {
        return 12
    }
    
    var paddingHorizontal: CGFloat {
        return 32
    }
    
    var frameWidth: CGFloat? {
        return .infinity
    }
}

public protocol PrimaryButtonStyle: BonvoyButtonStyle {
    var backgroundColor: Color { get }
    var foregroundColor: Color { get }
    var pressedColor: Color { get }
}
