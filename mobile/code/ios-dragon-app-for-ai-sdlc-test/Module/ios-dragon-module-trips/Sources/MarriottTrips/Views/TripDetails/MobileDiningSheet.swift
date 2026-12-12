//
//  MobileDiningSheet.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/24/25.
//

import SwiftUI
import Common

struct MobileDiningSheet: View {
    @Environment(DataStore.self) private var dataStore
    @Environment(Trip.self) var trip: Trip
    @Environment(\.dismiss) private var dismiss

    @State private var diningUrlRequest: URLRequest? = nil
    @State private var isLoadingWeb = false
    @State private var showError = false
    @State private var errorMessage = ""

//    private var mobileDiningURL: URL? {
//        guard let propertyCode = trip.property.id else { return nil }
//
//        var components = URLComponents(string: "https://marriott-fb.iris.net")
//
//        let dateFormatter = ISO8601DateFormatter()
//        dateFormatter.formatOptions = [.withInternetDateTime, .withTimeZone]
//        dateFormatter.timeZone = TimeZone(secondsFromGMT: 0)
//
//        let arrivalDateString = dateFormatter.string(from: trip.arrivalDate.asDate())
//        let departureDateString = dateFormatter.string(from: trip.departureDate.asDate())
//
//        components?.queryItems = [
//            URLQueryItem(name: "MCODE", value: propertyCode),
//            URLQueryItem(name: "ARRDATE", value: arrivalDateString),
//            URLQueryItem(name: "CODATE", value: departureDateString),
//            URLQueryItem(name: "RCONF", value: trip.confirmationNumber)
//        ]
//
//        if let firstName = trip.guestList.primaryGuest.givenName {
//            components?.queryItems?.append(URLQueryItem(name: "FNAME", value: firstName))
//        }
//        if let lastName = trip.guestList.primaryGuest.surname {
//            components?.queryItems?.append(URLQueryItem(name: "LNAME", value: lastName))
//        }
//
//        let languageCode = Locale.current.language.languageCode?.identifier ?? "en"
//        components?.queryItems?.append(URLQueryItem(name: "LANG", value: languageCode))
//
//        return components?.url
//    }

    var body: some View {
        NavigationStack {
            Group {
                if let diningUrlRequest {
                    MobileDiningWebView(request: diningUrlRequest, isLoading: $isLoadingWeb)
                        .overlay(alignment: .top) {
                            if isLoadingWeb {
                                ProgressView()
                                    .padding()
                                    .background(.regularMaterial)
                                    .clipShape(RoundedRectangle(cornerRadius: 8))
                                    .padding()
                            }
                        }
                } else if showError {
                    ContentUnavailableView(
                        "Unable to Load",
                        systemImage: "exclamationmark.triangle",
                        description: Text(errorMessage.isEmpty ? "Could not load mobile dining service" : errorMessage)
                    )
                } else {
                    ProgressView("Loading...")
                        .frame(maxWidth: .infinity, maxHeight: .infinity)
                }
            }
            .navigationTitle("Browse and Order")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Done") { dismiss() }
                }
            }
        }
        .task {
            do {
                diningUrlRequest = try await dataStore.send(
                    action: .getDiningRequest(trip),
                    requestId: "getDiningRequest-\(trip.id)"
                )
            } catch {
                showError = true
                print(error.localizedDescription)
            }
        }
    }
}
