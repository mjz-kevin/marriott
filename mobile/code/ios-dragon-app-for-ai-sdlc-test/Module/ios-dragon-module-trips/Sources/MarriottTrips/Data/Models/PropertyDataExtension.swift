//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 2/18/25.
//

import CommonData

// MARK: - Helpers/view state/etc
extension PropertyData {
    var cardImage: String? {
        imagesFrom(category: .preferred).first?.featureImageUrl
    }
    
    var portraitImage: String? {
        imagesFrom(category: .preferred).first?.wideImageUrl
    }
}
