//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 12/27/24.
//

import SwiftUI
import CommonUI

struct TripsSegmentedControlView: View {
    @Environment(DataStore.self) private var dataStore: DataStore
    @Environment(\.colorTheme) var theme
    
    @Binding var selectedSegment: TripCategory
    
    var body: some View {
        HStack(alignment: .top, spacing: .space.demiXLarge) {
            TripsSegmentSectionView(segment: .current, selectedSegment: $selectedSegment)
                .accessibilityIdentifier("currentSegment")
            TripsSegmentSectionView(segment: .past, selectedSegment: $selectedSegment)
                .accessibilityIdentifier("pastSegment")
            TripsSegmentSectionView(segment: .cancelled, selectedSegment: $selectedSegment)
                .accessibilityIdentifier("canceledSegment")
        }
    }
}

struct TripsSegmentSectionView: View {
    
    let segment: TripCategory
    @Binding var selectedSegment: TripCategory
    
    var titleColor: ThemeStyle {
        if selectedSegment == segment {
            return .theme.text.default
        } else {
            return .theme.text.alternate
        }
    }
    
    var body: some View {
        ZStack(alignment: .top) {
            Text(segment.localized)
                .textStyle(.subtitleMedium)
                .foregroundStyle(titleColor)
        }
        .frame(height: 50)
        .overlay(alignment: .bottom) {
            if segment == selectedSegment {
                Rectangle()
                    .fill(.theme.icon.decorative)
                    .frame(height: 3)
                    .clipShape(
                        .rect (
                            topLeadingRadius: 100,
                            bottomLeadingRadius: 0,
                            bottomTrailingRadius: 0,
                            topTrailingRadius: 100
                        )
                    )
                    .accessibilityIdentifier("selectedSegment")
//                    .transition(.slide)
            }
        }
        .accessibilityElement(children: .contain)
        .onTapGesture {
//            withAnimation {
                selectedSegment = segment
//            }
        }
    }
}

#Preview {
    @Previewable @State var selectedSegment: TripCategory = .current
    
    TripsSegmentedControlView(selectedSegment: $selectedSegment)
        .previewFontLoading()
        .environment(DataStore.mockStore())
}
