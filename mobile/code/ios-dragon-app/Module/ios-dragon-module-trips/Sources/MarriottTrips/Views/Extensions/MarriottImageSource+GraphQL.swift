//
//  MarriottImageSource+GraphQL.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//

import Foundation
import CommonUI
import UXL

// MARK: - GraphQL Extensions

//extension MarriottImageSource {
//    /// Initialize from GraphQL ImageRendition fragment
////    init(from imageRendition: TripsUXLGraph.ImageRendition, defaultUrl: String? = nil) {
////        let renditions: [RenditionType: String] = [
////            .classicHorizontal: imageRendition.classicHorizontal,
////            .classicVertical: imageRendition.classicVertical,
////            .featureHorizontal: imageRendition.featureHorizontal,
////            .featureVertical: imageRendition.featureVertical,
////            .panoramicHorizontal: imageRendition.panoramicHorizontal,
////            .panoramicVertical: imageRendition.panoramicVertical,
////            .square: imageRendition.square,
////            .wideHorizontal: imageRendition.wideHorizontal,
////            .wideVertical: imageRendition.wideVertical
////        ].compactMapValues { $0 }
////        self.init(defaultUrl: defaultUrl, renditions: renditions)
////    }
//
//    /// Initialize from GraphQL ImageRenditionFragment
//    init(from fragment: TripsUXLGraph.ImageRenditionFragment) {
//        let renditions: [RenditionType: String] = [
//            .classicHorizontal: fragment.classicHorizontal,
//            .classicVertical: fragment.classicVertical,
//            .featureHorizontal: fragment.featureHorizontal,
//            .featureVertical: fragment.featureVertical,
//            .panoramicHorizontal: fragment.panoramicHorizontal,
//            .panoramicVertical: fragment.panoramicVertical,
//            .square: fragment.square,
//            .wideHorizontal: fragment.wideHorizontal,
//            .wideVertical: fragment.wideVertical
//        ].compactMapValues { $0 }
//        self.init(defaultUrl: nil, renditions: renditions)
//    }
//
//    /// Initialize from GraphQL ProductImageFragment
//    init(from fragment: TripsUXLGraph.ProductImageFragment) {
//        if let imageRendition = Mapper(from: fragment).imageUrls.fragments.imageRenditionFragment.getOptionalValue() {
//            self.init(from: imageRendition)
//        } else if let imageSrc = Mapper(from: fragment).imageSrc.getOptionalValue() {
//            self.init(url: imageSrc)
//        } else {
//            self.init(defaultUrl: nil, renditions: [RenditionType: String]())
//        }
//    }
//}
//

extension MarriottImageSource {

    /// Initialize from GraphQL IOSChinaImageRenditionFragment
    init(from fragment: TripsUXLGraph.IOSChinaTripsImageRenditionFragment) {
        let renditions: [RenditionType: String] = [
            .classicHorizontal: fragment.classicHorizontal,
            .classicVertical: fragment.classicVertical,
            .featureHorizontal: fragment.featureHorizontal,
            .featureVertical: fragment.featureVertical,
            .panoramicHorizontal: fragment.panoramicHorizontal,
            .panoramicVertical: fragment.panoramicVertical,
            .square: fragment.square,
            .wideHorizontal: fragment.wideHorizontal,
            .wideVertical: fragment.wideVertical
        ].compactMapValues { $0 }
        self.init(defaultUrl: nil, renditions: renditions)
    }

    /// Initialize from GraphQL IOSChinaProductImageFragment
    init(from fragment: TripsUXLGraph.IOSChinaTripsProductImageFragment) {
        if let imageRendition = fragment.imageUrls?.fragments.iOSChinaTripsImageRenditionFragment {
            self.init(from: imageRendition)
        } else if let imageSrc = fragment.imageSrc {
            self.init(url: imageSrc)
        } else {
            self.init(defaultUrl: nil, renditions: [RenditionType: String]())
        }
    }

    /// Initialize from GraphQL IOSChinaTripsCommerceProductImageFragment
    init(from fragment: TripsUXLGraph.IOSChinaTripsCommerceProductImageFragment) {
        if let imageRendition = fragment.imageUrls?.fragments.iOSChinaTripsImageRenditionFragment {
            self.init(from: imageRendition)
        } else {
            self.init(defaultUrl: nil, renditions: [RenditionType: String]())
        }
    }
}
