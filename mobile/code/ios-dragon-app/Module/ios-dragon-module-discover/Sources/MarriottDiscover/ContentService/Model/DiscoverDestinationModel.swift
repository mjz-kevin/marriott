//
//  DiscoverDestinationModel.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/9/15.
//

import Foundation
import MBoxes
import Common

struct DiscoverDestinationModel: MboxComponent {
    
    let expirationDate: Date?
    let content: [Content]?
}

extension DiscoverDestinationModel {
    
    private struct BaseContent: Decodable {
        let layoutHint: DiscoverDestinationModel.Content.LayoutHint
    }
    
    enum Content: MboxComponent {
        
        case gridFour(GridFourItem)
        case topWide(TopWideItem)
        case rightStack(RightStackItem)
        
        init(from decoder: Decoder) throws {
            let container = try decoder.singleValueContainer()
            let base = try BaseContent(from: decoder)
            
            switch base.layoutHint {
            case .gridFour:
                let item = try container.decode(GridFourItem.self)
                self = .gridFour(item)
            case .topWide:
                let item = try container.decode(TopWideItem.self)
                self = .topWide(item)
            case .rightStack:
                let item = try container.decode(RightStackItem.self)
                self = .rightStack(item)
            }
        }
    }
}

extension DiscoverDestinationModel.Content {
    
    enum LayoutHint: String, MboxComponent {
        
        case gridFour, topWide, rightStack
    }
    
    struct GridFourItem: MboxComponent {
        
        let layoutHint: LayoutHint?
        let title: String?
        let content: [Content]
    }
    
    struct TopWideItem: MboxComponent {
        
        let layoutHint: LayoutHint?
        let title: String?
        let content: [Content]
    }
    
    struct RightStackItem: MboxComponent {
        
        let tracking: Tracking?
        let layoutHint: LayoutHint?
        let title: String?
        let backgroundImage: URL?
        let label: String?
        let destination: URL?
        let content: [Content]
    }
}

extension DiscoverDestinationModel.Content.GridFourItem {
    
    struct Content: MboxComponent {
        
        let tracking: Tracking?
        let title: String?
        let subTitle: String?
        let image: URL?
        let destination: URL?
    }
}

extension DiscoverDestinationModel.Content.TopWideItem {
    
    struct Content: MboxComponent {
        
        let tracking: Tracking?
        let title: String?
        let subTitle: String?
        let image: URL?
        let destination: URL?
    }
}

extension DiscoverDestinationModel.Content.RightStackItem {
    
    struct Content: MboxComponent {
        
        let tracking: Tracking?
        let title: String?
        let image: URL?
        let destination: URL?
    }
}
