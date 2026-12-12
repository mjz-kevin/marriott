//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 12/23/24.
//

import SwiftUI
import CommonUI

struct EmptyTripsView: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    
    let category: TripCategory
    
//    enum TripsType {
//        case current
//        case past
//        case canceled
//    }
    
    var subText: LocalizedStringResource {
        switch category {
        case .current:
            TripsMainScreen.Localizable.emptyUpcomingTrips
        case .past:
            TripsMainScreen.Localizable.emptyPastTrips
        case .cancelled:
            TripsMainScreen.Localizable.emptyCanceledTrips
        }
    }
    
    var body: some View {
        VStack(spacing: .space.xLarge) {
            Image("EmptyStateBackground", bundle: .module)
                .resizable()
                .scaledToFit()
                .frame(height: 225)
                .frame(maxWidth: .infinity)
                .padding(.top, .space.medium)
                .accessibilityIdentifier("emptyStateImage")
            
            EmptyStateCardView(cardType: .noIcon, bodyText: String(localized: subText), buttonTitle: String (localized: TripsMainScreen.Localizable.bookATripButtonLabel)) {
                dataStore.request(externalAction: .newReservation)
            }
            .padding(.spaceRole.cardMarginDefault)
        }
        .transaction { transaction in
            transaction.animation = nil
        }
    }
}

#Preview {
    EmptyTripsView(category: .current)
        .previewFontLoading()
        .environment(DataStore.mockStore())
}

#Preview {
    EmptyTripsView(category: .past)
        .previewFontLoading()
        .environment(DataStore.mockStore())
}

#Preview {
    EmptyTripsView(category: .cancelled)
        .previewFontLoading()
        .environment(DataStore.mockStore())
}
