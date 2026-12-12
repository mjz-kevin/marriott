//
//  OnePageRoomCollapseIcon.swift
//  MarriottBooking
//

import CommonUI
import SwiftUI

struct OnePageRoomCollapseIcon: View {
    @Environment(\.colorTheme) private var theme

    let isExpanded: Bool

    var body: some View {
        Image.icon(.system(type: .arrow_down), size: .small)
          .foregroundStyle(.theme.icon.default)
          .rotationEffect(.degrees(isExpanded ? 180 : 0))
          .frame(width: 32, height: 32)
          .overlay {
              Circle()
                  .strokeBorder(
                      theme.iconColor.iconDefault.colorValue,
                      lineWidth: BorderStyleModifier.BorderWidth.borderWidthThin.width
                  )
          }
          .accessibilityAddTraits(.isImage)
          .accessibilityLabel(
              Text(isExpanded
                   ? LocalizedStringResource.hideRates
                   : LocalizedStringResource.showRates)
          )
          .accessibilityHint(
            Text(
                isExpanded ?
                 LocalizedStringResource.hideRates
                : LocalizedStringResource.showRates
            )
          )
    }
}
