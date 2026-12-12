//
//  Optional+Utils.swift
//  Common
//
//  Created by Ethan on 2025/8/15.
//

@inlinable
public func safeLet<A, B, Z>(_ a: A?, _ b: B?, _ expression: (A, B) throws -> Z?) rethrows -> Z? {
    if let a = a, let b = b { return try expression(a, b) } else { return nil }
}

@inlinable
public func safeLet<A, B, C, Z>(_ a: A?, _ b: B?, _ c: C?, _ expression: (A, B, C) throws -> Z?) rethrows -> Z? {
    if let a = a, let b = b, let c = c { return try expression(a, b, c) } else { return nil }
}

@inlinable
public func safeLet<A, B, C, D, Z>(_ a: A?, _ b: B?, _ c: C?, _ d: D?, _ expression: (A, B, C, D) throws -> Z?) rethrows -> Z? {
    if let a = a, let b = b, let c = c, let d = d { return try expression(a, b, c, d) } else { return nil }
}

@inlinable
public func safeLet<A, B, C, D, E, Z>(_ a: A?, _ b: B?, _ c: C?, _ d: D?, _ e: E?, _ expression: (A, B, C, D, E) throws -> Z?) rethrows -> Z? {
    if let a = a, let b = b, let c = c, let d = d, let e = e { return try expression(a, b, c, d, e) } else { return nil }
}

@inlinable
public func safeLet<A, B, C, D, E, F, Z>(_ a: A?, _ b: B?, _ c: C?, _ d: D?, _ e: E?, _ f: F?, _ expression: (A, B, C, D, E, F) throws -> Z?) rethrows -> Z? {
    if let a = a, let b = b, let c = c, let d = d, let e = e, let f = f { return try expression(a, b, c, d, e, f) } else { return nil }
}
