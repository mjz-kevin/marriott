//
//  HotelNotificationsSection.swift
//  MarriottShop
//
//  Created by John Suarez on 9/18/25.
//

import CommonData
import CommonUI
import SwiftUI

extension SearchHotelDetail {
    struct NotificationView: View {
        let message: String
        
        public init(message: String) {
            self.message = message
        }

        var body: some View {
            VStack(alignment: .leading, spacing: .space.small) {
                Text(.HotelDetail.notificationsSectionTitle)
                    .textStyle(.subtitleLarge)
                Text(message)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
    }
}
