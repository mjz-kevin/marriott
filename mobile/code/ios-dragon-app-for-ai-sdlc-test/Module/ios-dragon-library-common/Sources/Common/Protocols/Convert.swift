//
//  Convert.swift
//  Common
//
//  Created by Tao on 2026/1/5.
//  

import Foundation

public protocol CustomDecoding {
    associatedtype T: Decodable & Sendable
    static func decode(_ container: any Decoder) throws -> T
}

public protocol Convertable {
    func convert() -> Self
}

@propertyWrapper
public struct Convert<D: CustomDecoding>: Decodable, Sendable {
    public var wrappedValue: D.T

    public init(wrappedValue: D.T) {
        self.wrappedValue = wrappedValue
    }
    
    public init(wrappedValue: D.T) where D.T: Convertable {
        self.wrappedValue = wrappedValue.convert()
    }
    
    public init(from decoder: any Decoder) throws {
        self.wrappedValue = try D.decode(decoder)
    }
}

extension Convert: Encodable where D.T: Encodable {
    public func encode(to encoder: any Encoder) throws {
        var container = try encoder.singleValueContainer()
        try container.encode(wrappedValue)
    }
}

extension KeyedDecodingContainer {
    public func decode<D: CustomDecoding, Wrapped: Decodable>(_ type: Convert<D>.Type, forKey key: KeyedDecodingContainer<K>.Key) throws -> Convert<D> where D.T == Optional<Wrapped> {
        return try decodeIfPresent(Convert<D>.self, forKey: key) ?? Convert<D>(wrappedValue: nil)
    }
}

public enum EmptyToNil<T: Decodable & Collection>: CustomDecoding {
    public static func decode(_ decoder: any Decoder) throws -> T? {
        let container = try decoder.singleValueContainer()
        let value = try container.decode(T.self)
        return Optional(value).convert()
    }
}

extension Optional: Convertable where Wrapped : Collection {
    public func convert() -> Self {
        if self?.isEmpty ?? true {
            return nil
        } else {
            return self
        }
    }
}
