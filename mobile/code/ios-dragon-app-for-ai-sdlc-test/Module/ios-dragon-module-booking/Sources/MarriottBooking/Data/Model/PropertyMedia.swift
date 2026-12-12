//
//  PropertyMedia.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/15.
//

struct PropertyMedia: Sendable {
    typealias RoomType = String
    
    let guestRooms: [Image]
    let suites: [Image]
    let hotelView: [Image]
    let services: [Image]
    let villas: [Image]

    struct Image: Sendable {
        let contentUri: String
        let caption: String?
        let roomType: [String]
    }
}

extension PropertyMedia {
    /// Keyed by a normalized (lowercased) room code so that product room
    /// identifiers (e.g. ACRS `basicInformation.type` "RM1K0003") match the
    /// DAC image codes regardless of casing. Mirrors the Global app, whose
    /// carousel lookup compares codes case-insensitively.
    var roomImageDictionary: [RoomType: [RoomImage]] {
        let roomImages: [RoomImage] = (guestRooms + suites + services + villas)
            .compactMap {
                return $0.toRoomImages()
            }
            .flatMap{ $0 }
        
        return Dictionary(grouping: roomImages) {
            $0.roomType.lowercased()
        }
    }
    
    func getImagesByRoomType(by roomType: String) -> [RoomImage] {
        if let images = roomImageDictionary[roomType.lowercased()] {
            return images
        }

        return []
    }
}

fileprivate extension PropertyMedia.Image {
    func toRoomImages() -> [RoomImage] {
        return roomType.map { roomType in
            RoomImage(
                roomType: roomType,
                contentUri: contentUri,
                caption: caption
            )
        }
    }
}

struct RoomImage: Sendable {
    let roomType: String
    let contentUri: String
    let caption: String?
}
