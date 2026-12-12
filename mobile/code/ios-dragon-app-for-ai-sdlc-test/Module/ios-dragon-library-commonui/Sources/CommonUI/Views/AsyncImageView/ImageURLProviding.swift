//
//  ImageURLProviding.swift
//  CommonUI
//
//  Created by Paul Kim on 7/2/25.
//

import Foundation

// MARK: - ImageURLProviding Protocol

public enum SizeType {
    
    case downsize, around
}

/// Protocol for types that can provide configured image URLs
public protocol ImageURLProviding {
    /// The base URL without any transformations
    var url: URL? { get }
    
    /// Generate a URL with size parameters for the requested pixel dimensions
    /// - Parameters:
    ///   - pixelWidth: Width in pixels
    ///   - pixelHeight: Height in pixels
    ///   - quality: Image quality
    /// - Returns: URL configured for the provided pixel dimensions
    func url(pixelWidth: Int?, pixelHeight: Int?, quality: Float?, sizeType: SizeType) -> URL?
}

// MARK: - Plain Image URL

/// Basic image URL without transformation support
public struct PlainImageURL: ImageURLProviding {
    public let url: URL?
    
    public init(url: String?) {
        self.url = url.map { URL(string: $0) } ?? nil
    }
    
    public init(url: URL?) {
        self.url = url
    }
    
    /// PlainImageURL doesn't support URL transformations - returns base URL
    public func url(pixelWidth: Int?, pixelHeight: Int?, quality: Float?, sizeType: SizeType) -> URL? {
        return url
    }
}
