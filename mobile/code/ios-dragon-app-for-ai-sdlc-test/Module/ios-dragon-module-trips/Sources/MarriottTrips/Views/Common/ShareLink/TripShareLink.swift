//
//  TripShareLink.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/24/25.
//

import SwiftUI
import CommonUI

struct TripShareLink<Content: View>: View {
    
    @Environment(Trip.self) var trip
    @ViewBuilder let content: () -> Content

    @State private var propertyImage: Image?
    @Environment(\.imageManager) private var imageManager

    var body: some View {
        let shareText = TripShareFormatter.formatTrip(trip)
        let propertyName = trip.property.name ?? "Hotel Reservation"

        if let propertyImage {
            ShareLink(
                item: shareText,
                subject: Text(propertyName),
                message: Text(shareText),
                preview: SharePreview(
                    propertyName,
                    image: propertyImage
                )
            ) {
                content()
            }
        } else {
            ShareLink(
                item: shareText,
                subject: Text(propertyName),
                message: Text(shareText)
            ) {
                content()
            }
            .task {
                await loadPropertyImage()
            }
        }
    }

    @MainActor
    private func loadPropertyImage() async {
        guard let imageSource = trip.property.primaryImage,
              let url = imageSource.url else {
            return
        }

        do {
            if let result = try await imageManager?.loadImage(from: url, policy: .disk) {
                let (uiImage, _) = result
                self.propertyImage = Image(uiImage: uiImage)
            }
        } catch {
            // Silently fail
        }
    }
}
