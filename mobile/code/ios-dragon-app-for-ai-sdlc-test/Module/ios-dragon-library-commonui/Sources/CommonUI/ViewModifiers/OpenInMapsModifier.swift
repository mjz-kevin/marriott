//
//  OpenInMapsModifier.swift
//  CommonUI
//
//  Created by Nobel on 2025/9/1.
//

import SwiftUI
import MapKit
import UIKit

public struct MapLocationInfo {
    public let name: String
    public let latitude: Double
    public let longitude: Double
    public let fullAddress: String?
    /// A closure that fetches the address in the local language asynchronously
    public let fetchLocalLanguageAddress: (() async throws -> String?)?
    
    public init(
        name: String,
        latitude: Double,
        longitude: Double,
        fullAddress: String? = nil,
        fetchLocalLanguageAddress: (() async throws -> String?)? = nil
    ) {
        self.name = name
        self.latitude = latitude
        self.longitude = longitude
        self.fullAddress = fullAddress
        self.fetchLocalLanguageAddress = fetchLocalLanguageAddress
    }
}


public struct OpenInMapsModifier: ViewModifier {
    @Binding var isPresent: Bool
    let location: MapLocationInfo
    @State private var isPresentAddressDetail = false
    
    @Environment(\.openURL) var openURL
    
    public func body(content: Content) -> some View {
        content
            .confirmationDialog(
                String(localized: Localizable.getDirections),
                isPresented: $isPresent,
                titleVisibility: .visible
            ) {
                Button(String(localized: Localizable.openInAppleMaps)) {
                    let mapItem = MKMapItem(placemark: .init(coordinate: .init(latitude: location.latitude, longitude: location.longitude)))
                    mapItem.name = location.name
                    mapItem.openInMaps(launchOptions: [MKLaunchOptionsDirectionsModeKey: MKLaunchOptionsDirectionsModeDriving])
                }
                
                if MapAvailability.isGoogleMapsInstalled() {
                    Button(String(localized: Localizable.openInGoogleMaps)) {
                        if let url = URL(string: String(format: "comgooglemaps://?daddr=%f,%f&zoom=14&views=traffic", location.latitude, location.longitude)) {
                            openURL(url)
                        }
                    }
                }
                
                if MapAvailability.isWazeInstalled() {
                    Button(String(localized: Localizable.openInWaze)) {
                        if let url = URL(string: String(format: "waze://?ll=%f,%f&navigate=yes", location.latitude, location.longitude)) {
                            openURL(url)
                        }
                    }
                }
                
                if MapAvailability.isAMapInstalled() {
                    Button(String(localized: Localizable.openInAmap)) {
                        let encodedName = location.name.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? location.name
                        if let url = URL(string: String(format: "iosamap://path?sourceApplication=Marriott&dlat=%f&dlon=%f&dname=%@&dev=0&t=0", location.latitude, location.longitude, encodedName)) {
                            openURL(url)
                        }
                    }
                }
                
                if MapAvailability.isBaiduMapInstalled() {
                    Button(String(localized: Localizable.openInBaiduMaps)) {
                        let encodedName = location.name.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? location.name
                        if let url = URL(string: String(format: "baidumap://map/direction?origin={{我的位置}}&destination=name:%@|latlng:%f,%f&coord_type=gcj02&mode=driving&src=Marriott", encodedName, location.latitude, location.longitude)) {
                            openURL(url)
                        }
                    }
                }
                
                if MapAvailability.isTencentMapInstalled() {
                    Button(String(localized: Localizable.openInTencentMaps)) {
                        let encodedName = location.name.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? location.name
                        if let url = URL(string: String(format: "qqmap://map/routeplan?type=drive&from=我的位置&fromcoord=CurrentLocation&to=%@&tocoord=%f,%f", encodedName, location.latitude, location.longitude)) {
                            openURL(url)
                        }
                    }
                }
                
                if let fullAddress = location.fullAddress {
                    Button(String(localized: Localizable.copyAddress)) {
                        UIPasteboard.general.string = fullAddress
                    }
                }
                
                ///CNAPP-3694: Map Navigation Action Sheet - Hide 'Address in local language 当地语言' entrance
//                Button(String(localized: Localizable.addressInLocalLanguage)) {
//                    isPresentAddressDetail.toggle()
//                }
            }
            .sheet(isPresented: $isPresentAddressDetail) {
                HotelAddressView(
                    currentLanguageAddress: location.fullAddress,
                    fetchLocalLanguageAddress: location.fetchLocalLanguageAddress ?? { nil }
                )
                .styledSheet()
                .presentationDetents([.medium])
            }

    }
}

public extension View {
    func openInMaps(isPresent: Binding<Bool>, location: MapLocationInfo) -> some View {
        modifier(OpenInMapsModifier(isPresent: isPresent, location: location))
    }

    @ViewBuilder
    func openInMaps(isPresent: Binding<Bool>, location: MapLocationInfo?) -> some View {
        if let location {
            modifier(OpenInMapsModifier(isPresent: isPresent, location: location))
        } else {
            self
        }
    }
}

extension OpenInMapsModifier {
    @MainActor
    public struct MapAvailability {
        public static func isWazeInstalled() -> Bool {
            guard let url = URL(string: "waze://") else { return false }
            return UIApplication.shared.canOpenURL(url)
        }
        
        public static func isGoogleMapsInstalled() -> Bool {
            guard let url = URL(string: "comgooglemaps://") else { return false }
            return UIApplication.shared.canOpenURL(url)
        }
        
        public static func isAMapInstalled() -> Bool {
            guard let url = URL(string: "iosamap://") else { return false }
            return UIApplication.shared.canOpenURL(url)
        }
        
        public static func isBaiduMapInstalled() -> Bool {
            guard let url = URL(string: "baidumap://") else { return false }
            return UIApplication.shared.canOpenURL(url)
        }
        
        public static func isTencentMapInstalled() -> Bool {
            guard let url = URL(string: "qqmap://") else { return false }
            return UIApplication.shared.canOpenURL(url)
        }
    }
}

extension OpenInMapsModifier {
    private struct Localizable {
        static var getDirections: LocalizedStringResource {
            .init(
                "get_directions",
                defaultValue: "Get Directions",
                table: "Localizable",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Title for Get Directions sheet"
            )
        }
        
        static var openInAppleMaps: LocalizedStringResource {
            .init(
                "open_in_apple_maps",
                defaultValue: "Open in Apple Maps",
                table: "Localizable",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button that opens the location in Apple Maps"
            )
        }
        
        static var openInGoogleMaps: LocalizedStringResource {
            .init(
                "open_in_google_maps",
                defaultValue: "Open in Google Maps",
                table: "Localizable",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button that opens the location in Google Maps"
            )
        }
        
        static var openInWaze: LocalizedStringResource {
            .init(
                "open_in_waze",
                defaultValue: "Open in Waze",
                table: "Localizable",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button that opens the location in Waze"
            )
        }
        
        static var openInAmap: LocalizedStringResource {
            .init(
                "open_in_amap",
                defaultValue: "Open in AMap",
                table: "Localizable",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button that opens the location in AMap"
            )
        }
        
        static var openInBaiduMaps: LocalizedStringResource {
            .init(
                "open_in_baidu_maps",
                defaultValue: "Open in Baidu Maps",
                table: "Localizable",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button that opens the location in Baidu Maps"
            )
        }
        
        static var openInTencentMaps: LocalizedStringResource {
            .init(
                "open_in_tencent_maps",
                defaultValue: "Open in Tencent Maps",
                table: "Localizable",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button that opens the location in Tencent Maps"
            )
        }
        
        static var copyAddress: LocalizedStringResource {
            .init(
                "copy_address",
                defaultValue: "Copy Address",
                table: "Localizable",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button that copies the address to the clipboard"
            )
        }
        
        static var addressInLocalLanguage: LocalizedStringResource {
            .init(
                "address_in_local_language",
                defaultValue: "Address in Local Language",
                table: "Localizable",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button that shows the address translated into the local language"
            )
        }
    }
}
