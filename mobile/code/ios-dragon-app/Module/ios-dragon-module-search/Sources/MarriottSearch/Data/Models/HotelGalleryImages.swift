//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/18.
//  

import CommonData
import Foundation
import Common

extension Property {
    struct MediaImage: Equatable {
        let origin: Property.Media.Image
        let url: URL
        var title: String? { origin.title }
        
        init(origin: Property.Media.Image, url: URL) {
            self.origin = origin
            self.url = url
        }
        
        init?(origin: Property.Media.Image) {
            self.init(origin: origin, url: URL(cachePath: origin.path))
        }
    }
    
    var isNeedFetchMedia: Bool {
        media?.gallery.count ?? 0 == 0
    }
}

struct HotelGalleryImages: Identifiable, Equatable {
    var id: Property.Media.Category { category }
    
    let category: Property.Media.Category
    let title: LocalizedStringResource
    let images: [Property.MediaImage]
    
    init(category: Property.Media.Category, title: LocalizedStringResource, images: [Property.MediaImage]) {
        self.category = category
        self.title = title
        self.images = images
    }
    
    init(category: Property.Media.Category, title: LocalizedStringResource, images: [Property.Media.Image]) {
        self.category = category
        self.title = title
        self.images = images.compactMap { img in
            Property.MediaImage(origin: img)
        }
    }
}
