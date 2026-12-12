//
//  SourceContent.swift
//  Common
//
//  Created by Bain Kennedy on 11/19/24.
//

import Common
import Foundation

public struct SourceContent: Codable, Identifiable, Sendable {
    public let id = UUID()
    public var imageURL: URL?
    public var headlineText: String
    public var bodyText: String?
    public var destinationURL: URL?
    public var analyticsName: String?
    public var metaTags: String?
    public var overlayLabel: StyledOverlayLabelType?
    
    private enum CodingKeys: String, CodingKey {
        case imageURL
        case headlineText
        case bodyText
        case destinationURL
        case analyticsName
        case metaTags
        case overlayLabel
    }
    
    public init(headlineText: String,
                imageURL: URL? = nil,
                bodyText: String? = nil,
                destinationURL: URL? = nil,
                analyticsName: String? = nil,
                metaTags: String? = nil,
                overlayLabel: StyledOverlayLabelType? = nil) {
        self.imageURL = imageURL
        self.headlineText = headlineText
        self.bodyText = bodyText
        self.destinationURL = destinationURL
        self.analyticsName = analyticsName
        self.metaTags = metaTags
        self.overlayLabel = overlayLabel
    }
}

public extension SourceContent {
    @MainActor
    static var destinationSourceContent: [SourceContent] {
        return [
            .init(headlineText: "Toronto",
                  imageURL: URL(cachePath:"/marriottassets/marriott/YYZDL/yyzdl-attraction-downtown-7451-sq.jpg?interpolation=progressive-bilinear&resize=1140:*&crop=760:1140;*,*&output-quality=80"),
                  bodyText: "Explore",
                  destinationURL: URL(string: "marriott://mobile?fid=SR&ct=nycmq")!,
                  overlayLabel: .memberExclusive),
            .init(headlineText: "New Orleans",
                  imageURL: URL(string: "https://www.marriott.com/marriottassets/marriott/MSYBR/msybr-attraction-cathedral-0068-sq.jpg")!,
                  bodyText: "Explore",
                  destinationURL: URL(string: "marriott://mobile?fid=SR&ct=NewOrleans")!),
            .init(headlineText: "Nashville",
                  imageURL: URL(string: "https://www.marriott.com/marriottassets/marriott/BNACA/bnaca-attraction-entertainment-0061-sq.jpg")!,
                  bodyText: "Explore",
                  destinationURL: URL(string: "marriott://mobile?fid=SR&ct=Nashville")!),
            .init(headlineText: "San Antonio",
                  imageURL: URL(string: "https://www.marriott.com/marriottassets/marriott/SATRI/satri-attraction-skyline-6376-sq.jpg")!,
                  bodyText: "Explore",
                  destinationURL: URL(string: "marriott://mobile?fid=SR&ct=SanAntonio&st=TX&cn=US")!),
            .init(headlineText: "Savannah",
                  imageURL: URL(string: "https://www.marriott.com/marriottassets/marriott/SAVWI/savwi-downtown-savannah-9091-sq.jpg")!,
                  bodyText: "Explore",
                  destinationURL: URL(string: "marriott://mobile?fid=SR&ct=Savannah")!,
                  overlayLabel: .limitedTimeOffer),
        ]
    
    }
}

//
//let destinationContentJSON = """
//[
//{
//  "imageURL": "https://www.marriott.com/marriottassets/marriott/HHHHR/hhhhr-attraction-lighthouse-0037-sq.jpg",
//  "headlineText": "Hilton Head",
//  "bodyText": "Explore",
//  "destinationURL": "marriott://mobile?fid=SR&ct=HiltonHead",
//  "analyticsName": "",
//  "metaTags": "NA"
//},
//{
//  "imageURL": "https://www.marriott.com/marriottassets/marriott/RDUSI/rdusi-raleigh-skyline-1196-sq.jpg",
//  "headlineText": "Raleigh",
//  "bodyText": "Explore",
//  "destinationURL": "marriott://mobile?fid=SR&ct=Raleigh&st=NC&cn=US",
//  "analyticsName": "",
//  "metaTags": "NA"
//},
//{
//  "imageURL": "https://cache.marriott.com/marriottassets/marriott/YYZDL/yyzdl-attraction-downtown-7451-sq.jpg?interpolation=progressive-bilinear&resize=1140:*&crop=760:1140;*,*&output-quality=80",
//  "headlineText": "Toronto",
//  "destinationURL": "marriott://mobile?fid=SR&ct=nycmq",
//  "bodyText": "Explore",
//  "analyticsName": "",
//  "metaTags": "NA"
//}
//]
//"""
//
//func getFeaturedDestinationContent() async -> [SourceContent] {
//    
//    
//    let decoder = JSONDecoder()
//    let jsonData = destinationContentJSON.data(using: .utf8)!
//    
//    Task {
//        do {
//            let items = try decoder.decode([SourceContent].self, from: jsonData)
//            return items
//        } catch {
//            print("Broken: \(error)")
//        }
//        
//        
//        return []
//    }
//}
