//
//  TripShareItem.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/24/25.
//

import Foundation
import SwiftUI

/// A shareable representation of a trip that conforms to Transferable protocol
struct TripShareItem: Identifiable, Transferable {
    let id = UUID()
    let text: String
    let propertyName: String
    let url: URL?

    init(trip: Trip) {
        self.text = TripShareFormatter.formatTrip(trip)
        self.propertyName = trip.property.name ?? "Hotel"

        if let propertyId = trip.property.id {
            self.url = URL(string: "https://www.marriott.com/hotels/travel/\(propertyId.lowercased())")
        } else {
            self.url = nil
        }
    }

    static var transferRepresentation: some TransferRepresentation {
        ProxyRepresentation(exporting: \.text)
    }
}
