//
//  UXLPropertyMediaQueryExtensions.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/15.
//

extension BookingUXLGraph.IOSChinaPropertyMediaQuery.Data.Property.Media {
    func toPropertyMedia() -> PropertyMedia {
        let guestRooms = photoGallery?.guestRooms?.edges ?? []
        let suites = photoGallery?.suites?.edges ?? []
        let hotelView = photoGallery?.hotelView?.edges ?? []
        let services = photoGallery?.services?.edges ?? []
        let villas = photoGallery?.villas?.edges ?? []

        return .init(
            guestRooms: guestRooms.compactMap { $0?.toMediaImage() },
            suites: suites.compactMap { $0?.toMediaImage() },
            hotelView: hotelView.compactMap { $0?.toMediaImage() },
            services: services.compactMap { $0?.toMediaImage() },
            villas: villas.compactMap { $0?.toMediaImage() }
        )
    }
}

fileprivate extension BookingUXLGraph.IOSChinaProductImageFragment.Edge {
    func toMediaImage() -> PropertyMedia.Image? {
        guard let node, let contentUri = node.imageUrls?.classicHorizontal else {
            return nil
        }
        
        return .init(
            contentUri: contentUri,
            caption: node.caption,
            roomType: node.roomPoolCodes + node.roomTypeCodes + (node.inventoryTypeCode?.compactMap { $0 } ?? [])
        )
    }
}
