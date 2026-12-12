//
//  SwiftUIView.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/20.
//

import SwiftUI
import SwiftData
import CommonData

extension SearchResults.MapView {
    struct CardStack: View {
        @Environment(SearchResults.ViewModel.self) var viewModel
        @State var stackHeight: Double = 200.0
        
        var body: some View {
            if let displayItems = viewModel.displayItems {
                @Bindable var viewModel = viewModel
                GeometryReader { proxy in
                    ScrollView(.horizontal, showsIndicators: false) {
                        LazyHStack(spacing: .space.large) {
                            ForEach(displayItems) { item in
                                Card(item: item)
                                    .frame(width: proxy.size.width - (.space.xLarge * 2))
                                    .fixedSize()
                                    .onGeometryChange(for: Double.self) { proxy in
                                        proxy.size.height
                                    } action: { newValue in
                                        stackHeight = max(newValue, stackHeight)
                                    }
                                    .id(item.propertyId)
                            }
                        }
                        .scrollTargetLayout()
                    }
                    .scrollPosition(id: $viewModel.selectedPropertyId)
                    .animation(.smooth, value: viewModel.selectedPropertyId)
                    .scrollClipDisabled()
                    .scrollTargetBehavior(.viewAligned)
                    .safeAreaPadding(.horizontal, .space.xLarge)
                }
                .frame(height: stackHeight)
                .safeAreaPadding(.vertical, .space.large)
            }
        }
    }
}
