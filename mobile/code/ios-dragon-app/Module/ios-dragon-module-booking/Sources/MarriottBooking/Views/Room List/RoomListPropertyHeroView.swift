//
//  LegacyRLMHomePropertyHeroView.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/6/24.
//

import SwiftUI
import CommonData
import CommonUI

struct RoomListPropertyHeroView: View {
    @Environment(DataStore.self) var dataStore
    @Environment(BookingState.self) var state
    
    @Environment(\.colorTheme) var theme
    @Environment(\.safeAreaInsets) var safeAreaInsets
    @Environment(\.navControl) var navigation
    @Environment(\.dismiss) var dismiss
    
    var body: some View {
        GeometryReader { proxy in
            hotelImage
                .frame(width: proxy.size.width, height: proxy.size.height)
                .ignoresSafeArea(edges: .top)
                .overlay(alignment: .top) {
                    VStack(alignment: .center) {
                        brandLogoView
                        Spacer()
                        VStack(spacing: .space.large) {
                            hotelName
                            detailsButton
                        }
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .padding(.top, safeAreaInsets.top)
                    .padding(.bottom, 56)
                }
                .overlay(alignment: .topLeading) {
                    SquareButton(icon: .system(type: .arrow_back)) {
                        popOrDismiss(
                            dataStore: dataStore,
                            state: state,
                            navigation: navigation,
                            dismiss: dismiss
                        )
                    }
                    .padding(.top, safeAreaInsets.top + 20)
                    .padding(.leading, .spaceRole.appMargin)
                }
        }
        .aspectRatio(25/16, contentMode: .fit)
    }
    
    private var hotelImage: some View {
        PropertyHeroImageView()
            .blur(radius: 25)
            .overlay {
                theme.gradientOverlay.gradientDefault
            }
            .clipped()
    }
    
    private var brandLogoView: some View {
        Group {
            if let brandCode = state.currentProperty?.brandCode {
                BrandLogoImage(brandCode: brandCode, renderingMode: .template(AnyShapeStyle(.white)))
                    .frame(width: 116, height: 80)
            }
        }
        .frame(maxWidth: .infinity)
    }
    
    private var hotelName: some View {
        Text(state.currentProperty?.name ?? "")
            .textStyle(.labelSmall)
            .foregroundStyle(.theme.text.defaultInverse)
            .multilineTextAlignment(.center)
            .fixedSize(horizontal: false, vertical: true)
            .frame(maxWidth: .infinity)
            .padding(.horizontal, .spaceRole.appMargin)
    }
    
    private var detailsButton: some View {
        TertiaryButton(
            .propertyDetails,
            type: .rightIcon(icon: .system(type: .arrow_right)),
            verticalPadding: 0
        ) {
            if let property = state.currentProperty {
                navigation.push(Destination.hotelDetail(propertyData: property))
            }
        }
        .foregroundStyle(.theme.text.defaultInverse)
        .trackInteractionAnalytics(for: .onTap) {
            BookingAnalytics.RoomList.hotelDetailsCTA
        }
    }
}

#Preview {
    @Previewable @State var state = BookingState()
    @Previewable @State var dataStore = DataStore.mockStore()
    
    RoomListPropertyHeroView()
        .previewLocale()
        .previewFontLoading()
        .environment(dataStore)
        .environment(state)
}
