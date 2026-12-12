//
//  RateDetailsInfo.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/22/25.
//

import SwiftUI
import CommonUI

struct RateDetailsDisclosureSection: View {
    
    @Environment(Trip.self) var trip
    
    var rateName: String? {
        trip.room.rate.name
    }
    
    var rateDescription: String? {
        guard let rateFacts = trip.room.termsAndConditions.rules.first(where: { $0.category.code == .rateFact }) else { return nil }
        return rateFacts.descriptions.joined(separator: " ")
    }
    
    var body: some View {
        Section("Rate Details") {
            VStack {
                if let rateName {
                    Text(rateName)
                }
                if let rateDescription {
                    Text(rateDescription)
                }
            }
        }
    }
    
}

#Preview {
    RateDetailsDisclosureSection()
        .previewLocale(Locale.current.identifier, showControl: true)
        .trip(TripBuilder.checkInEligible)
}
