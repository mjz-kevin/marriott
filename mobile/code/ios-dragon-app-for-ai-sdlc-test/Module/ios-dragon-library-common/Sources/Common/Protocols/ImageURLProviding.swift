//
//  ImageURLProviding.swift
//  Common
//
//  Created by Paul Kim on 7/2/25.
//

import Foundation

// MARK: - ImageURLProviding Protocol

/// Protocol for types that provide image URLs.
/// Conforming types can generate custom URLs based on provided size and quality values, e.g. CDN image transformations
public protocol ImageURLProviding: Hashable, Identifiable, Equatable, Sendable {
    /// The base URL without any transformations
    var defaultImageURL: URL? { get }

    /// Generate a URL with size parameters for the requested pixel dimensions
    /// - Parameters:
    ///   - pixelWidth: Width in pixels
    ///   - pixelHeight: Height in pixels
    ///   - quality: Image quality
    /// - Returns: URL configured for the provided pixel dimensions
    func imageURL(pixelWidth: Int?, pixelHeight: Int?, quality: Float?) -> URL?
}

extension ImageURLProviding {
    public var id: String? { defaultImageURL?.absoluteString }
    public func hash(into hasher: inout Hasher) { hasher.combine(id) }
    static public func == (lhs: Self, rhs: Self) -> Bool { lhs.id == rhs.id }
}

extension URL: @retroactive Identifiable { }
extension URL: ImageURLProviding {
    public var defaultImageURL: URL? { self }
    public func imageURL(pixelWidth: Int?, pixelHeight: Int?, quality: Float?) -> URL? {
        return defaultImageURL
    }
}

extension String: @retroactive Identifiable { }
extension String: ImageURLProviding {
    public var defaultImageURL: URL? { URL(string: self) }
    public func imageURL(pixelWidth: Int?, pixelHeight: Int?, quality: Float?) -> URL? {
        return defaultImageURL
    }
}

extension Optional: @retroactive Identifiable where Wrapped: ImageURLProviding { }
extension Optional: ImageURLProviding where Wrapped: ImageURLProviding {
    public var defaultImageURL: URL? {
        self?.defaultImageURL
    }
    public func imageURL(pixelWidth: Int?, pixelHeight: Int?, quality: Float?) -> URL? {
        self?.imageURL(pixelWidth: pixelWidth, pixelHeight: pixelHeight, quality: quality)
    }
}
