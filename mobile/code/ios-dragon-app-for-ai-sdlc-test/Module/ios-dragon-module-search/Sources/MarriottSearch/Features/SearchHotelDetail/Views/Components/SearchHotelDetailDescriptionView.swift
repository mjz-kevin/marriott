//
//  SearchHotelDetailDescriptionView.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/16.
//  

import SwiftUI
import Common
import CommonUI
import CommonData
import SwiftData

extension SearchHotelDetail {
    struct DescriptionView: View {
        @State private var isNeedTruncated = false
        @State private var isTruncated = true
        @State var headerMessage: String? = nil
        @State var description: String? = nil
        
        let lineLimit = 3
        let descriptions: [Property.Description]
        
        init(_ descriptions: [Property.Description]) {
            self.descriptions = descriptions
        }
        
        var body: some View {
            VStack(alignment: .leading, spacing: .space.large) {
                if let headerMessage = headerMessage {
                    Text(verbatim: headerMessage)
                        .textStyle(.subtitleExtraLarge)
                        .foregroundStyle(.theme.text.default)
                }
                if let description = description {
                    VStack(alignment: .leading, spacing: .space.large) {
                        TruncatedText(description, lineLimit: lineLimit, isNeedTruncated: $isNeedTruncated, isTruncated: isTruncated)
                            .textStyle(.bodyMedium)
                            .foregroundStyle(.theme.text.default)
                            .multilineTextAlignment(.leading)
                        
                        // Show More/Less Button
                        if isNeedTruncated { // Rough estimate to show button
                            TertiaryButton(
                                isTruncated ? .HotelDetail.descriptionShowMore : .HotelDetail.descriptionShowLess,
                                type: .rightIcon(
                                    icon: .system(
                                        type: isTruncated ? .arrow_down : .arrow_up
                                    )
                                )
                            ) {
                                withAnimation(.easeInOut(duration: 0.3)) {
                                    isTruncated.toggle()
                                }
                            }
                        }
                    }
                }
            }
//            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.vertical, .space.medium)
            .onChange(of: descriptions, initial: true) { oldValue, newValue in
                headerMessage = descriptions.first { $0.code == "headerMessage" }?.text
                description = descriptions.first { $0.code == "description" }?.text
            }
        }
    }
}

extension View {
    func hidden(by condition: Bool) -> some View {
        Group {
            if condition {
                self.hidden()
            } else {
                self
            }
        }
    }
}

