//
//  AsyncSequence+Utils.swift
//  Common
//
//  Created by Paul Kim on 10/24/25.
//

import Foundation

// MARK: - Collecting

extension AsyncSequence {

    /// Collects all elements from the async sequence into an array.
    ///
    /// This method consumes the entire sequence and stores all elements in memory.
    /// Use with caution on potentially infinite or very large sequences.
    ///
    /// Example:
    /// ```swift
    /// let numbers = AsyncStream { continuation in
    ///     for i in 1...5 {
    ///         continuation.yield(i)
    ///     }
    ///     continuation.finish()
    /// }
    /// let array = await numbers.collect()  // [1, 2, 3, 4, 5]
    /// ```
    ///
    /// - Returns: An array containing all elements from the sequence.
    public func collect() async rethrows -> [Element] {
        try await reduce(into: []) { $0.append($1) }
    }

}

// MARK: - Error Handling

extension AsyncSequence {

    /// Handles errors by switching to a replacement sequence.
    ///
    /// When an error occurs in the original sequence, this method calls the provided
    /// handler to produce a replacement sequence that continues emitting elements.
    ///
    /// Example:
    /// ```swift
    /// let fallbackData = [defaultValue]
    /// for await value in failableSequence.catch { error in
    ///     print("Sequence failed: \(error)")
    ///     return fallbackData.async
    /// } {
    ///     process(value)
    /// }
    /// ```
    ///
    /// - Parameter handler: A closure that receives the error and returns a replacement sequence.
    /// - Returns: A sequence that switches to the replacement when an error occurs.
    public func `catch`<Replacement: AsyncSequence>(
        _ handler: @escaping @Sendable (any Error) -> Replacement
    ) -> AsyncCatchSequence<Self, Replacement>
    where Replacement.Element == Element, Replacement.Failure == Never {
        AsyncCatchSequence(self, handler: handler)
    }

    /// Discards any errors by finishing the sequence when an error occurs.
    ///
    /// This method converts a throwing sequence into a non-throwing one by suppressing
    /// errors and terminating the sequence. Similar to `try?` for synchronous code.
    /// The resulting sequence has `Failure` type `Never`, so no `try` is needed when iterating.
    ///
    /// Example:
    /// ```swift
    /// // Before: requires try
    /// for try await item in unreliableSource { }
    ///
    /// // After: no try needed (Failure = Never)
    /// for await item in unreliableSource.discardingError() { }
    /// ```
    ///
    /// - Returns: A non-throwing sequence that finishes silently when an error occurs.
    public func discardingError() -> AsyncCatchSequence<Self, EmptyAsyncSequence<Element>> {
        AsyncCatchSequence(self, handler: { _ in EmptyAsyncSequence() })
    }

}

// MARK: - Transforming

extension AsyncSequence {

    /// Flattens a sequence of sequences into individual elements.
    ///
    /// This method takes a sequence where each element is itself a sequence,
    /// and emits all nested elements individually in order.
    ///
    /// Example:
    /// ```swift
    /// let arrays = AsyncStream<[Int]> { continuation in
    ///     continuation.yield([1, 2, 3])
    ///     continuation.yield([4, 5])
    ///     continuation.finish()
    /// }
    /// for await value in arrays.flattened() {
    ///     print(value)
    /// }
    /// // Prints: 1, 2, 3, 4, 5
    /// ```
    ///
    /// - Returns: A sequence that emits individual elements from nested sequences.
    public func flattened() -> AsyncFlatMapSequence<Self, AsyncStream<Element.Element>>
    where Element: Sequence & Sendable, Element.Element: Sendable {
        flatMap { elements in
            AsyncStream { continuation in
                elements.forEach { continuation.yield($0) }
                continuation.finish()
            }
        }
    }

    /// Returns a sequence containing only non-nil elements.
    ///
    /// This method filters out nil values from a sequence of optionals,
    /// unwrapping and emitting only the values that are present.
    ///
    /// Example:
    /// ```swift
    /// let optionals = AsyncStream<Int?> { continuation in
    ///     continuation.yield(1)
    ///     continuation.yield(nil)
    ///     continuation.yield(2)
    ///     continuation.finish()
    /// }
    /// for await value in optionals.compacted() {
    ///     print(value)
    /// }
    /// // Prints: 1, 2
    /// ```
    ///
    /// - Returns: A sequence of unwrapped non-nil elements.
    public func compacted<Wrapped>() -> AsyncCompactMapSequence<Self, Wrapped>
    where Element == Wrapped? {
        compactMap { $0 }
    }

}

// MARK: - Chunking

extension AsyncSequence {

    /// Collects elements into chunks of the specified count.
    ///
    /// This method groups consecutive elements into arrays of the specified size.
    /// The final chunk may contain fewer elements if the sequence doesn't divide evenly.
    ///
    /// Example:
    /// ```swift
    /// let numbers = (1...7).async
    /// for await chunk in numbers.chunks(ofCount: 3) {
    ///     print(chunk)
    /// }
    /// // Prints: [1, 2, 3]
    /// //         [4, 5, 6]
    /// //         [7]
    /// ```
    ///
    /// - Parameter count: The number of elements per chunk. Must be greater than 0.
    /// - Returns: A sequence that emits arrays of elements.
    public func chunks(ofCount count: Int) -> AsyncChunksOfCountSequence<Self> {
        precondition(count > 0, "Chunk count must be greater than 0")
        return AsyncChunksOfCountSequence(self, count: count)
    }

}

// MARK: - Removing Duplicates

extension AsyncSequence {

    /// Creates an asynchronous sequence that omits consecutive repeated elements.
    ///
    /// This method uses the `==` operator to compare consecutive elements and only
    /// emits when the value changes. Requires `Element` to be both `Equatable` and `Sendable`.
    ///
    /// Example:
    /// ```swift
    /// let values = [1, 1, 2, 2, 2, 3, 1, 1].async
    /// for await value in values.removeDuplicates() {
    ///     print(value)
    /// }
    /// // Prints: 1, 2, 3, 1
    /// ```
    ///
    /// - Returns: A sequence that omits consecutive duplicate elements.
    public func removeDuplicates() -> AsyncRemoveDuplicatesSequence<Self>
    where Element: Equatable & Sendable {
        AsyncRemoveDuplicatesSequence(self) { $0 == $1 }
    }

    /// Creates an asynchronous sequence that omits consecutive repeated elements by testing them with a predicate.
    ///
    /// This method allows custom comparison logic for any element type. The predicate should
    /// return `true` when two consecutive elements are considered duplicates.
    ///
    /// Example:
    /// ```swift
    /// let people = [
    ///     Person(name: "Alice", age: 30),
    ///     Person(name: "Alice", age: 31),  // Different age, same name
    ///     Person(name: "Bob", age: 25)
    /// ].async
    ///
    /// for await person in people.removeDuplicates(by: { $0.name == $1.name }) {
    ///     print(person.name)
    /// }
    /// // Prints: Alice, Bob
    /// ```
    ///
    /// - Parameter predicate: A closure that returns `true` if elements are considered duplicates.
    /// - Returns: A sequence that omits consecutive elements where the predicate returns `true`.
    public func removeDuplicates(
        by predicate: @escaping @Sendable (Element, Element) async -> Bool
    ) -> AsyncRemoveDuplicatesSequence<Self> {
        AsyncRemoveDuplicatesSequence(self, predicate: predicate)
    }

    /// Creates an asynchronous sequence that omits consecutive repeated elements by testing them with an error-throwing predicate.
    ///
    /// Similar to `removeDuplicates(by:)`, but allows the predicate to throw errors.
    /// Useful when comparison logic may fail (e.g., network requests, database lookups).
    ///
    /// Example:
    /// ```swift
    /// for try await item in items.removeDuplicates { current, next in
    ///     try await compareInDatabase(current, next)
    /// } {
    ///     process(item)
    /// }
    /// ```
    ///
    /// - Parameter predicate: A throwing closure that returns `true` if elements are considered duplicates.
    /// - Returns: A throwing sequence that omits consecutive elements where the predicate returns `true`.
    public func removeDuplicates(
        by predicate: @escaping @Sendable (Element, Element) async throws -> Bool
    ) -> AsyncThrowingRemoveDuplicatesSequence<Self> {
        AsyncThrowingRemoveDuplicatesSequence(self, predicate: predicate)
    }

}

// MARK: - Reductions

extension AsyncSequence {
    /// Creates an asynchronous sequence of running reductions.
    ///
    /// This method emits the first element unchanged, then applies the transform to combine
    /// each subsequent element with the previous result. Useful for computing running totals,
    /// minimums, maximums, or any accumulation where the result type matches the element type.
    ///
    /// Example:
    /// ```swift
    /// let numbers = [1, 2, 3, 4].async
    /// for await total in numbers.reductions(+) {
    ///     print(total)
    /// }
    /// // Prints: 1, 3, 6, 10
    /// ```
    ///
    /// - Parameter transform: A closure that combines the previously reduced
    ///   result and the next element in the receiving sequence.
    /// - Returns: A sequence that emits accumulated results of the same type as the elements.
    public func reductions(
        _ transform: @Sendable @escaping (Element, Element) async -> Element
    ) -> AsyncInclusiveReductionsSequence<Self> {
        AsyncInclusiveReductionsSequence(self, transform: transform)
    }

    /// Creates an asynchronous sequence of running reductions with error-throwing transform.
    ///
    /// Similar to `reductions(_:)`, but allows the transform closure to throw errors.
    /// Useful when the accumulation logic may fail (e.g., validation, external service calls).
    ///
    /// Example:
    /// ```swift
    /// let values = [10, 20, 30].async
    /// for try await sum in values.reductions { current, next in
    ///     guard next > 0 else { throw ValidationError.negativeValue }
    ///     return current + next
    /// } {
    ///     print(sum)
    /// }
    /// // Prints: 10, 30, 60
    /// ```
    ///
    /// - Parameter transform: An error-throwing closure that combines the previously reduced
    ///   result and the next element in the receiving sequence.
    /// - Returns: A throwing sequence that emits accumulated results.
    public func reductions(
        _ transform: @Sendable @escaping (Element, Element) async throws -> Element
    ) -> AsyncThrowingInclusiveReductionsSequence<Self> {
        AsyncThrowingInclusiveReductionsSequence(self, transform: transform)
    }
    
    /// Creates an asynchronous sequence of accumulated results starting from an initial value.
    ///
    /// This method allows type transformation by combining an initial value with each element
    /// to produce a new result. Each iteration emits the result of combining the accumulated
    /// value with the next element.
    ///
    /// Example:
    /// ```swift
    /// let numbers = [1, 2, 3, 4].async
    /// for await result in numbers.reductions("") { string, num in
    ///     string + "\(num)"
    /// } {
    ///     print(result)
    /// }
    /// // Prints: "1", "12", "123", "1234"
    /// ```
    ///
    /// - Parameters:
    ///   - initial: The value to use as the initial accumulator.
    ///   - transform: A closure that combines the accumulated result and
    ///     the next element, returning the new accumulated value.
    /// - Returns: A sequence that emits accumulated results of the specified type.
    public func reductions<Result>(
        _ initial: Result,
        _ transform: @Sendable @escaping (Result, Element) async -> Result
    ) -> AsyncExclusiveReductionsSequence<Self, Result> {
        reductions(into: initial) { result, element in
            result = await transform(result, element)
        }
    }

    /// Creates an asynchronous sequence by accumulating elements into a mutable result.
    ///
    /// This method efficiently builds up a result by mutating it in place for each element.
    /// Ideal for building collections (arrays, sets, dictionaries) or accumulating into
    /// reference types without creating intermediate copies.
    ///
    /// Example:
    /// ```swift
    /// let trips = tripStream.reductions(into: []) { array, trip in
    ///     array.append(trip)
    /// }
    /// for await accumulatedTrips in trips {
    ///     print("Have \(accumulatedTrips.count) trips")
    /// }
    /// // Prints: "Have 1 trips"
    /// //         "Have 2 trips"
    /// //         "Have 3 trips"
    /// ```
    ///
    /// - Parameters:
    ///   - initial: The value to use as the initial accumulator.
    ///   - transform: A closure that mutates the accumulated result with
    ///     each element from the sequence.
    /// - Returns: A sequence that emits the mutated accumulated result after each element.
    public func reductions<Result>(
        into initial: Result,
        _ transform: @Sendable @escaping (inout Result, Element) async -> Void
    ) -> AsyncExclusiveReductionsSequence<Self, Result> {
        AsyncExclusiveReductionsSequence(self, initial: initial, transform: transform)
    }

    /// Creates an asynchronous sequence of accumulated results with error-throwing transform.
    ///
    /// Similar to `reductions(_:_:)`, but allows the transform closure to throw errors
    /// during accumulation. Useful when combining logic may fail.
    ///
    /// Example:
    /// ```swift
    /// let balances = transactions.reductions(0) { balance, transaction in
    ///     let newBalance = balance + transaction.amount
    ///     guard newBalance >= 0 else { throw InsufficientFundsError() }
    ///     return newBalance
    /// }
    /// for try await balance in balances {
    ///     print("Balance: \(balance)")
    /// }
    /// ```
    ///
    /// - Parameters:
    ///   - initial: The value to use as the initial accumulator.
    ///   - transform: An error-throwing closure that combines the accumulated result
    ///     and the next element, returning the new accumulated value.
    /// - Returns: A throwing sequence that emits accumulated results.
    public func reductions<Result>(
        _ initial: Result,
        _ transform: @Sendable @escaping (Result, Element) async throws -> Result
    ) -> AsyncThrowingExclusiveReductionsSequence<Self, Result> {
        reductions(into: initial) { result, element in
            result = try await transform(result, element)
        }
    }

    /// Creates an asynchronous sequence by accumulating elements with error-throwing mutation.
    ///
    /// Similar to `reductions(into:_:)`, but allows the transform closure to throw errors
    /// during mutation. Combines the efficiency of in-place mutation with error handling.
    ///
    /// Example:
    /// ```swift
    /// let validated = items.reductions(into: []) { array, item in
    ///     guard item.isValid else { throw ValidationError.invalid }
    ///     array.append(item)
    /// }
    /// for try await validItems in validated {
    ///     print("Accumulated \(validItems.count) valid items")
    /// }
    /// ```
    ///
    /// - Parameters:
    ///   - initial: The value to use as the initial accumulator.
    ///   - transform: An error-throwing closure that mutates the accumulated result
    ///     with each element from the sequence.
    /// - Returns: A throwing sequence that emits the mutated accumulated result after each element.
    public func reductions<Result>(
        into initial: Result,
        _ transform: @Sendable @escaping (inout Result, Element) async throws -> Void
    ) -> AsyncThrowingExclusiveReductionsSequence<Self, Result> {
        AsyncThrowingExclusiveReductionsSequence(self, initial: initial, transform: transform)
    }

    /// Creates an asynchronous sequence that emits growing arrays of all elements seen so far.
    ///
    /// Each iteration yields an array containing all elements from the beginning
    /// of the sequence up to the current element. Useful for maintaining a
    /// progressive view of accumulating data.
    ///
    /// Example:
    /// ```swift
    /// for await trips in tripStream.accumulating() {
    ///     print("Have \(trips.count) trips")
    /// }
    /// // Prints: "Have 1 trips"
    /// //         "Have 2 trips"
    /// //         "Have 3 trips"
    /// ```
    ///
    /// - Returns: A sequence that emits arrays containing all elements up to the current position.
    public func accumulating() -> AsyncExclusiveReductionsSequence<Self, [Element]> {
        reductions(into: []) { $0.append($1) }
    }
}

// MARK: - Unsafe Sendable

extension AsyncSequence {

    /// Bypasses Sendable checking for this async sequence.
    ///
    /// **Warning:** Only use when you know the sequence is thread-safe but cannot prove it
    /// to the compiler due to `@unchecked Sendable` types (e.g., @Observable classes like PropertyData).
    ///
    /// Example:
    /// ```swift
    /// // PropertyData is @unchecked Sendable, which doesn't satisfy generic constraints
    /// let properties = await store.properties(for: ids)
    ///     .discardingError()
    ///     .unsafeSendable()  // Explicitly bypass Sendable checking
    ///     .collect()
    /// ```
    ///
    /// - Returns: A wrapper that marks this sequence as Sendable using @unchecked.
    public func unsafeSendable() -> SendableAsyncSequence<Self> {
        SendableAsyncSequence(self)
    }

}
