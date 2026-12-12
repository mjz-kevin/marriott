//
//  SendableAsyncSequence.swift
//  Common
//
//  Created by Paul Kim on 10/26/25.
//

import Foundation

/// A transparent wrapper that marks any AsyncSequence as Sendable using @unchecked for sequences
/// containing `@unchecked Sendable` elements that don't satisfy generic Sendable constraints.
public struct SendableAsyncSequence<Base: AsyncSequence>: AsyncSequence, @unchecked Sendable {
    public typealias Element = Base.Element

    private let base: Base

    init(_ base: Base) {
        self.base = base
    }

    public func makeAsyncIterator() -> Base.AsyncIterator {
        base.makeAsyncIterator()
    }
}
