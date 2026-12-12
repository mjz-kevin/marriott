//
//  DiscoverTravelInsModel.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/9/15.
//

import Foundation
import MBoxes
import Common
import CommonData

struct DiscoverTravelInsModel: MboxComponent {
    
    let content: [Content]?
}

extension DiscoverTravelInsModel {
    
    private struct BaseContent: Decodable {
        let layoutHint: DiscoverTravelInsModel.Content.LayoutHint
    }
    
    enum Content: MboxComponent {
        case vertical(VerticalItem)
        case layered(LayeredItem)
        case square(SquareItem)
        
        var expirationDate: Date? {
            switch self {
            case .vertical(let item): return item.expirationDate
            case .layered(let item): return item.expirationDate
            case .square(let item): return item.expirationDate
            }
        }
        
        var postDate: Date? {
            switch self {
            case .vertical(let item): return item.postDate
            case .layered(let item): return item.postDate
            case .square(let item): return item.postDate
            }
        }
        
        var destination: URL? {
            switch self {
            case .vertical(let item): return item.destination
            case .layered(let item): return item.destination
            case .square(let item): return item.destination
            }
        }
        
        var tracking: Tracking? {
            switch self {
            case .vertical(let item): item.tracking
            case .layered(let item): item.tracking
            case .square(let item): item.tracking
            }
        }
        
        init(from decoder: Decoder) throws {
            let container = try decoder.singleValueContainer()
            let base = try BaseContent(from: decoder)
            
            switch base.layoutHint {
            case .vertical:
                let item = try container.decode(VerticalItem.self)
                self = .vertical(item)
            case .layered:
                let item = try container.decode(LayeredItem.self)
                self = .layered(item)
            case .square:
                let item = try container.decode(SquareItem.self)
                self = .square(item)
            }
        }
    }
}

extension DiscoverTravelInsModel.Content {
    
    enum LayoutHint: String, MboxComponent {
        
        case vertical, layered, square
    }
    
    struct VerticalItem: MboxComponent {
        
        let tracking: Tracking?
        let layoutHint: LayoutHint?
        let postDate: Date?
        let expirationDate: Date?
        @Convert<EmptyToNil> var tag: String?
        let image: URL?
        let title: String?
        let destination: URL?
    }
    
    struct LayeredItem: MboxComponent {
        
        let tracking: Tracking?
        let layoutHint: LayoutHint?
        let postDate: Date?
        let expirationDate: Date?
        @Convert<EmptyToNil> var tag: String?
        let image: URL?
        let title: String?
        let subTitle: String?
        let destination: URL?
    }
    
    struct SquareItem: MboxComponent {
        
        let tracking: Tracking?
        let layoutHint: LayoutHint?
        let postDate: Date?
        let expirationDate: Date?
        let image: URL?
        let title: String?
        let subTitle: String?
        let destination: URL?
    }
}
