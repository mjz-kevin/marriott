//
//  BookingListDrawer.swift
//  MarriottBooking
//
//  Created by mai092 on 2025/7/8.
//

import SwiftUI
import CommonUI

struct BookingListDrawer<Content: View>: View {
    let title: String
    let content: Content
    @State private var isExpanded: Bool

    init(title: String, isExpanded: Bool = false, @ViewBuilder content: () -> Content) {
        self.title = title
        self.content = content()
        self._isExpanded = State(initialValue: isExpanded)
    }

    var body: some View {
        VStack(spacing: 10) {
            HStack {
                Text(title)
                    .textStyle(.subtitleLarge)
                Spacer()
                Image(icon: .system(type: isExpanded ? .minus : .plus))
                    .rotationEffect(.degrees(isExpanded ? 180 : 0))
                    .animation(.easeInOut(duration: 0.3), value: isExpanded)
            }
            .onTapGesture {
                withAnimation(.easeInOut(duration: 0.3)) {
                    isExpanded.toggle()
                }
            }

            VStack(spacing: 0) {
                content
            }
            .frame(maxHeight: isExpanded ? .infinity : 0)
            .clipped()
            .opacity(isExpanded ? 1 : 0)
            .animation(.easeInOut(duration: 0.3), value: isExpanded)
        }
    }
}

struct BookingListDrawerSection: View {
    let title: String
    let items: [String]
    @State private var isExpanded: Bool

    init(title: String, items: [String], isExpanded: Bool = false) {
        self.title = title
        self.items = items
        self._isExpanded = State(initialValue: isExpanded)
    }

    var body: some View {
        BookingListDrawer(title: title, isExpanded: isExpanded) {
            VStack(alignment: .leading, spacing: 8) {
                ForEach(items, id: \.self) { item in
                    HStack(alignment: .top, spacing: 8) {
                        Text("•")
                        Text(item)
                        Spacer()
                    }
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.default)
                }
            }
        }
    }
}

#Preview {
    ScrollView {
        VStack(spacing: 16) {
            BookingListDrawerSection(
                title: "Room Overview",
                items: ["List Item", "List Item", "List Item", "List Item"],
                isExpanded: true
            )

            BookingListDrawerSection(
                title: "Bed and Bedding",
                items: ["King Size Bed", "Premium Linens", "Extra Pillows", "Blankets"]
            )
        }
        .padding()
    }
    .background(Color(.systemGroupedBackground))
    .previewLocale()
    .previewFontLoading()
}
