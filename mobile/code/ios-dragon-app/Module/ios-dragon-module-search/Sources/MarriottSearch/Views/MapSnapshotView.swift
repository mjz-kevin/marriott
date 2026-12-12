//
//  MapSnapshotView.swift
//  MarriottShop
//
//  Created by Bain Kennedy on 8/15/25.
//

import SwiftUI
@preconcurrency import MapKit
import Common
import CommonUI
import CommonData

/// A view that displays a static map snapshot with a brand icon overlay
struct MapSnapshotView<IconView: View>: View {
//    let latitude: CLLocationDegrees
//    let longitude: CLLocationDegrees
//    let brandCode: String?
//    let propertyCode: String?
    let coordinate: CLLocationCoordinate2D
    let iconView: IconView
    let span: MKCoordinateSpan
    
    @State private var mapImage: UIImage?
    @State private var isLoading = true
    
    init(
//        latitude: CLLocationDegrees,
//        longitude: CLLocationDegrees,
        coordinate: CLLocationCoordinate2D,
//        brandCode: String? = nil,
//        propertyCode: String? = nil,
        @ViewBuilder iconView: () -> IconView,
        span: MKCoordinateSpan = MKCoordinateSpan(latitudeDelta: 0.01, longitudeDelta: 0.01)
    ) {
//        self.latitude = latitude
//        self.longitude = longitude
//        self.brandCode = brandCode
//        self.propertyCode = propertyCode
        self.coordinate = coordinate
        self.iconView = iconView()
        self.span = span
    }
    
    var body: some View {
        GeometryReader { proxy in
            let cardShape = RoundedRectangle(cornerRadius: .borderRadius.small)
            Group {
                if let mapImage = mapImage {
                    Image(uiImage: mapImage)
                        .resizable()
                        .aspectRatio(contentMode: .fill)
                        .clipShape(cardShape)
                        .overlay {
                            // Simple overlay with brand icon
                            iconView
                            
//                            if let brandCode = brandCode {
//                                // Brand icon in a circle
//                                BrandLogoImage(
//                                    brandCode: brandCode,
//                                    propertyCode: propertyCode,
//                                    renderingMode: .template(AnyShapeStyle(.white))
//                                )
//                                .frame(width: 32, height: 32)
//                                .frame(width: 48, height: 48)
//                                .background {
//                                    Circle()
//                                        .fill(getBrandColor(for: brandCode))
//                                }
//                            }
                        }
                } else {
                    cardShape
                        .fill(.theme.background.card)
                        .overlay(
                            ProgressView()
                                .progressViewStyle(CircularProgressViewStyle())
                        )
                        .task(id: proxy.size) {
                            guard proxy.size.width > 0, proxy.size.height > 0 else { return }
                            await generateMapSnapshot(in: .init(width: proxy.size.width, height: proxy.size.height))
                        }
                }
            }
            .clipShape(cardShape)
        }
        // Confirmed with design, component is fixed height
        .frame(height: 169)
    }
    
    @MainActor
    private func generateMapSnapshot(in size: CGSize = .init(width: 500, height: 500)) async {
        let region = MKCoordinateRegion(center: coordinate, span: span)
        
        let options = MKMapSnapshotter.Options()
        options.region = region
        options.size = size
        options.scale = UIScreen.main.scale
        options.mapType = .standard
        options.pointOfInterestFilter = .includingAll
        
        let snapshotter = MKMapSnapshotter(options: options)
        
        do {
            let snapshot = try await snapshotter.start()
            self.mapImage = snapshot.image
            self.isLoading = false
        } catch {
            print("Error generating map snapshot: \(error)")
            self.isLoading = false
        }
    }
}

// MARK: - Alternative: Simple Map with Annotation
/// Alternative implementation using Map with annotations (if performance allows)
struct MapWithAnnotationView: View {
    let latitude: CLLocationDegrees
    let longitude: CLLocationDegrees
    let brandCode: String?
    let propertyCode: String?
    let span: MKCoordinateSpan
    
    init(
        latitude: CLLocationDegrees,
        longitude: CLLocationDegrees,
        brandCode: String? = nil,
        propertyCode: String? = nil,
        span: MKCoordinateSpan = MKCoordinateSpan(latitudeDelta: 0.01, longitudeDelta: 0.01)
    ) {
        self.latitude = latitude
        self.longitude = longitude
        self.brandCode = brandCode
        self.propertyCode = propertyCode
        self.span = span
    }
    
    private var region: MKCoordinateRegion {
        MKCoordinateRegion(
            center: CLLocationCoordinate2D(latitude: latitude, longitude: longitude),
            span: span
        )
    }
    
    var body: some View {
        Map(initialPosition: .region(region)) {
            Annotation("", coordinate: CLLocationCoordinate2D(latitude: latitude, longitude: longitude)) {
                if let brandCode = brandCode {
                    // Brand icon in a circle
                    ZStack {
                        Circle()
                            .fill(getBrandColor(for: brandCode))
                            .frame(width: 48, height: 48)
                        
                        Circle()
                            .stroke(.white, lineWidth: 2)
                            .frame(width: 48, height: 48)
                        
                        BrandLogoImage(brandCode: brandCode, propertyCode: propertyCode, renderingMode: .template(AnyShapeStyle(.white)))
                            .frame(width: 32, height: 32)
                    }
                }
            }
        }
        .mapStyle(.standard)
        .mapControlVisibility(.hidden)
        .allowsHitTesting(false) // Disable interaction for static appearance
    }
    
    private func getBrandColor(for brandCode: String?) -> Color {
        guard let brandCode = brandCode,
              let brand = Brand(rawValue: brandCode) else {
            return Color.HotelBrand.marriottHotels.category(.brandIcon)
        }
        return brand.brandColor.category(.brandIcon)
    }
}

// MARK: - Preview
#Preview("Snapshot Version") {
    ScrollView {
        VStack(spacing: .space.large) {
            // Shanghai Marriott Hotel
            MapSnapshotView(coordinate: CLLocationCoordinate2D(
                latitude: 31.230416,
                longitude: 121.473701
            )) {
                BrandLogoImage(
                    brandCode: "MC",
                    propertyCode: nil,
                    renderingMode: .template(AnyShapeStyle(.white))
                )
                .frame(width: 32, height: 32)
                .frame(width: 48, height: 48)
                .background {
                    Circle()
                        .fill(.green)
                }
            }
            .frame(height: 168)
            .clipped()
            
            
            MapSnapshotView(coordinate: CLLocationCoordinate2D(
                    latitude: 31.2352,
                    longitude: 121.4737
            )) {
                BrandLogoImage(
                    brandCode: "JW",
                    propertyCode: nil,
                    renderingMode: .template(AnyShapeStyle(.white))
                )
                .frame(width: 32, height: 32)
                .frame(width: 48, height: 48)
                .background {
                    Circle()
                        .fill(.orange)
                }
            }
            .frame(height: 168)
            .clipped()
            
            MapSnapshotView(coordinate: CLLocationCoordinate2D(
                    latitude: 31.2352,
                    longitude: 121.4737
            )) {
                BrandLogoImage(
                    brandCode: "OX",
                    propertyCode: nil,
                    renderingMode: .template(AnyShapeStyle(.white))
                )
                .frame(width: 32, height: 32)
                .frame(width: 48, height: 48)
                .background {
                    Circle()
                        .fill(.red)
                }
            }
            .frame(height: 168)
            .clipped()
        }
        .padding(.horizontal, .spaceRole.appMargin)
    }
    .background(.theme.background.base)
}

#Preview("Map with Annotation Version") {
    ScrollView {
        VStack(spacing: .space.large) {
            // Shanghai Marriott Hotel
            MapWithAnnotationView(
                latitude: 31.230416,
                longitude: 121.473701,
                brandCode: "MC" // Marriott Hotels and Resorts
            )
            .frame(height: 200)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
            
            // JW Marriott Shanghai
            MapWithAnnotationView(
                latitude: 31.2352,
                longitude: 121.4737,
                brandCode: "JW" // JW Marriott
            )
            .frame(height: 200)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
            
            // Moxy Hotel
            MapWithAnnotationView(
                latitude: 31.2396,
                longitude: 121.4760,
                brandCode: "OX" // Moxy Hotels
            )
            .frame(height: 200)
            .clipShape(RoundedRectangle(cornerRadius: .borderRadius.cardDefault))
        }
        .padding(.horizontal, .spaceRole.appMargin)
    }
}
