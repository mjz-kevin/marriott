//
//  WhereMobileKeyWorks.swift
//  CommonUI
//
//  Created by John Suarez on 10/31/25.
//
import SwiftUI
import CommonUI

public struct WhereMobileKeyWorks: View {
    @Environment(\.dismiss) var dismiss
            
    let workingLocations: [String]
    @Binding var sheetContentHeight: CGFloat

    public init(workingLocations: [String], sheetContentHeight: Binding<CGFloat>) {
        self.workingLocations = workingLocations
        self._sheetContentHeight = sheetContentHeight
    }
    
    public var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(spacing: 0) {
                Spacer()
                Button(action: {
                    dismiss()
                }, label: {
                    Image.icon(.system(type: .clear))
                        .foregroundStyle(.theme.icon.default)
                })
            }
            .padding(.top, .space.demiXLarge)
            
            Text(.MobileKey.whereKeyWorksTitle)
                .textStyle(.titleSmall)
                .padding(.top, .space.demiXLarge)
                .padding(.trailing, .space.xLarge)
                .accessibilityIdentifier("whereKeyWorksTitle")
                                    
            Text(.MobileKey.whereKeyWorksDescription)
                .textStyle(.subtitleMedium)
                .padding(.vertical, .space.large)
                .accessibilityIdentifier("whereKeyWorksDescription")
            
            ForEach(Array(workingLocations.enumerated()), id: \.offset) { index, location in
                Text("\(index + 1). \(location)")
                    .textStyle(.subtitleMedium)
                    .padding(.top, .space.medium)
                    .accessibilityIdentifier(String("keyLocation_\(index + 1)"))
            }
        }
        .fixedSize(horizontal: false, vertical: true)
        .padding(.horizontal, .spaceRole.appMargin)
        .background(.theme.background.content)
        .background {
            GeometryReader { proxy in
                Color.white
                    .task {
                        sheetContentHeight = proxy.size.height
                    }
            }
            
        }
    }
}


#Preview("Just View", traits: .english, .fixedLayout(width: 400, height: 400)) {
    WhereMobileKeyWorks(workingLocations: ["Room Door", "Poo] Door", "Business Room Door", "Elevator", "Garage Gate"], sheetContentHeight: .constant(200))
        .previewLocale()
}

#Preview("With Sheet", traits: .english) {
    @Previewable @State var showSheet: Bool = true
    @Previewable @State var sheetContentHeight: CGFloat = 0.0
        
    NavigationStack {
        ZStack {
            Text("Dummy Text")
        }
        .sheet(isPresented: $showSheet) {
            WhereMobileKeyWorks(workingLocations: ["Room Door", "Poo] Door", "Business Room Door", "Elevator", "Garage Gate"], sheetContentHeight: $sheetContentHeight)             .presentationDetents([.height(sheetContentHeight + 50.0)])
                    .presentationDragIndicator(.visible)
                    .presentationCornerRadius(36.0)
        }
    }
    
}

