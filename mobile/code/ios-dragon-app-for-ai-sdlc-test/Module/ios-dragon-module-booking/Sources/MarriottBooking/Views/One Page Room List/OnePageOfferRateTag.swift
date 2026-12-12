//
//  OnePageOfferRateTag.swift
//  MarriottBooking
//

import CommonUI
import SwiftUI

struct OnePageOfferRateTag: View {
    @Environment(\.colorTheme) private var colorTheme

    var body: some View {
        HStack(spacing: .space.small) {
            Image.icon(.hospitality(type: .tag), size: .extraSmall)
            Text(.offerRate)
                .textStyle(.labelExtraSmall)
        }
        .foregroundStyle(.theme.text.attention)
        .padding(.horizontal, .space.medium)
        .padding(.vertical, .space.small)
        .background {
            RoundedRectangle(cornerRadius: .borderRadius.xSmall)
                .fill(colorTheme.iconColor.iconActionAlt.colorValue.opacity(from: .opacity10))
        }
    }
}

#Preview {
    OnePageOfferRateTag()
        .padding()
        .previewLocale()
        .previewFontLoading()
}
