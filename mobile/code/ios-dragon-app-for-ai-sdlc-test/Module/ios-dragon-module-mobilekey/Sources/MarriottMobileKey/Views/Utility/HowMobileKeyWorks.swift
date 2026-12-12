//
//  HowMobileKeyWorks.swift
//  CommonUI
//
//  Created by John Suarez on 10/31/25.
//

import SwiftUI
import CommonUI

public struct HowMobileKeyWorks: View {
    @Environment(\.dismiss) var dismiss
    
    @State private var faqItems: [MobileKeyFaqItem] = [
        MobileKeyFaqItem(title: String(localized: .MobileKey.howKeyWorksFaqOptTitle), body: String(localized: .MobileKey.howKeyWorksFaqOptBody)),
        MobileKeyFaqItem(title: String(localized: .MobileKey.howKeyWorksFaqWhenTitle), body: String(localized: .MobileKey.howKeyWorksFaqWhenBody)),
        MobileKeyFaqItem(title: String(localized: .MobileKey.howKeyWorksFaqHowTitle), body: String(localized: .MobileKey.howKeyWorksFaqHowBody)),
        MobileKeyFaqItem(title: String(localized: .MobileKey.howKeyWorksFaqSecureTitle), body: String(localized: .MobileKey.howKeyWorksFaqSecureBody)),
        MobileKeyFaqItem(title: String(localized: .MobileKey.howKeyWorksFaqMorePersonTitle), body: String(localized: .MobileKey.howKeyWorksFaqMorePersonBody)),
        MobileKeyFaqItem(title: String(localized: .MobileKey.howKeyWorksFaqDeadPhoneTitle), body: String(localized: .MobileKey.howKeyWorksFaqDeadPhoneBody))
    ]
            
    @ViewBuilder
    var bluetooth: some View {
        HStack(alignment: .top, spacing: .space.large) {
            // Icon
            Image.icon(.system(type: .bluetooth), size: .medium, color: .default)
            // Text VStack
            VStack(alignment: .leading, spacing: .space.medium) {
                Text(.MobileKey.howKeyWorksBluetoothTitle)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)
                    .padding(.top, .space.small)
                Text(.MobileKey.howKeyWorksBluetoothDesc)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
    }
    
    @ViewBuilder
    var passcode: some View {
        HStack(alignment: .top, spacing: .space.large) {
            // Icon
            Image.icon(.hospitality(type: .fingerprint), size: .medium, color: .default)
            // Text VStack
            VStack(alignment: .leading, spacing: .space.medium) {
                Text(.MobileKey.howKeyWorksPasscodeTitle)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)
                    .padding(.top, .space.small)
                Text(.MobileKey.howKeyWorksPasscodeDesc)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
    }
    
    @ViewBuilder
    var unlock: some View {
        HStack(alignment: .top, spacing: .space.large) {
            // Icon
            Image.icon(.hospitality(type: .keyless_entry), size: .medium, color: .default)
            // Text VStack
            VStack(alignment: .leading, spacing: .space.medium) {
                Text(.MobileKey.howKeyWorksUnlockTitle)
                    .textStyle(.subtitleSmall)
                    .foregroundStyle(.theme.text.default)
                    .padding(.top, .space.small)
                Text(.MobileKey.howKeyWorksUnlockDesc)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
    }
    
    @ViewBuilder
    var quickGuide: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            bluetooth
            HorizontalDivider()
            passcode
            HorizontalDivider()
            unlock
        }
    }
    
    struct FaqItemView: View {
        @Binding var faqItem: MobileKeyFaqItem

        private let maxContentHeight: CGFloat = 1000

        var body: some View {
            VStack(alignment: .leading) {
                Button(action: {
                    withAnimation {
                        faqItem.isExpanded.toggle()
                    }
                }) {
                    HStack {
                        Text(faqItem.title)
                            .textStyle(.subtitleLarge)
                            .padding(.trailing, .space.large)
                        Spacer()
                        Image.icon(
                            .system(
                                type: faqItem.isExpanded
                                ? .minus : .plus
                            ),
                            size: .medium,
                            color: .action
                        )
                    }
                }
                .buttonStyle(.plain)

                Text(faqItem.body)
                    .textStyle(.bodySmall)
                    .fixedSize(horizontal: false, vertical: true)
                    .frame(maxHeight: faqItem.isExpanded ? maxContentHeight : 0)
                    .opacity(faqItem.isExpanded ? 1 : 0)
                    .clipped()
            }
        }
    }
    
    @ViewBuilder
    var faq: some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            Text(.MobileKey.howKeyWorksFaqTitle)
                .textStyle(.subtitleLarge)
                .foregroundStyle(.theme.text.default)
            Text(.MobileKey.howKeyWorksFaqSubtitle)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
                        
            ForEach(Array($faqItems.enumerated()), id: \.element.id) {
                index,
                $faqItem in
                FaqItemView(faqItem: $faqItem)
                if index != faqItems.count - 1 {
                    HorizontalDivider()
                }
            }
            .padding(.top, .space.large)
        }
        .padding(.top, .space.medium)
    }
    
    public var body: some View {
        VStack(alignment: .leading, spacing: .space.demiXLarge) {
            // Intro
            Text(.MobileKey.howKeyWorksSubtitle)
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.default)
            // Image/Gif
            HStack {
                EmptyView()
            }
            .frame(height: 190)
            .frame(maxWidth: .infinity)
            .background(.theme.border.default)
            // Quick Guide
            Text(.MobileKey.howKeyWorksQuickGuide)
                .textStyle(.subtitleLarge)
                .foregroundStyle(.theme.text.default)
                .frame(maxWidth: .infinity, alignment: .leading)
            quickGuide
            faq            
        }
        .padding([.horizontal, .bottom], .spaceRole.appMargin)
        .scaffold(largeTitle: String(localized: .MobileKey.howKeyWorksTitle))
        .background(.theme.background.content)
    }
}

struct MobileKeyFaqItem: Identifiable {
    let id = UUID()
    let title: String
    let body: String
    var isExpanded: Bool = false
}


#Preview("Just View", traits: .english, .fixedLayout(width: 400, height: 400)) {
    HowMobileKeyWorks()
        .previewLocale()
}

#Preview("With Sheet", traits: .english) {
    @Previewable @State var showSheet: Bool = true
        
    NavigationStack {
        ZStack {
            Text("Dummy Text")
        }
        .sheet(isPresented: $showSheet) {
            HowMobileKeyWorks()
                    .presentationDragIndicator(.visible)
                        .presentationCornerRadius(36.0)
        }
    }
    
}


