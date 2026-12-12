//
//  ScrollUtility.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 3/24/25.
//

import Foundation

public enum ScrollDirection {
    case up
    case down
    case left
    case right
    
    public func getVectors(adjustedForSafeArea: Bool = true) -> (start: CGVector, end: CGVector) {
        /// Scrolling Safe areas
        let topPadding: CGFloat = adjustedForSafeArea ? 0.15 : 0.1 // Status bar/ notch
        let bottomPadding: CGFloat = adjustedForSafeArea ? 0.15 : 0.1 // Bottom safe area
        let sidePadding: CGFloat = adjustedForSafeArea ? 0.1 : 0.1 // Side safe areas
        
        switch self {
        case .up:
            return (CGVector(dx: 0.5, dy: 0.1 + topPadding),
                    CGVector(dx: 0.5, dy: 0.7 - bottomPadding))
        case .down:
            return (CGVector(dx: 0.5, dy: 0.7 - bottomPadding),
                    CGVector(dx: 0.5, dy: 0.1 + topPadding))
        case .left:
            return (CGVector(dx: 0.1 + sidePadding, dy: 0.5),
                    CGVector(dx: 0.7 - sidePadding, dy: 0.5))
        case .right:
            return (CGVector(dx: 0.7 - sidePadding, dy: 0.5),
                    CGVector(dx: 0.1 + sidePadding, dy: 0.5))
        }
    }
    
}
