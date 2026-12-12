//
//  AsyncChunksOfCountSequence.swift
//  Common
//
//  Created by Paul Kim on 10/24/25.
//

import Foundation

/// An `AsyncSequence` that chunks elements into arrays of a given count.
public struct AsyncChunksOfCountSequence<Base: AsyncSequence>: AsyncSequence {
    public typealias Element = [Base.Element]

    let base: Base
    let count: Int

    init(_ base: Base, count: Int) {
        self.base = base
        self.count = count
    }

    public func makeAsyncIterator() -> Iterator {
        Iterator(base: base.makeAsyncIterator(), count: count)
    }

    public struct Iterator: AsyncIteratorProtocol {
        var base: Base.AsyncIterator
        let count: Int

        init(base: Base.AsyncIterator, count: Int) {
            self.base = base
            self.count = count
        }

        public mutating func next() async rethrows -> [Base.Element]? {
            guard let first = try await base.next() else {
                return nil
            }

            if count == 1 {
                return [first]
            }

            var result = [first]
            result.reserveCapacity(count)

            while result.count < count {
                guard let next = try await base.next() else {
                    break
                }
                result.append(next)
            }
            return result
        }
    }
}

extension AsyncChunksOfCountSequence: Sendable where Base: Sendable, Base.Element: Sendable {}

@available(*, unavailable)
extension AsyncChunksOfCountSequence.Iterator: Sendable where Base.AsyncIterator: Sendable, Base.Element: Sendable {}

//@available(*, unavailable)
//extension AsyncChunksOfCountSequence.Iterator: Sendable {}
