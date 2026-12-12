//
//  CobrandModel.swift
//  CommonData
//
//  Created by Tao on 2025/11/6.
//  

import Foundation

public struct CobrandModel: Codable, Sendable {
    public let analyticsName: String?
    public let imageURL: URL?
    public let imageAltTag: String?
    public let headlineText: String?
    public let bodyText: String?
    public let callToActionText: String?
    public let destinationURL: String?
    
    public init(
        analyticsName: String?,
        imageURL: URL?,
        imageAltTag: String?,
        headlineText: String?,
        bodyText: String?,
        callToActionText: String?,
        destinationURL: String?
    ) {
        self.analyticsName = analyticsName
        self.imageURL = imageURL
        self.imageAltTag = imageAltTag
        self.headlineText = headlineText
        self.bodyText = bodyText
        self.callToActionText = callToActionText
        self.destinationURL = destinationURL
    }
}

extension CobrandModel {
    public enum PrequalFilter {
        public static let nonrespath = "_nonrespath"
        public static let respath = "_respath"
    }
}
