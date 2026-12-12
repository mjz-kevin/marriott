//
//  SpecialRateAvailabilityTag.swift
//  MarriottBooking
//

import CommonUI
import SwiftUI

struct SpecialRateAvailabilityTag: View {
    @Environment(\.colorTheme) private var colorTheme

    let banner: SpecialRateAvailabilityBanner

    var body: some View {
        Text(banner.localizedText)
            .textStyle(.labelExtraSmall)
            .foregroundStyle(.theme.icon.alternate)
            .lineLimit(1)
            .truncationMode(.tail)
            .padding(.horizontal, .space.medium)
            .padding(.vertical, .space.small)
            .background {
                RoundedRectangle(cornerRadius: .borderRadius.xSmall)
                    .fill(colorTheme.iconColor.iconAlt.colorValue.opacity(from: .opacity10))
            }
    }
}

#Preview("Short — with separator") {
    HStack(alignment: .center, spacing: .space.small) {
        OnePageOfferRateTag()
            .fixedSize()
        SpecialRateAvailabilityTag(banner: .multiple(count: 3))
            .fixedSize()
        HorizontalDivider()
    }
    .padding()
    .previewLocale()
    .previewFontLoading()
}

#Preview("Long — truncated, no separator") {
    ViewThatFits(in: .horizontal) {
        HStack(alignment: .center, spacing: .space.small) {
            OnePageOfferRateTag()
                .fixedSize()
            SpecialRateAvailabilityTag(
                banner: .single(displayName: "名字特别长的特别房价名字特别长的特别房价名字特别长")
            )
            .fixedSize()
            HorizontalDivider()
        }
        HStack(alignment: .center, spacing: .space.small) {
            OnePageOfferRateTag()
                .fixedSize()
            SpecialRateAvailabilityTag(
                banner: .single(displayName: "名字特别长的特别房价名字特别长的特别房价名字特别长")
            )
            .frame(minWidth: 0, maxWidth: .infinity, alignment: .leading)
        }
    }
    .frame(width: 320)
    .padding()
    .previewLocale()
    .previewFontLoading()
}
