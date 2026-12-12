//
//  PropertyHeroImageView.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/8/9.
//

import CommonUI
import SwiftUI

struct PropertyHeroImageView: View {
    @Environment(BookingState.self) private var bookingState
    
    var body: some View {
        AsyncImageView(
            marriottURL: bookingState.currentProperty?
                .imagesFrom(category: .hotelView)
                .first?
                .classicImageUrl
        )
    }
}
