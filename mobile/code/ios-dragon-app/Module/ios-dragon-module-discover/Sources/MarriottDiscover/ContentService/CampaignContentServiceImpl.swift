//
//  ContentServiceImpl.swift
//  MarriottDiscover
//
//  Created by Ethan on 2025/9/4.
//

import MBoxes
import Foundation

enum CampainRequestError: Swift.Error {
    case invalidNcpid
    case expired
}

struct CampaignMboxContentService: CampaignContentService {
    let mbox: Mbox.Name
    let ncpid: String
    
    func fetchNativeCampaignPage() async throws -> NativeCampainPageModel {
        let base: ContentBaseModel<NativeCampainPageModel> = try await Mbox.shared.fetchMBox(
            with: .init(name: mbox)
        )
        guard let campaign = base.lineupItems?.first?.sourceContent?.first(where: { $0.ncpid == ncpid }) else {
            throw CampainRequestError.invalidNcpid
        }
        if let expirationDate = campaign.offerExpirationDate, expirationDate < .now {
            throw CampainRequestError.expired
        }

        return campaign
    }
}

struct DiscoverMboxContentService: DiscoverContentService, DailyPosterContentService {
    func fetchDailyPosters() async throws -> [DiscoverDailyPosterModel] {
        let response: ContentBaseModel<DiscoverDailyPosterModel> = try await Mbox.shared.fetchMBox(with: .init(name: .CNAPP_DailyPoster_iOS))
        return response.lineupItems?.first?.sourceContent ?? []
    }
    
    func fetchDiscover() async throws -> DiscoverModel {
        async let travelInsModel: ContentBaseModel<DiscoverTravelInsModel>? = try? Mbox.shared.fetchMBox(with: .init(name: .CNAPP_TravelIns_iOS))
        async let destinationModel: ContentBaseModel<DiscoverDestinationModel>? = try? Mbox.shared.fetchMBox(with: .init(name: .CNAPP_Destination_iOS))
        return await .init(destination: destinationModel?.lineupItems?.first?.sourceContent?.first,
                           travelIns: travelInsModel?.lineupItems?.first?.sourceContent?.first)
    }
    
    func fetchBrandCampaigns() async throws -> [BrandCampaignModel] {
        let data = try await Mbox.shared.fetchMBoxes(with: [
            .init(name: .CNAPP_Discover_Brand_iOS, responseType: ContentBaseModel<BrandCampaignModel>.self)
        ])
        let brandCampaigns = data[.CNAPP_Discover_Brand_iOS] as? ContentBaseModel<BrandCampaignModel>
        let brandCampaignsModels = brandCampaigns?.lineupItems?.first?.sourceContent ?? []
        return brandCampaignsModels
    }
}


struct CampaignJSONContentService: CampaignContentService {
    let mbox: Mbox.Name
    let json: @Sendable () async -> String
    let ncpid: String
    
    init(mbox: Mbox.Name, json: @escaping @Sendable () async -> String, ncpid: String) {
        self.mbox = mbox
        self.json = json
        self.ncpid = ncpid
    }
    
    func fetchNativeCampaignPage() async throws -> NativeCampainPageModel {
        let base: ContentBaseModel<NativeCampainPageModel> = try await JSONDecoder.decode(from: json())
        guard let campaign = base.lineupItems?.first?.sourceContent?.first(where: { $0.ncpid == ncpid }) else {
            throw CampainRequestError.invalidNcpid
        }
        if let expirationDate = campaign.offerExpirationDate, expirationDate < .now {
            throw CampainRequestError.expired
        }
        
        return campaign
    }
}

struct DiscoverJSONContentService: DiscoverContentService, DailyPosterContentService {
    let dailyPosterJson: @Sendable () async -> String
    let destinationsJson: @Sendable () async -> String
    let travelInJson: @Sendable () async -> String
    let brandCampaignsJson: @Sendable () async -> String
    
    init(
        dailyPosterJson: @escaping @Sendable () async -> String = { "" },
        destinationsJson: @escaping @Sendable () async -> String = { "" },
        travelInJson: @escaping @Sendable () async -> String = { "" },
        brandCampaignsJson:  @escaping @Sendable () async -> String = { "" },
    ) {
        self.dailyPosterJson = dailyPosterJson
        self.destinationsJson = destinationsJson
        self.travelInJson = travelInJson
        self.brandCampaignsJson = brandCampaignsJson
    }

    func fetchDiscover() async throws -> DiscoverModel {
        let destinationsJsonString = await destinationsJson()
        let travelInJsonString = await travelInJson()
        
        return DiscoverModel(
            destination: try JSONDecoder.decode(from: destinationsJsonString),
            travelIns: try JSONDecoder.decode(from: travelInJsonString)
        )
    }
    
    func fetchBrandCampaigns() async throws -> [BrandCampaignModel] {
        let brandCampaignsJsonString = await brandCampaignsJson()
        return try JSONDecoder.decode(from: brandCampaignsJsonString)
    }
    
    func fetchDailyPosters() async throws -> [DiscoverDailyPosterModel] {
        let dailyPosterJsonString = await dailyPosterJson()
        return try JSONDecoder.decode(from: dailyPosterJsonString)
    }
}
