//
//  RecommendForYouModel.swift
//  MBoxes
//
//  Created by Ethan on 2025/10/17.
//

import Foundation
import Common
import CommonUI

public struct RecommendForYouModel: MboxComponent {

    private let offerTag: String?
    public var imageURL: URL?
    public let headlineText: String?
    public let bodyText: String?
    public let destinationURL: URL?
    public let category: String?
    public let analyticsCategory: String?
    public let analyticsName: String?
    public let metaTags: String?
    public let offerExpirationDate: Date?
    
    public var isExpired: Bool {
        (offerExpirationDate ?? .distantFuture) < Date.now
    }
    
    public init(
        offerTag: String?,
        imageURL: URL? = nil,
        headlineText: String?,
        bodyText: String? = nil,
        destinationURL: URL?,
        category: String?,
        analyticsCategory: String?,
        analyticsName: String?,
        metaTags: String?,
        offerExpirationDate: Date?
    ) {
        self.offerTag = offerTag
        self.imageURL = imageURL
        self.headlineText = headlineText
        self.bodyText = bodyText
        self.destinationURL = destinationURL
        self.category = category
        self.analyticsCategory = analyticsCategory
        self.analyticsName = analyticsName
        self.metaTags = metaTags
        self.offerExpirationDate = offerExpirationDate
    }
}

public extension RecommendForYouModel {
    
    var tracking: Tracking? {
        .init(analyticsName: analyticsName, analyticsCategory: category?.nilIfBlank() ?? analyticsCategory, metaTags: metaTags)
    }
}

public extension RecommendForYouModel {
    
    var tag: StyledOverlayLabel.Tag? {
        guard let offerTag, !offerTag.isEmpty else { return nil }
        if let style = StyledOverlayLabelType(rawValue: offerTag) {
            return .style(style)
        } else {
            return .text(offerTag)
        }
    }
}
