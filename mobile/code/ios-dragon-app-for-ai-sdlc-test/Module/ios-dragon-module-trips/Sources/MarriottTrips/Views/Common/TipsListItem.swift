//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Nobel on 2025/4/28.
//

import SwiftUI
import CommonUI

public struct TripsListItem<TitleContent: View, SubtitleContent: View, LeadingContent: View, TrailingContent: View, FooterContent: View>: View {
    
    public var titleContent: TitleContent
    public var subtitleContent: SubtitleContent
    public var leadingContent: LeadingContent
    public var trailingContent: TrailingContent
    public var footerContent: FooterContent
    
    init(
        @ViewBuilder titleContent: () -> TitleContent = { EmptyView() },
        @ViewBuilder subtitleContent: () -> SubtitleContent = { EmptyView() },
        @ViewBuilder leadingContent: () -> LeadingContent = { EmptyView() },
        @ViewBuilder trailingContent: () -> TrailingContent = { EmptyView() },
        @ViewBuilder footerContent: () -> FooterContent = { EmptyView() },
    ) {
        self.titleContent = titleContent()
        self.subtitleContent = subtitleContent()
        self.leadingContent = leadingContent()
        self.trailingContent = trailingContent()
        self.footerContent = footerContent()
    }
    
    public var body: some View {
        HStack(alignment: .top, spacing: .space.large) {
            leadingContent
            VStack(alignment: .leading, spacing: .space.medium) {
                VStack(alignment: .leading, spacing: .space.small) {
                    titleContent
                    subtitleContent
                }
                footerContent
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            trailingContent
        }
    }
}

#Preview(traits: .sizeThatFitsLayout) {
    VStack(spacing: 16) {
        TripsListItem {
            Text("Title")
                .font(.headline)
        } subtitleContent: {
            Text("Subtitle")
                .font(.subheadline)
                .foregroundStyle(.secondary)
        } leadingContent: {
            Image(systemName: "folder")
        } trailingContent: {
            Text("Label")
                .font(.callout)
                .foregroundStyle(.secondary)
        } footerContent: {
            Text("Footer")
                .font(.footnote)
                .foregroundStyle(.secondary)
        }
    }
    .padding(16)
}
