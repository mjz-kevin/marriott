//
//  AsyncRemoveDuplicatesSequence.swift
//  Common
//
//  Created by Paul Kim on 10/24/25.
//

import Foundation

/// An `AsyncSequence` that omits repeated elements by testing them with a predicate.
public struct AsyncRemoveDuplicatesSequence<Base: AsyncSequence>: AsyncSequence {
    public typealias Element = Base.Element

    let base: Base
    let predicate: @Sendable (Element, Element) async -> Bool

    init(_ base: Base, predicate: @escaping @Sendable (Element, Element) async -> Bool) {
        self.base = base
        self.predicate = predicate
    }

    public func makeAsyncIterator() -> Iterator {
        Iterator(iterator: base.makeAsyncIterator(), predicate: predicate)
    }

    public struct Iterator: AsyncIteratorProtocol {
        var iterator: Base.AsyncIterator
        let predicate: @Sendable (Element, Element) async -> Bool
        var last: Element?

        init(iterator: Base.AsyncIterator, predicate: @escaping @Sendable (Element, Element) async -> Bool) {
            self.iterator = iterator
            self.predicate = predicate
        }

        public mutating func next() async rethrows -> Element? {
            guard let last = last else {
                last = try await iterator.next()
                return last
            }
            while let element = try await iterator.next() {
                if await !predicate(last, element) {
                    self.last = element
                    return element
                }
            }
            return nil
        }
    }
}

extension AsyncRemoveDuplicatesSequence: Sendable where Base: Sendable, Base.Element: Sendable {}

@available(*, unavailable)
extension AsyncRemoveDuplicatesSequence.Iterator: Sendable {}

// MARK: - AsyncThrowingRemoveDuplicatesSequence

/// An asynchronous sequence that omits repeated elements by testing them with an error-throwing predicate.
public struct AsyncThrowingRemoveDuplicatesSequence<Base: AsyncSequence>: AsyncSequence {
    public typealias Element = Base.Element

    let base: Base
    let predicate: @Sendable (Element, Element) async throws -> Bool

    init(_ base: Base, predicate: @escaping @Sendable (Element, Element) async throws -> Bool) {
        self.base = base
        self.predicate = predicate
    }

    public func makeAsyncIterator() -> Iterator {
        Iterator(iterator: base.makeAsyncIterator(), predicate: predicate)
    }

    public struct Iterator: AsyncIteratorProtocol {
        var iterator: Base.AsyncIterator
        let predicate: @Sendable (Element, Element) async throws -> Bool
        var last: Element?

        init(iterator: Base.AsyncIterator, predicate: @escaping @Sendable (Element, Element) async throws -> Bool) {
            self.iterator = iterator
            self.predicate = predicate
        }

        public mutating func next() async throws -> Element? {
            guard let last = last else {
                last = try await iterator.next()
                return last
            }
            while let element = try await iterator.next() {
                if try await !predicate(last, element) {
                    self.last = element
                    return element
                }
            }
            return nil
        }
    }
}

extension AsyncThrowingRemoveDuplicatesSequence: Sendable where Base: Sendable, Base.Element: Sendable {}

@available(*, unavailable)
extension AsyncThrowingRemoveDuplicatesSequence.Iterator: Sendable {}
