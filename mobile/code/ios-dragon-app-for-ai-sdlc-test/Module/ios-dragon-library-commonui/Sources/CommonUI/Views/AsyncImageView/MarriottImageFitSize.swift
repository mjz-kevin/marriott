//
//  MarriottImageFitSize.swift
//  CommonUI
//

import Foundation

/// Standard Marriott CDN image fit presets (`around|width:height`).
public enum MarriottImageFitSize: Sendable, Equatable {
    /// `around|500:300`
    case thumbnail
    /// `around|1500:1000`
    case gallery
    /// `around|2000:1333`
    case hero
    /// `around|3000:2000`
    case fullsize
    /// Load without CDN fit transformation
    case original

    public var width: Int? {
        switch self {
        case .thumbnail: 500
        case .gallery: 1500
        case .hero: 2000
        case .fullsize: 3000
        case .original: nil
        }
    }

    public var height: Int? {
        switch self {
        case .thumbnail: 300
        case .gallery: 1000
        case .hero: 1333
        case .fullsize: 2000
        case .original: nil
        }
    }

    public var sizingStrategy: AsyncImageView.SizingStrategy {
        switch self {
        case .original:
            return .none
        default:
            return .fitSize(width: width, height: height)
        }
    }
}
