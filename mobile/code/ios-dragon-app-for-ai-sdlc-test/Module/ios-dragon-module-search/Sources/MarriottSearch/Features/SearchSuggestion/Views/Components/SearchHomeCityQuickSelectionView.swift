//
//  File 2.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/24.
//  

import Foundation
import SwiftUI
import CommonUI
import UXL

extension SearchSuggestion {
    struct TopCityView: View {
        var city: CitySuggestion
        
        var body: some View {
            Image("City/" + city.media!, bundle: .module)
                    .resizable()
                    .aspectRatio(contentMode: .fill)
                    .frame(minWidth: 0, maxWidth: .infinity)
                    .frame(height: 120)
                    .clipped()
                    .overlay {
                        LinearGradient(colors: [.black.opacity(0.5), .clear], startPoint: .bottom, endPoint: .top)
                    }
                    .overlay(alignment: .bottomLeading) {
                        Text(city.name)
                            .textStyle(.subtitleMedium)
                            .foregroundStyle(.theme.text.defaultInverse)
                            .padding(12.0)
                    }
                    .cornerRadius(10.0)
                    .shadow(type: .shadow04)
        }
    }

    struct CityQuickSelectionView: View {
        @Environment(\.analytics) var tracker
        
        @Binding var selection: CitySuggestion?
        
        var topCityColumnCount: Int { topCities.count == 3 ? 3 : 2 }
        var topCityColumns: [GridItem] { Array(repeating: GridItem(), count: topCityColumnCount) }
        let quickCityColumns = Array(repeating: GridItem(), count: 4)
        
        let topCities: [CitySuggestion]
        let quickMenuCities: [CitySuggestion]
        
        var body: some View {
            VStack(alignment: .leading, spacing: .space.large) {
                Text("热门目的地") // Header
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                
                VStack(alignment: .leading, spacing: .space.medium) {
                    LazyVGrid(columns: topCityColumns, alignment: .leading) {
                        ForEach(topCities, id: \.name) { topCity in
                            Button {
                                selection = topCity
                                tracker.track(event: SearchAnalytics.SearchSuggestion.topCitiesOptionSelected)
                            } label: {
                                TopCityView(city: topCity)
                            }
                        }
                    }
                    
                    LazyVGrid(columns: quickCityColumns, alignment: .leading, spacing: .space.medium) {
                        ForEach(quickMenuCities, id: \.name) { quickCity in
                            Button {
                                selection = quickCity
                                tracker.track(event: SearchAnalytics.SearchSuggestion.cityListOptionSelected)
                            } label: {
                                Text(quickCity.name)
                            }
                            .buttonStyle(.quickCity)
                            .foregroundStyle(.theme.text.default)
                        }
                    }
                }
            }
        }
    }
}

struct QuickActionButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .textStyle(.buttonSmall)
            .padding(.vertical, .space.medium)
            .frame(maxWidth: .infinity)
            .background(.theme.background.actionTertiary)
            .cornerRadius(.space.small)
            .opacity(configuration.isPressed ? 0.4 : 1.0)
    }
}

extension ButtonStyle where Self == QuickActionButtonStyle {
    static var quickCity: Self { .init() }
}
