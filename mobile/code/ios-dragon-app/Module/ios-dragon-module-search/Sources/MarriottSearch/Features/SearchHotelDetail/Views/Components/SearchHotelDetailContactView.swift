//
//  HotelContactSection.swift
//  MarriottShop
//
//  Created by Bain Kennedy on 7/25/25.
//

import SwiftUI
import CommonUI
import CommonData
import MapKit
import Common

extension SearchHotelDetail {
    struct ContactView: View {
        @Environment(\.navControl) private var navControl
        @Environment(\.hotelBrand) var hotelBrand
        
        @State private var isPresntOpenInMapsSheet = false
        @State var fullAddress: String?

        let property: Property
        
        var body: some View {
            VStack(alignment: .leading, spacing: .space.large) {
                VStack(alignment: .leading, spacing: .space.medium) {
                    // Address
                    if let fullAddress, let coordinate = property.coordinate {
                        Button {
                            isPresntOpenInMapsSheet.toggle()
                        } label: {
                            HStack(spacing: .space.large) {
                                Text(fullAddress)
                                    .textStyle(.subtitleMedium)
                                    .multilineTextAlignment(.leading)
                                    .frame(maxWidth: .infinity, alignment: .leading)
                                Image(icon: .hospitality(type: .directions))
                            }
                        }
                        .foregroundStyle(.theme.text.default)
                        .openInMaps(
                            isPresent: $isPresntOpenInMapsSheet,
                            property: property
                        )
                        .onChange(of: isPresntOpenInMapsSheet) { }
                    }
                    
                    // Phone Number
                    if let phone = property.contact?.phoneNumber {
                        Button {
                            if let url = URL(string: "tel://\(phone)") {
                                UIApplication.shared.open(url)
                            }
                        } label: {
                            Text(phone)
                                .foregroundStyle(brandStyle)
                                .textStyle(.bodyMedium)
                                .multilineTextAlignment(.leading)
                        }
                        .buttonStyle(.plain)
                    }
                }
                
                if let coordinate = property.coordinate, let brandCode = property.brand?.id {
                    Button {
                        navControl.navigateToLocationDetail(property: property)
                    } label: {
                        Map(
                            initialPosition: .region(
                                .init(
                                    center: CLLocationCoordinate2D(
                                        latitude: coordinate.latitude,
                                        longitude: coordinate.longitude
                                    ),
                                    span: .init(latitudeDelta: 0.01, longitudeDelta: 0.01)
                                )
                            )
                        )
                        // Confirmed with design, component is fixed height
                        .frame(height: 169)
                        .overlay {
                            if let brand = Brand(code: brandCode) {
                                BrandLogoImage(
                                    brandCode: brandCode,
                                    propertyCode: property.id,
                                    renderingMode: .template(AnyShapeStyle(brand.brandColor.category(.brandActionReverse)))
                                )
                                .frame(width: 32, height: 32)
                                .frame(width: 48, height: 48)
                                .background {
                                    Circle()
                                        .fill(brand.brandColor.category(.brandActionBackground))
                                }
                            }
                        }
                        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.small))
                        .disabled(true)
                    }
                }
            }
            .onChange(of: property.contact?.address, initial: true) { _, newValue in
                fullAddress = newValue?.fullAddress()
            }
        }
        
        private var brandStyle: any ShapeStyle {
            if let color = hotelBrand?.category(.brandTextLink) {
                return color
            } else {
                return .theme.text.default
            }
            
        }
    }
}

