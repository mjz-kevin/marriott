//
//  AchievementItem.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/20/24.
//

import SwiftUI
import CommonUI

struct AchievementItem: View {
    var icon: Icon
    var title: Text
    
    var subtitleText: Text? = nil
//    var action: (() -> Void)? = nil
    var showNavIcon: Bool = false
    
    var body: some View {
        HStack {
            Image.icon(icon, size: .small)
                .accessibilityIdentifier("achievementImage")
            title
                .accessibilityIdentifier("achievementTitle")
            Spacer()
            if let subtitleText {
                subtitleText
                    .accessibilityIdentifier("achievementSubtitle")
                if showNavIcon {
                    Image(systemName: "chevron.right")
                }
            }
        }
        .padding(with: .spaceLarge)
        .background {
            Color.black.opacity(0.2)
        }
    }
}
