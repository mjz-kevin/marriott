//
//  OpenInMapsModifier.swift
//  MarriottSearch
//
//  Created by Nobel on 2025/9/1.
//

import SwiftUI
import CommonData
import CommonUI
import CoreLocation

/// A Search module-specific wrapper for Property objects that supports local language address fetching.
struct OpenInMapsModifierForProperty: ViewModifier {
    @Binding var isPresent: Bool
    let property: Property
    
    @Environment(SharedEnvironment.self) var sharedEnvironment
    
    func body(content: Content) -> some View {
        if let coordinate = property.coordinate {
            content.openInMaps(
                isPresent: $isPresent,
                location: MapLocationInfo(
                    name: property.name ?? "",
                    latitude: coordinate.latitude,
                    longitude: coordinate.longitude,
                    fullAddress: property.contact?.address?.fullAddress(),
                    fetchLocalLanguageAddress: {
                        try await fetchLocalLanguageAddress(for: property)
                    }
                )
            )
        } else {
            content
        }
    }
    
    /// Fetches the address in the local language by changing the request locale.
    private func fetchLocalLanguageAddress(for property: Property) async throws -> String? {
        guard let countryCode = property.contact?.address?.country?.code else { return nil }
        
        return try await TaskLocal.$requestLocale.withValue(Locale(identifier: countryCode)) {
            try await sharedEnvironment.propertyStore.fetchBasicInfo(for: property.id)
            return property.contact?.address?.fullAddress()
        }
    }
}

extension View {
    /// Opens maps with Property object, supporting local language address fetching.
    func openInMaps(
        isPresent: Binding<Bool>,
        property: Property
    ) -> some View {
        modifier(OpenInMapsModifierForProperty(isPresent: isPresent, property: property))
    }
}

#Preview {
    @Previewable @State var isPresent = true
    
    Button("Open") {
        isPresent.toggle()
    }
    .modifier(
        OpenInMapsModifierForProperty(isPresent: $isPresent,
                                      property: Property.mock)
    )
}
