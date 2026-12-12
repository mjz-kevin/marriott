//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 9/25/25.
//

//import SwiftUI
//import CommonUI
//import CommonData
//
//struct HotelDiningScreen: View {
//    @Environment(DataStore.self) private var dataStore: DataStore
//    @Environment(Trip.self) var trip: Trip
//    @Environment(\.navControl) var navControl
//    
//    @State private var diningUrlRequest: URLRequest? = nil
//    
//    //temp
//    var pageTitle = "Browse and Order"
//    
//    var body: some View {
//        Group {
//            if let diningUrlRequest {
//                WebViewRepresentable(urlRequest: diningUrlRequest)
//            } else {
//                ProgressView()
//            }
//        }
//        .task {
//            do {
//                diningUrlRequest = try await dataStore.diningRequest(for: trip)
//            } catch {
//                // error building dining url request
//            }
//        }
//    }
//}
//
//#Preview {
//    BonvoyNavigationStack {
//        HotelDiningScreen()
//            .environment(DataStore.mockStore())
//            .environment(TripBuilder.inStay)
//    }
//}

//import WebKit
//
//struct WebViewRepresentable: UIViewRepresentable {
//    private(set) var request: URLRequest
//    
//    init(url: URL, headers: [String: String] = [:]) {
//        var request = URLRequest(url: url)
//        
//        headers.forEach { key, value in
//            request.setValue(value, forHTTPHeaderField: key)
//        }
//        
//        self.request = request
//    }
//    
//    init(urlRequest: URLRequest) {
//        self.request = urlRequest
//    }
//    
//    func makeUIView(context: Context) -> WKWebView {
//        let webView = WKWebView()
//        webView.load(request)
//        
//        return webView
//    }
//    
//    func updateUIView(_ uiView: WKWebView, context: Context) {}
//}
