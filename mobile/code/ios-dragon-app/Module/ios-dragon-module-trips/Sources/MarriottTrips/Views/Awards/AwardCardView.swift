//
//  AwardCardView.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//

import SwiftUI
import CommonUI
import CommonData

struct AwardCardView: View {
    let award: AwardOption
    let isSelected: Bool
    let onToggle: () -> Void
    
    private var roomDisplayText: String {
        var parts: [String] = []
        if let name = award.name {
            parts.append(name)
        }
        if let description = award.description {
            parts.append(description)
        }
        return parts.joined(separator: ", ")
    }
    
    var body: some View {
        VStack(spacing: 0) {
            // Room Image
            if let imageSource = award.images.first {
                AsyncImageView(
                    source: imageSource,
                    loading: {
                        imagePlaceholder
                    },
                    failure: { _ in
                        imagePlaceholder
                    }
                )
                .frame(height: 200)
                .clipped()
            } else {
                imagePlaceholder
                    .frame(height: 200)
            }
            
            // Content Section
            HStack(spacing: .space.medium) {
                // Checkbox
                Button(action: onToggle) {
                    Image(systemName: isSelected ? "checkmark.square.fill" : "square")
                        .foregroundStyle(isSelected ? .theme.icon.action : .theme.icon.default)
                        .font(.title3)
                }
                
                // Room Details
                VStack(alignment: .leading, spacing: .space.small) {
                    // Combine name and description like in Figma design
                    Text(roomDisplayText)
                        .textStyle(.subtitleSmall)
                        .foregroundStyle(.theme.text.default)
                        .lineLimit(2)
                }
                
                Spacer()
                
                // Chevron
                Image(systemName: "chevron.right")
                    .foregroundStyle(.theme.icon.alternate)
                    .font(.caption)
            }
            .padding(.space.large)
        }
        .background(.theme.background.card)
        .clipShape(RoundedRectangle(cornerRadius: .borderRadius.medium))
        .shadow(type: .shadow04)
        .onTapGesture {
            onToggle()
        }
    }
    
    var imagePlaceholder: some View {
        ZStack {
            LinearGradient(
                colors: [
                    Color.gray.opacity(0.1),
                    Color.gray.opacity(0.2)
                ],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            
            VStack(spacing: .space.small) {
                Image(systemName: "bed.double.fill")
                    .font(.largeTitle)
                    .foregroundStyle(.theme.icon.alternate)
                
                Text("Room Image")
                    .textStyle(.bodyExtraSmall)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
    }
}

// MARK: - Preview

#Preview("Room Option") {
    AwardCardView(
        award: AwardOption(
            id: "1",
            name: "Executive Suite",
            description: "1 King, City View, High Floor",
            categoryCode: nil,
            roomTypeCode: "SUITE",
            images: []
        ),
        isSelected: false,
        onToggle: {}
    )
    .padding()
    .background(.theme.background.base)
}

#Preview("Selected Room") {
    AwardCardView(
        award: AwardOption(
            id: "2",
            name: "Executive Suite",
            description: "1 King, City View, High Floor",
            categoryCode: nil,
            roomTypeCode: "SUITE",
            images: []
        ),
        isSelected: true,
        onToggle: {}
    )
    .padding()
    .background(.theme.background.base)
}

#Preview("Room with Image") {
    AwardCardView(
        award: AwardOption(
            id: "3",
            name: "Presidential Suite",
            description: "2 Bedrooms, Ocean View",
            categoryCode: nil,
            roomTypeCode: "PRES",
            images: [
                MarriottImageSource(
                    defaultUrl: URL(string: "/content/dam/marriott-hotels/hotel-images/room.jpg")
                )
            ]
        ),
        isSelected: false,
        onToggle: {}
    )
    .padding()
    .background(.theme.background.base)
}
