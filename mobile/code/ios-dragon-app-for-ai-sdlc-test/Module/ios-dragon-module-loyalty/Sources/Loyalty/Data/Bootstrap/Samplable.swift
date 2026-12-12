//
//  Samplable.swift
//  MarriottLoyalty
//
//  Created by Bain Kennedy on 2/24/25.
//

public protocol Samplable {
    associatedtype Item
    static var sample: Item { get }
    static var samples: [Item] { get }
}


public extension Samplable {
    // Default Implementation
    static var samples: [Item] {
        return [
            Self.sample
        ]
    }
}

public extension Collection where Element: Samplable {
    static var samples: [Element.Item] {
        return Element.samples
    }
}
