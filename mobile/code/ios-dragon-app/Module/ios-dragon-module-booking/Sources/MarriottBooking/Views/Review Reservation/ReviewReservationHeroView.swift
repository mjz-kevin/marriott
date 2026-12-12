//
//  ReviewReservationHeroView.swift
//  MarriottBooking
//
//  Created by Nobel on 2025/7/8.
//

import CommonData
import CommonUI
import SwiftUI

struct ReviewReservationHeroView: View {
    @Environment(BookingState.self) private var bookingState
    @Environment(\.safeAreaInsets) private var safeAreaInsets
    let backAction: () -> Void
    var isModifyReservation: Bool {
        bookingState.modifyReservationParams != nil
    }

    
    var body: some View {
        VStack(spacing: 0) {
            HStack(spacing: 0) {
                SquareButton(icon: .system(type: .arrow_back)) {
                    backAction()
                }
                Spacer()
            }
            .padding(.top, 20)
            .padding(.horizontal, .spaceRole.appMargin)
            VStack(spacing: .space.large) {
                Text(isModifyReservation ? .confirmModification: .reviewReservation)
                    .textStyle(.titleSmall)
                Text(bookingState.currentProperty?.name ?? "")
                    .textStyle(.subtitleMedium)
            }
            .foregroundStyle(.theme.text.defaultInverse)
            .padding(.top, .space.demiXLarge)
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.bottom, .space.xLarge)
            .padding(.bottom, .space.xLarge)
        }
        .padding(.top, safeAreaInsets.top)
        .frame(maxWidth: .infinity)
        .background {
            PropertyHeroImageView()
                .aspectRatio(contentMode: .fill)
                .ignoresSafeArea(edges: .top)
                .overlay {
                    Rectangle()
                        .fill(.black.opacity(0.45))
                        .ignoresSafeArea(edges: .top)
                }
        }
    }
}

#Preview {
    @Previewable @State var state = BookingState()

    ReviewReservationHeroView { }
        .previewLocale()
        .previewFontLoading()
        .environment(state)
}
