//
//  SwiftUIView.swift
//  MarriottShop
//
//  Created by Nobel on 2025/8/28.
//

import SwiftUI
import MapKit
import CommonUI
import CommonData
import TipKit

extension SearchHotelDetail {
    struct LocationScreen: View {
        @Environment(\.dismiss) var dismiss
        @State var isShowTip = false
        @State private var isPresntOpenInMapsSheet = false
        
        let property: Property
        
        var body: some View {
            if let coordinate = property.coordinate.map({ CLLocationCoordinate2D(latitude: $0.latitude, longitude: $0.longitude) }) {
                Map(
                    initialPosition: .camera(.init(centerCoordinate: coordinate, distance: 1000)),
                    content: {
                        Annotation("", coordinate: coordinate) {
                            Button {
                                isShowTip.toggle()
                            } label: {
                                BrandLogoImage(
                                    brandCode: property.brand?.id ?? "",
                                    propertyCode: property.id,
                                    renderingMode: .template(AnyShapeStyle(.white))
                                )
                                .frame(width: 32, height: 32)
                                .frame(width: 48, height: 48)
                                .background {
                                    Circle()
                                        .fill(getBrandColor(for: property.brand?.id))
                                }
                                .padding(8)
                            }
                            .popover(isPresented: $isShowTip, arrowEdge: .bottom) {
                                tip(coordinate: coordinate)
                                    .presentationCompactAdaptation(.popover)
                            }
                        }
                    }
                )
                .overlay(alignment: .topLeading) {
                    SquareButton(icon: .system(type: .arrow_back), action: dismiss.callAsFunction)
                        .padding(.top, 20)
                        .padding(.horizontal, .spaceRole.appMargin)
                }
                .toolbarVisibility(.hidden, for: .navigationBar)
                .onAppear {
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.35) {
                        isShowTip.toggle()
                    }
                }
            }
        }
        
        @ViewBuilder
        func tip(coordinate: CLLocationCoordinate2D) -> some View {
            Button {
                isPresntOpenInMapsSheet.toggle()
            } label: {
                VStack(alignment: .leading, spacing: .space.medium) {
                    Group {
                        Text(property.name ?? "")
                            .textStyle(.bodyLarge)
                            .foregroundStyle(.theme.text.default)
                        if let fullAddress = property.contact?.address?.fullAddress() {
                            Text(fullAddress)
                                .textStyle(.bodyMedium)
                                .foregroundStyle(.theme.text.alternate)
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .multilineTextAlignment(.leading)
                    .fixedSize(horizontal: false, vertical: true)
                }
                .padding()
            }
            .openInMaps(
                isPresent: $isPresntOpenInMapsSheet,
                property: property
            )
        }
        
        private func getBrandColor(for brandCode: String?) -> Color {
            return brandCode.flatMap(Color.init(brandCode:)) ?? Color.HotelBrand.marriottHotels.category(.brandIcon)
        }
    }
}
