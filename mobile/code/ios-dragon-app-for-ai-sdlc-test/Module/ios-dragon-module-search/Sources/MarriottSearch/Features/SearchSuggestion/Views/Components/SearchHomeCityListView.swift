//
//  File.swift
//  MarriottSearch
//
//  Created by Tao on 2026/1/24.
//  

import Foundation
import CommonUI
import SwiftUI

extension SearchSuggestion {
    struct CityListView: View {
        @State private var citySections: [CitySection] = []
        let cities: [CitySuggestion]
        let onSelect: (CitySuggestion) -> Void
        
        var body: some View {
            LazyVStack(alignment: .leading, spacing: .space.large, pinnedViews: .sectionHeaders) {
                Text("全国城市查找")
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                
                ForEach(citySections) { section in
                    Section {
                        ForEach(section.cities, id: \.name) { city in
                            Button {
                                onSelect(city)
                            } label: {
                                Text(city.name)
                                    .textStyle(.subtitleSmall)
                                    .foregroundStyle(.theme.text.default)
                                    .frame(maxWidth: .infinity, alignment: .leading)
                                    .contentShape(Rectangle())
                            }
                            
                        }
                        Divider()
                    } header: {
                        VStack {
                            Text(section.id)
                                .textStyle(.overline)
                                .textCase(.uppercase)
                                .foregroundStyle(.theme.text.alternate)
                        }
                        .padding(.bottom, .space.small)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(.theme.background.content)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
            }
            .oneTimeTask {
                splitToSections()
            }
        }
        
        func splitToSections() {
            let dict = Dictionary(grouping: cities) { city -> String in
                let pinyin = PinyinConverter.toPinyin(city.name)
                guard let first = pinyin.first, first.isLetter else { return "#" }
                return String(first)
            }

             // 2. map into CitySection, sorted
            self.citySections = dict
                    .map { CitySection(id: $0.key, cities: $0.value.sorted { $0.name < $1.name }) }
                    .sorted { $0.id < $1.id }
        }
    }

    public struct PinyinConverter {
        /// Special pinyin mappings for city names to handle polyphonic characters correctly.
        private static let cityPinyinMap: [String: String] = [
            "长白山": "CHANGBAISHAN",
            "长春": "CHANGCHUN",
            "长沙": "CHANGSHA",
            "厦门": "XIAMEN",
            "乐清": "YUEQING"
        ]
        
        /// Transforms a Chinese string into uppercase pinyin (no tone marks).
        public static func toPinyin(_ hanzi: String) -> String {
            // Check if we have a special mapping for this city name
            if let mappedPinyin = cityPinyinMap[hanzi] {
                return mappedPinyin
            }
            
            // Fallback to CFStringTransform for other strings
            let mutable = NSMutableString(string: hanzi) as CFMutableString
            // 1) to Latin (with tone marks)
            CFStringTransform(mutable, nil, kCFStringTransformToLatin, false)
            // 2) strip diacritics (tone marks)
            CFStringTransform(mutable, nil, kCFStringTransformStripCombiningMarks, false)
            // 3) uppercase for consistent grouping
            return (mutable as String).uppercased()
        }
    }

}
