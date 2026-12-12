//
//  SwiftUIView.swift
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
    struct BasicInfoView: View {
        @Environment(\.colorTheme) var colorTheme
        
        let brandTier: BrandTier?
        let property: Property
        
        private var hasRating: Bool {
            (property.starRating ?? 0) > 0
        }
        
        private var separator: some View {
            VSeparator(color: dividerColor)
                .frame(height: 14)
        }
        
        var body: some View {
            VStack(alignment: .leading, spacing: .space.large) {
                // Hotel Name
                if let name = property.name {
                    Text(name)
                        .textStyle(.titleSmall)
                        .multilineTextAlignment(.leading)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
                
                // Info row: Rating • Luxury • Opening Date
                HStack(spacing: .space.medium) {
                    if hasRating, let starRating = property.starRating {
                        RatingInfoView(
                            rating: starRating,
                            tooltipMessage: .HotelDetail.ratingInfoMessage
                        )
                    }
                    
                    if let brandTier {
                        if hasRating {
                            separator
                        }
                        Text(brandTier.localizedName)
                    }
                    
                    if let infoDate = infoDateLabel {
                        if hasRating || brandTier != nil {
                            separator
                        }
                        Text(infoDate)
                    }
                }
                .textStyle(.labelExtraSmall)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        
        var dividerColor: Color {
            brandTier == .luxury ?
            colorTheme.uiElementsColor.dividerInverse.colorValue :
            colorTheme.uiElementsColor.separatorInverse.colorValue
        }
        
        private var infoDateLabel: String? {
            formattedRenovation ?? formattedOpeningDate
        }
        
        private var formattedRenovation: String? {
            guard let roomRenovation = property.roomRenovation,
                  let match = roomRenovation.firstMatch(of: /(\d{4})/) else {
                return nil
            }
            let year = String(match.1)
            return String(localized: .HotelDetail.renovatedInYear(year))
        }
        
        private var formattedOpeningDate: String? {
            guard let openingDate = property.openingDate else { return nil }
            // Extract year from date string like "2024-06-01" or "2024"
            
            let components = openingDate.split(separator: "-")
            
            guard !components.isEmpty else {
                return nil
            }
            
            let year = String(components[0])
            guard !year.isEmpty else {
                return nil
            }
            
            var month: String? = nil
            
            if components.count >= 2 {
                let monthString = String(components[1])
                if let monthInt = Int(monthString) {
                    month = "\(monthInt)"
                } else {
                    month = monthString
                }
            }
            
            return String(localized: .HotelDetail.openedInFormat(year, month: month))
        }
    }
}

extension LocalizedStringResource.HotelDetail {
    static func openedInFormat(_ year: String, month: String?) -> LocalizedStringResource {
        if let month {
            return self.openedInFormat(year, month)
        } else {
            return self.openedInYear(year)
        }
    }
}
