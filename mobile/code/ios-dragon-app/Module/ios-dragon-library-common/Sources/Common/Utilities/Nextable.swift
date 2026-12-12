//
//  Nextable.swift
//  Common
//
//  Created by Ethan on 2025/11/6.
//

/// A protocol that enables some of the scope functions in Kotlin.
/// # Reference
///   - [Kotlin Scope Functions](https://kotlinlang.org/docs/scope-functions.html)
///   - [Standard.kt](https://github.com/JetBrains/kotlin/blob/master/libraries/stdlib/src/kotlin/util/Standard.kt)
public protocol Nextable {}

extension Nextable where Self: Any {

    /// Calls the specified function block with `self` value as its argument and returns modified `self` value. Read as "And also do the following with self."
    /// # Example
    ///     let frame = CGRect().also {
    ///         $0.origin.x = 10
    ///         $0.size.width = 100
    ///     }
    @inlinable
    @discardableResult
    public func also(_ block: (inout Self) throws -> Void) rethrows -> Self {
        var copy = self
        try block(&copy)
        return copy
    }

    /// Calls the specified function block with `self` value as its receiver and returns its result.
    /// # Example
    ///     let string = (99 * 99).run {
    ///         $0.description
    ///     }
    @inlinable
    public func run<T>(_ block: (Self) throws -> T) rethrows -> T {
        try block(self)
    }

    /// Returns `self` value if it satisfies the given predicate, or `nil`, if it doesn't.
    public func takeIf(_ predicate: (Self) -> Bool) -> Self? {
        predicate(self) ? self : nil
    }

    /// Returns `self` if it _does not_ satisfy the given predicate or `nil`, if it does.
    public func takeUnless(_ predicate: (Self) -> Bool) -> Self? {
        predicate(self) ? nil : self
    }
}

extension Nextable where Self: AnyObject {

    @inlinable
    @discardableResult
    public func also(_ block: (Self) throws -> Void) rethrows -> Self {
        try block(self)
        return self
    }
}

extension Array: Nextable {}
extension Dictionary: Nextable {}
extension Set: Nextable {}
