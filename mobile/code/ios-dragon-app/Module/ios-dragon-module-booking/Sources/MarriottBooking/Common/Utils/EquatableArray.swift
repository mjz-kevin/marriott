//
//  EquatableArray.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/9/10.
//


struct EquatableArray: Equatable {
    private let elements: [any Equatable]
    
    init(_ elements: [any Equatable]) {
        self.elements = elements
    }
    
    // 2. Explicitly implement Equatable by comparing elements
    static func == (lhs: EquatableArray, rhs: EquatableArray) -> Bool {
        // Check if arrays have the same count first
        guard lhs.elements.count == rhs.elements.count else { return false }
        
        // Compare each element (safely checking types)
        for (lhsElement, rhsElement) in zip(lhs.elements, rhs.elements) {
            // Check if elements are of the same type and equal
            guard lhsElement.isEqual(to: rhsElement) else {
                return false
            }
        }
        return true
    }
}

// Helper extension to safely compare Equatable elements
extension Equatable {
    fileprivate func isEqual(to other: any Equatable) -> Bool {
        guard let other = other as? Self else { return false }
        return self == other
    }
}
