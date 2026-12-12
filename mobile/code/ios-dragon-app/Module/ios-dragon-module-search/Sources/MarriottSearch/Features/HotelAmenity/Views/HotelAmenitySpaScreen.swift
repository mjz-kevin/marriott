//
//  SpaScreen.swift
//  MarriottShop
//
//  Created by Tao on 2025/8/19.
//

import SwiftUI
import CommonUI
import CommonData

extension HotelAmenity {
    struct SpaScreen: View {
        @Environment(SearchEnvironment.self) var shopEnvironment
        @Environment(\.openURL) var openURL
        @State var viewModel: ViewModel = ViewModel()
        
        let property: Property
        
        var body: some View {
            TrackableScrollView(title: .HotelDetail.spaCategory) {
                VStack(space: .spaceLarge) {
                    ForEach(Array(viewModel.sections.enumerated()), id: \.offset) { (_, section) in
                        sectionView(section)
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                }
                .padding(.vertical, with: .spaceLarge)
                .safeAreaPadding(.horizontal, .space.xLarge)
            }
            .ignoresSafeArea(edges: .bottom)
            .oneTimeTask {
                viewModel.spaItems = property.spa ?? []
            }
        }
        
        @ViewBuilder
        func sectionView(_ section: ViewModel.Section) -> some View {
            VStack(alignment: .leading) {
                Text(section.title)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                ForEach(section.cells) { cell in
                    AmenityCard(
                        title: cell.title,
                        subtitle: cell.subtitle,
                        items: cell.items,
                        extraContent: {
                            extraContentView(cell)
                        }
                    )
                }
            }
        }
        
        @ViewBuilder
        func extraContentView(_ cell: ViewModel.Section.Cell) -> some View {
            VStack(spacing: 0) {
                if !cell.tels.isEmpty {
                    Menu {
                        ForEach(Array(cell.tels.enumerated()), id: \.offset) { (_, tel) in
                            if let url = URL(string: "tel://" + tel) {
                                Button(tel) {
                                    openURL(url)
                                }
                            }
                        }
                    } label: {
                        TitleLinkView(
                            icon: .system(type: .phone),
                            text: .HotelAmenity.callSpa,
                            number: cell.tels.count
                        )
                    }
                }
                
                if let url = cell.website.flatMap(URL.init(string:)) {
                    Button(
                        action: { openURL(url) },
                        label: {
                            TitleLinkView(
                                icon: .hospitality(type: .globe),
                                text: .HotelDetail.visitWebsite,
                                number: nil
                            )
                            .environment(\.isTitleLinkViewShowingIndicator, true)
                        }
                    )
                }
                
                if let url = cell.bookURL.flatMap(URL.init(string:)) {
                    Button(
                        action: { openURL(url) },
                        label: {
                            TitleLinkView(
                                icon: .hospitality(type: .spa),
                                text: .HotelAmenity.makeAReservation,
                                number: nil
                            )
                            .environment(\.isTitleLinkViewShowingIndicator, true)
                        }
                    )
                }
            }
        }
    }
}

extension HotelAmenity.SpaScreen {
    @MainActor
    @Observable
    class ViewModel {
        struct Section {
            struct Cell: Identifiable {
                typealias Content = (name: LocalizedStringResource, content: String)
                 
                let id: UUID = UUID()
                
                let title: LocalizedStringResource
                let subtitle: LocalizedStringResource?
                let items: [Content]
                let tels: [String]
                let website: String?
                let bookURL: String?
            }
            
            let title: LocalizedStringResource
            let cells: [Cell]
        }
        
        @ObservationIgnored
        var spaItems: [Property.Spa] = [] {
            didSet {
                self.sections = sections(spaItems)
            }
        }
        
        var sections: [Section] = []
        
        func sections(_ fitnessItems: [Property.Spa]) -> [Section] {
            let fitnessItemsOnProperty = fitnessItems.filter { $0.onProperty ?? false }
            let fitnessItemsNearby = fitnessItems.filter { !($0.onProperty ?? false) }
            
            let atThisHotelSection: Section? = {
                guard !fitnessItemsOnProperty.isEmpty else { return nil }
                
                return Section(
                    title: .HotelDetail.atThisHotel,
                    cells: fitnessItemsOnProperty.map(self.spaCell(_:))
                )
            }()
            
            let nearbySection: Section? = {
                guard !fitnessItemsNearby.isEmpty else { return nil }
                return Section(
                    title: .HotelDetail.nearby,
                    cells: fitnessItemsNearby.map(self.spaCell(_:))
                )
            }()
            
            return [Section?](arrayLiteral: atThisHotelSection, nearbySection).compactMap(\.self)
        }
        
        func spaCell(_ item: Property.Spa) -> Section.Cell {
            let hours = item.operationHours
            
            let items = [(LocalizedStringResource, String?)](
                arrayLiteral:
                    (.HotelAmenity.treatmentsAndAmenities, item.spaServices.joined(separator: "\n")),
                    (.HotelAmenity.hours, hours)
            ).compactMap { (name, optionalContent) in
                optionalContent.map { content in
                    (name, content)
                }
            }
            
            var subtitle: LocalizedStringResource? {
                guard let distance = item.distance, let value = distance.value else {
                    return nil
                }
                return LocalizedStringResource(stringLiteral: "\(value) " + (distance.unit?.desc ?? ""))
            }

            return Section.Cell(
                title: LocalizedStringResource(stringLiteral: item.name),
                subtitle: subtitle,
                items: items,
                tels: item.contact?.phones ?? [],
                website: item.url,
                bookURL: item.bookNowURL
            )
        }
    }
}
