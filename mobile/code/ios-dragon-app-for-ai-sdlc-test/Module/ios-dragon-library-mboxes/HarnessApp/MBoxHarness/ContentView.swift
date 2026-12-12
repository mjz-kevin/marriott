//
//  ContentView.swift
//  MBoxHarness
//
//  Created by Bain Kennedy on 2/25/25.
//

import SwiftUI
import MBoxes
import CommonUI
import AEPTarget
import AEPCore
import Common

struct ContentView: View {
    
    @State var content1: String = "Waiting..."
    @State var content2: String = "Waiting..."
    @State var content3: String = "Waiting..."
    
    var body: some View {
        VStack {
            Text(content1)
            Text(content2)
            Text(content3)
        }.task {
            await fetchData()
        }
        
    }
    
    func fetchData() async {
//        let data = try? await Mbox.shared.fetchMBoxes(with: [
//            .init(name: .discover_destination, parameters: [.appLocale: "zh"], responseType: TestStruct.self, defaultContent: """
//{
//"name": "DefaultContentaaaa"
//}
//"""),
//                                                             .init(name: .ncp_homeHero, responseType: NativeCampainPageBaseModel.self),
//                                                             .init(name: .discover_dailyPoster, responseType: TestStruct.self, defaultContent: """
//{
//"name": "DefaultContentbbbb"
//}
//""")
//        ])
//        let discover_destinationData = data?[.discover_destination] as? TestStruct
//        content1 = discover_destinationData?.name ?? "Empty or error"
//        let ncp_homeHeroData = data?[.ncp_homeHero] as? NativeCampainPageBaseModel
//        content2 = ncp_homeHeroData?.lineupItems?.first?.sourceContent?.first?.body ?? "Empty or error"
//        let discover_dailyPosterData = data?[.discover_dailyPoster] as? TestStruct
//        content3 = discover_dailyPosterData?.name ?? "Empty or error"
        
        let data: ContentBaseModel<DiscoverDailyPosterModel>? = try? await Mbox.shared.fetchMBox(with: .init(name: .discover_dailyPoster))
        
        content1 = data?.lineupItems?.first?.sourceContent?.first?.hotelName ?? "Empty or error"
    }
}

extension Mbox.Name {
    
    static let discover_dailyPoster: Self = "CNAPP_DailyPoster_iOS_Dev"
    static let discover_destination: Self = "CNAPP_Destination_iOS_Dev"
    static let ncp_discover_inspiration: Self = "CNAPP_NCP_Discover_Inspiration_iOS_Dev"
    static let ncp_homeHero: Self = "CNAPP_NCP_HomeHero_iOS_Dev"
    static let promotion_trendingOffers: Self = "iOS_HomeMarriottPromo_Dev"
}

struct DiscoverDailyPosterModel: MboxComponent {
    let tracking: Tracking?
    let dayOfMonth: Int?
    let mashaCode: String?
    let brandCode: String?
    let description: String?
    let image: URL?
    let hotelName: String?
    let destination: URL?
}

struct TestStruct: MboxComponent {
    let name: String?
}

struct NativeCampainPageBaseModel: MboxComponent {
    
    let lineupItems: [LineupItem]?
}

extension NativeCampainPageBaseModel {
    
    struct LineupItem: Codable {
        
        let source: [String]?
        let sourceContent: [NativeCampainPageModel]?
    }
}

public struct NativeCampainPageModel: Codable, Sendable {
    
    let ncpid: String?
    let heroBanner: [HeroBanner]?
    let headline: String?
    let body: String?
    let content: [Content]?
    let termsAndConditions: [TermsAndCondition]?
    let callToAction: CallToAction?
    let offerExpirationDate: Date?
}

extension NativeCampainPageModel {
    
    struct HeroBanner: Codable, Sendable {
        
        let image: String?
    }
    
    struct Content: Codable, Sendable {
        
        let type: `Type`
        let sectionName: String?
        let cards: [Card]?
        
        init(from decoder: Decoder) throws {
            let container = try decoder.container(keyedBy: CodingKeys.self)
            self.type = try container.decode(`Type`.self, forKey: .type)
            self.sectionName = try container.decodeIfPresent(String.self, forKey: .sectionName)
            
            switch self.type {
            case .bannerCard:
                self.cards = try container.decodeIfPresent([BannerCard].self, forKey: .cards)?.map { .banner($0) }
            case .gridCard:
                self.cards = try container.decodeIfPresent([GridCard].self, forKey: .cards)?.map { .grid($0) }
            }
        }
    }
    
    struct TermsAndCondition: Codable, Sendable {
        
        let headline: String?
        let destination: URL?
    }
    
    struct CallToAction: Codable, Sendable {
        
        let copy: String?
        let destination: URL?
    }
}

extension NativeCampainPageModel.Content {
    
    enum `Type`: String, Codable, Sendable {
        
        case bannerCard
        case gridCard
    }
    
    enum Card: Codable, Sendable {
        
        case banner(BannerCard)
        case grid(GridCard)
    }
    
    struct BannerCard: Codable, Sendable {
        
        let image: URL?
        let headline: String?
        let body: String?
        let label: String?
        let destination: URL?
    }
    
    struct GridCard: Codable, Sendable {
        
        let image: URL?
        let headline: String?
        let destination: URL?
    }
}


#Preview {
    ContentView()
        .previewLocale()
}
