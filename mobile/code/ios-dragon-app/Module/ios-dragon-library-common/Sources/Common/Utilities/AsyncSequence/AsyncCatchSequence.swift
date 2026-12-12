//
//  AsyncCatchSequence.swift
//  Common
//
//  Created by Paul Kim on 10/24/25.
//

import Foundation

/// An `AsyncSequence` that handles errors by switching to a replacement sequence.
public struct AsyncCatchSequence<Base: AsyncSequence, Replacement: AsyncSequence>: AsyncSequence
where Base.Element == Replacement.Element, Replacement.Failure == Never {

    public typealias Element = Base.Element

    let base: Base
    let handler: @Sendable (any Error) -> Replacement

    init(_ base: Base, handler: @escaping @Sendable (any Error) -> Replacement) {
        self.base = base
        self.handler = handler
    }

    public func makeAsyncIterator() -> Iterator {
        Iterator(base: base.makeAsyncIterator(), handler: handler)
    }

    public struct Iterator: AsyncIteratorProtocol {
        var base: Base.AsyncIterator?
        var replacement: Replacement.AsyncIterator?
        let handler: @Sendable (any Error) -> Replacement

        init(base: Base.AsyncIterator, handler: @escaping @Sendable (any Error) -> Replacement) {
            self.base = base
            self.replacement = nil
            self.handler = handler
        }

        public mutating func next() async -> Element? {
            // If consuming replacement sequence, continue with it
            if var iterator = replacement {
                let value = try? await iterator.next()
                replacement = iterator
                return value
            }

            // Try base sequence
            guard var iterator = base else { return nil }

            do {
                let value = try await iterator.next()
                base = iterator
                return value
            } catch {
                // Switch to replacement sequence
                base = nil
                var iterator = handler(error).makeAsyncIterator()
                let value = try? await iterator.next()
                replacement = iterator
                return value
            }
        }
    }
}

extension AsyncCatchSequence: Sendable where Base: Sendable, Base.Element: Sendable, Replacement: Sendable {}

@available(*, unavailable)
extension AsyncCatchSequence.Iterator: Sendable where Base.AsyncIterator: Sendable, Base.Element: Sendable, Replacement.AsyncIterator: Sendable {}

//@available(*, unavailable)
//extension AsyncCatchSequence.Iterator: Sendable {}
