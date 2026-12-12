//
//  MarriottImageSource.swift
//  CommonUI
//
//  Created by Paul Kim on 7/2/25.
//

import Foundation
import Common
import SwiftUI

/// Image source for Marriott CDN images
public struct MarriottImageSource: Equatable, Sendable {
    
    /// CDN host
    nonisolated(unsafe) static var cdnBase = AppContentConfigManager.shared.configuration.cacheHostURL
    
    public let defaultUrl: URL?
    public var renditions: [RenditionType: URL] = [:]

    /// Resolve a URL to an absolute URL, handling both full URLs and relative paths
    static func resolveURL(_ url: URL?) -> URL? {
        guard let url else { return nil }
        
        guard url.scheme == nil || url.host == nil || url.path.isEmpty else {
            // If full URL, return as-is
            return url
        }
        
        // Resolve against CDN base url
        return URL(string: url.relativeString, relativeTo: cdnBase)?.absoluteURL
    }
    
    /// Initialize with individual rendition URLs
    public init(
        defaultUrl: URL? = nil,
        classicHorizontal: URL? = nil,
        classicVertical: URL? = nil,
        featureHorizontal: URL? = nil,
        featureVertical: URL? = nil,
        panoramicHorizontal: URL? = nil,
        panoramicVertical: URL? = nil,
        square: URL? = nil,
        wideHorizontal: URL? = nil,
        wideVertical: URL? = nil
    ) {
        self.defaultUrl = Self.resolveURL(defaultUrl)
        if let url = Self.resolveURL(classicHorizontal) { self.renditions[.classicHorizontal] = url }
        if let url = Self.resolveURL(classicVertical) { self.renditions[.classicVertical] = url }
        if let url = Self.resolveURL(featureHorizontal) { self.renditions[.featureHorizontal] = url }
        if let url = Self.resolveURL(featureVertical) { self.renditions[.featureVertical] = url }
        if let url = Self.resolveURL(panoramicHorizontal) { self.renditions[.panoramicHorizontal] = url }
        if let url = Self.resolveURL(panoramicVertical) { self.renditions[.panoramicVertical] = url }
        if let url = Self.resolveURL(square) { self.renditions[.square] = url }
        if let url = Self.resolveURL(wideHorizontal) { self.renditions[.wideHorizontal] = url }
        if let url = Self.resolveURL(wideVertical) { self.renditions[.wideVertical] = url }
    }
    
    public func url(for renditionType: RenditionType) -> URL? {
        return renditions[renditionType]
    }
    
}

// MARK: Convenience Initializers

extension MarriottImageSource {
    
    /// Initialize with individual rendition paths/URLs as strings
    public init(
        defaultUrl: String? = nil,
        classicHorizontal: String? = nil,
        classicVertical: String? = nil,
        featureHorizontal: String? = nil,
        featureVertical: String? = nil,
        panoramicHorizontal: String? = nil,
        panoramicVertical: String? = nil,
        square: String? = nil,
        wideHorizontal: String? = nil,
        wideVertical: String? = nil
    ) {
        self.init(
            defaultUrl: defaultUrl.flatMap { URL(string: $0) },
            classicHorizontal: classicHorizontal.flatMap { URL(string: $0) },
            classicVertical: classicVertical.flatMap { URL(string: $0) },
            featureHorizontal: featureHorizontal.flatMap { URL(string: $0) },
            featureVertical: featureVertical.flatMap { URL(string: $0) },
            panoramicHorizontal: panoramicHorizontal.flatMap { URL(string: $0) },
            panoramicVertical: panoramicVertical.flatMap { URL(string: $0) },
            square: square.flatMap { URL(string: $0) },
            wideHorizontal: wideHorizontal.flatMap { URL(string: $0) },
            wideVertical: wideVertical.flatMap { URL(string: $0) }
        )
    }
    
    public init(
        defaultUrl: URL? = nil,
        renditions: [RenditionType: URL] = [:]
    ) {
        self.init(
            defaultUrl: defaultUrl,
            classicHorizontal: renditions[.classicHorizontal],
            classicVertical: renditions[.classicVertical],
            featureHorizontal: renditions[.featureHorizontal],
            featureVertical: renditions[.featureVertical],
            panoramicHorizontal: renditions[.panoramicHorizontal],
            panoramicVertical: renditions[.panoramicVertical],
            square: renditions[.square],
            wideHorizontal: renditions[.wideHorizontal],
            wideVertical: renditions[.wideVertical]
        )
    }
    
    /// Convenience initializer with string defaultUrl and renditions dictionary
    public init(
        defaultUrl: String? = nil,
        renditions: [RenditionType: String] = [:]
    ) {
        self.init(
            defaultUrl: defaultUrl.flatMap { URL(string: $0) },
            renditions: renditions.compactMapValues { URL(string: $0) }
        )
    }
    
    /// Convenience initializer for a single URL
    public init(url: URL?) {
        self.init(defaultUrl: url)
    }
    
    /// Convenience initializer for a single URL string
    public init(url: String?) {
        self.init(defaultUrl: url.flatMap { URL(string: $0) })
    }
    
}

// MARK: Rendition types

extension MarriottImageSource {
    
    /// Available rendition types
    public enum RenditionType: Sendable {
        /// 3:2 (4000x2667)
        case classicHorizontal
        /// 2:3 (2667x4000)
        case classicVertical
        /// 5:2 (4000x1600)
        case featureHorizontal
        /// 2:5 (1600x4000)
        case featureVertical
        /// 3:1 (4000x1333)
        case panoramicHorizontal
        /// 1:3 (1333x4000)
        case panoramicVertical
        /// 1:1 (2667x2667)
        case square
        /// 16:9 (4000x2250)
        case wideHorizontal
        /// 9:16 (2250x4000)
        case wideVertical
        
        /// Returns the aspect ratio as width/height
        public var aspectRatio: Double {
            switch self {
            case .classicHorizontal:
                return 3.0 / 2.0
            case .classicVertical:
                return 2.0 / 3.0
            case .featureHorizontal:
                return 5.0 / 2.0
            case .featureVertical:
                return 2.0 / 5.0
            case .panoramicHorizontal:
                return 3.0 / 1.0
            case .panoramicVertical:
                return 1.0 / 3.0
            case .square:
                return 1.0 / 1.0
            case .wideHorizontal:
                return 16.0 / 9.0
            case .wideVertical:
                return 9.0 / 16.0
            }
        }
        
        /// Returns all rendition types ordered by closest aspect ratio match to the given dimensions
        public static func closestMatches(width: Int, height: Int) -> [RenditionType] {
            let requestedRatio = Double(width) / Double(height)
            
            let allCases: [RenditionType] = [
                .classicHorizontal, .classicVertical,
                .featureHorizontal, .featureVertical,
                .panoramicHorizontal, .panoramicVertical,
                .square,
                .wideHorizontal, .wideVertical
            ]
            
            return allCases.sorted { rendition1, rendition2 in
                let diff1 = abs(rendition1.aspectRatio - requestedRatio)
                let diff2 = abs(rendition2.aspectRatio - requestedRatio)
                return diff1 < diff2
            }
        }
    }
    
}

// MARK: - ImageURLProviding Conformance

extension MarriottImageSource: ImageURLProviding {
    
    public var url: URL? {
        // Try renditions first in priority order
        let priorityOrder: [RenditionType] = [
            .wideHorizontal,
            .square,
            .classicHorizontal,
            .featureHorizontal,
            .wideVertical,
            .classicVertical,
            .featureVertical,
            .panoramicHorizontal,
            .panoramicVertical
        ]
        
        for renditionType in priorityOrder {
            if let url = url(for: renditionType) {
                return url
            }
        }
        
        // Fall back to default URL if no renditions available
        return defaultUrl
    }
    
    public func url(pixelWidth: Int?, pixelHeight: Int?, quality: Float?, sizeType: SizeType) -> URL? {
        // If we have dimensions, find the best matching rendition
        if let pixelWidth, let pixelHeight, renditions.count > 0 {
            let closestRenditions = RenditionType.closestMatches(width: pixelWidth, height: pixelHeight)
            
            for renditionType in closestRenditions {
                // Only pass width to preserve natural aspect ratio
                if let url = url(for: renditionType, width: pixelWidth, height: nil, quality: quality, sizeType: sizeType) {
                    return url
                }
            }
        }
        
        // Fall back to default URL with transformations if available
        if let defaultUrl {
            let height = sizeType == .around ? pixelHeight : nil
            return applyTransformations(to: defaultUrl, width: pixelWidth, height: height, quality: quality, sizeType: sizeType)
        }
        
        return nil
    }

    private func url(for renditionType: RenditionType,
                     width: Int? = nil,
                     height: Int? = nil,
                     quality: Float? = nil,
                     sizeType: SizeType) -> URL? {
        guard let url = renditions[renditionType] else { return nil }
        return applyTransformations(to: url, width: width, height: height, quality: quality, sizeType: sizeType)
    }
    
    // MARK: - Private Helpers
    
    private func applyTransformations(to url: URL,
                                      width: Int? = nil,
                                      height: Int? = nil,
                                      quality: Float? = nil,
                                      sizeType: SizeType) -> URL? {
        guard var components = URLComponents(url: url, resolvingAgainstBaseURL: false) else { return url }
        
        var queryItems = components.queryItems ?? []
        
        switch sizeType {
        case .downsize:
            if let quality {
                let qualityInt = Int(quality * 100)
                queryItems.append(URLQueryItem(name: "output-quality", value: "\(qualityInt)"))
            }
            
            if let downsizeValue = buildDownsizeValue(width: width, height: height) {
                queryItems.append(URLQueryItem(name: "downsize", value: downsizeValue))
            }
        case .around:
            safeLet(width, height) {
                queryItems.append(URLQueryItem(name: "fit", value: "around|\($0):\($1)"))
            }
        }
        components.queryItems = queryItems.isEmpty ? nil : queryItems
        return components.url
    }
    
    private func buildDownsizeValue(width: Int?, height: Int?) -> String? {
        switch (width, height) {
        case let (w?, nil):
            return "\(w)px:*"
        case let (nil, h?):
            return "*:\(h)px"
        case let (w?, h?):
            return "\(w)px:\(h)px"
        case (nil, nil):
            return nil
        }
    }
    
}
