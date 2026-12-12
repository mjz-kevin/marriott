//
//  FitnessScreen.swift
//  MarriottShop
//
//  Created by Tao on 2025/8/18.
//

import SwiftUI
import CommonUI
import CommonData

extension HotelAmenity {
    struct FitnessScreen: View {
        @Environment(SearchEnvironment.self) var searchEnvironment
        @Environment(\.openURL) var openURL
        @State var viewModel: ViewModel = ViewModel()
        @State var isLoading: Bool = true
        
        let property: Property
        
        var body: some View {
            TrackableScrollView(title: .HotelDetail.fitnessCategory) {
                VStack(space: .spaceLarge) {
                    ForEach(Array(viewModel.sections.enumerated()), id: \.offset) { (_, section) in
                        sectionView(section)
                            .frame(maxWidth: .infinity, alignment: .leading)
                    }
                }
                .padding(.vertical, with: .spaceLarge)
                .safeAreaPadding(.horizontal, .space.xLarge)
            }
            .overlay {
                if isLoading {
                    ProgressView()
                        .progressViewStyle(.circular)
                }
            }
            .ignoresSafeArea(edges: .bottom)
            .oneTimeTask {
                viewModel.update(
                    fitnessItems: property.fitness ?? [],
                    swimingItems: property.swimming ?? []
                )
                isLoading = false
            }
        }
        
        @ViewBuilder
        func sectionView(_ section: ViewModel.Section) -> some View {
            VStack(alignment: .leading) {
                Text(section.title)
                    .textStyle(.overline)
                    .foregroundStyle(.theme.text.alternate)
                ForEach(section.cells) { cell in
                    FitnessCard(
                        title: cell.title,
                        subtitle: cell.subtitle,
                        items: cell.items,
                        extraContent: {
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
                                            text: .HotelAmenity.callFitnessCenter,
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
                            }
                        }
                    )
                }
            }
        }
    }
}

extension HotelAmenity.FitnessScreen {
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
            }
            
            let title: LocalizedStringResource
            let cells: [Cell]
        }
        
        @ObservationIgnored
        var fitnessItems: [Property.Fitness] = [] {
            didSet {
                self.sections = sections(fitnessItems, swimmingItems: swimingItems)
            }
        }
        
        @ObservationIgnored
        var swimingItems: [Property.Swimming] = [] {
            didSet {
                self.sections = sections(fitnessItems, swimmingItems: swimingItems)
            }
        }
        
        var sections: [Section] = []
        
        func update(
            fitnessItems: [Property.Fitness],
            swimingItems: [Property.Swimming]
        ) {
            self.fitnessItems = fitnessItems
            self.swimingItems = swimingItems
        }
        
        func sections(_ fitnessItems: [Property.Fitness], swimmingItems: [Property.Swimming]) -> [Section] {
            let fitnessItemsOnProperty = fitnessItems.filter(\.onProperty)
            let fitnessItemsNearby = fitnessItems.filter { !$0.onProperty }
            let swimmingItemsOnProperty = swimmingItems.filter { item in (item.onProperty ?? false) && !item.details.isEmpty }
            
            let atThisHotelSection: Section? = {
                guard !(fitnessItemsOnProperty.isEmpty && swimmingItemsOnProperty.isEmpty) else {
                    return nil
                }
                return Section(
                    title: .HotelDetail.atThisHotel,
                    cells: fitnessItemsOnProperty.map(self.fitnessCell(_:)) + swimmingItemsOnProperty.map(self.swimmingCell(_:))
                )
            }()
            
            let nearbySection: Section? = {
                guard !fitnessItemsNearby.isEmpty else {
                    return nil
                }
                return Section(
                    title: .HotelDetail.nearby,
                    cells: fitnessItemsNearby.map(self.fitnessCell(_:))
                )
            }()
            return [Section?](arrayLiteral: atThisHotelSection, nearbySection).compactMap(\.self)
        }
        
        func fitnessCell(_ item: Property.Fitness) -> Section.Cell {
            let tels = item.contactInfo?.phones ?? []
            
            let services = item.fitnessDetails?.compactMap(\.services).joined(separator: ", ")
            let hours = item.operationHours
            let features = item.desc?.components(separatedBy: ",").joined(separator: "\n")
            
            let items = [(LocalizedStringResource, String?)](
                arrayLiteral:
                    (.HotelAmenity.features, features),
                    (.HotelAmenity.services, services),
                    (.HotelAmenity.hours, hours)
            ).compactMap { (name, optionalContent) in
                optionalContent.map { content in
                    (name, content)
                }
            }

            return Section.Cell(
                title: LocalizedStringResource(stringLiteral: item.name),
                subtitle: item.distanceDiscription.map(LocalizedStringResource.init(stringLiteral:)),
                items: items,
                tels: tels,
                website: item.url
            )
        }
        
        func swimmingCell(_ item: Property.Swimming) -> Section.Cell {
            let features: String = item.details.joined(separator: "\n")
            let items = [(LocalizedStringResource, String?)](
                arrayLiteral:
                    (.HotelAmenity.features, features),
                    (.HotelAmenity.hours, item.operationHours)
            ).compactMap { (name, optionalContent) in
                optionalContent.map { content in
                    (name, content)
                }
            }
            return Section.Cell(
                title: LocalizedStringResource(stringLiteral: item.name),
                subtitle: nil,
                items: items,
                tels: item.phones,
                website: nil
            )
        }
    }
}


extension Property.Fitness {
    var distance: Double? {
        distanceDetail?.value
    }
    
    var distanceDiscription: String? {
        distanceDetail?.desc
    }
}

