//
//  ImageMemoryCache.swift
//  CommonUI
//
//  Created by Paul Kim on 7/2/25.
//

import UIKit

final class ImageMemoryCache {
    private let cache = NSCache<NSURL, UIImage>()
    
    public var totalCostLimit: Int {
        get { cache.totalCostLimit }
        set { cache.totalCostLimit = newValue }
    }

    public init(totalCostLimit: Int) {
        cache.totalCostLimit = totalCostLimit
    }
    
    public subscript(url: URL) -> UIImage? {
        get {
            cache.object(forKey: url as NSURL)
        }
        set {
            if let image = newValue {
                let cost: Int
                if let cgImage = image.cgImage {
                    cost = cgImage.bytesPerRow * cgImage.height
                } else {
                    cost = Int(image.size.width * image.scale) * 
                           Int(image.size.height * image.scale) * 4
                }
                cache.setObject(image, forKey: url as NSURL, cost: cost)
            } else {
                cache.removeObject(forKey: url as NSURL)
            }
        }
    }
    
    public func removeAll() {
        cache.removeAllObjects()
    }
}
