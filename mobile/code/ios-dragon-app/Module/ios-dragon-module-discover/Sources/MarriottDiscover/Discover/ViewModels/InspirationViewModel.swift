//
//  InspirationViewModel.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/22.
//  

import Foundation
import Observation
import CommonUI
import MBoxes
import SwiftUI

@MainActor
@Observable
class InspirationViewModel: ObservableObject {
    static let NewestTravelInsPostDateKey = "NewestTravelInsPostDateKey"
    
    @ObservationIgnored
    var customerId: String?
    let date: Date
    let contentService: any DiscoverContentService
    
    var appeared: Bool = false
    var isLoading: Bool = false
    
    var dailyPoster: DiscoverDailyPosterModel {
        dailyPosterViewModel.dailyPoster
    }
    var dailyPosterTitle: LocalizedStringResource {
        dailyPosterViewModel.isViewed ? LocalizedStringResource.Discover.checkoutDailyInspiration : LocalizedStringResource.Discover.retriveDailyInspiration
    }
    var dailyPosterIcon: Icon {
        .system(type: dailyPosterViewModel.isViewed ? .check : .arrow_drop_down)
    }
    
    var topTravelInsSection: [TravelInsItemModel] = []
    var destinations: [DiscoverDestinationModel.Content] = []
    var bottomTravelInsSection: [TravelInsItemModel] = []
    let dailyPosterViewModel: DailyPosterScreenViewModel
    
    @ObservationIgnored
    var newestTravelInsPostDateKey: String { Self.NewestTravelInsPostDateKey + ":" + (customerId ?? "") }
    @ObservationIgnored let userDefaults: UserDefaults
    
    init(
        customerId: String? = nil,
        date: Date = .now,
        contentService: any (DiscoverContentService & DailyPosterContentService) = DiscoverMboxContentService(),
        userDefaults: UserDefaults = .standard,
    ) {
        self.customerId = customerId
        self.date = date
        self.contentService = contentService
        self.userDefaults = userDefaults
        self.dailyPosterViewModel = DailyPosterScreenViewModel(
            date: date,
            customerId: customerId,
            userDefaults: userDefaults,
            service: contentService
        )
        
        self.updateTravelIns(Self.fallbackTravelIns())
        self.destinations = Self.fallbackDestinations().content ?? []
    }
    
    func fetch() async {
        isLoading = true
        defer { isLoading = false }
        
        do {
            async let _ = dailyPosterViewModel.fetch()
            
            let discoverModel = try await contentService.fetchDiscover()
            updateTravelIns(discoverModel.travelIns?.content ?? [])
            if let destination = discoverModel.destination {
                updateDestinations(destination)
            }
        } catch {
            debugPrint("Failed to request discover content. We use fallback content to handle the error case")
        }
    }
}

extension InspirationViewModel {
    struct TravelInsItemModel {
        let content: DiscoverTravelInsModel.Content
        let viewNumberString: String?
        var isNew: Bool
    }
    
    func updateTravelIns(_ content: [DiscoverTravelInsModel.Content]) {
        let travelIns: [DiscoverTravelInsModel.Content] =  content.filter { c in
            date < (c.expirationDate ?? Date.distantFuture)
        }

        guard 4 <= travelIns.count else { return }

        let viewMumberFormatter = NumberFormatter()
        viewMumberFormatter.numberStyle = .decimal
        
        func viewNumberString(postDate: Date, index: Int) -> String? {
            let viewNumber = numberOfViews(postDate: postDate, index: index) / 1000 * 1000
            return viewMumberFormatter.string(from: viewNumber as NSNumber).flatMap { $0 + "+"}
        }

        func isNewContent(_ content: DiscoverTravelInsModel.Content) -> Bool {
            if case .square = content {
                return false
            } else if customerId == nil {
                return false
            } else {
                return content.postDate.flatMap(isNewContentWithDate(_:)) ?? false
            }
        }

        topTravelInsSection = travelIns.prefix(4).enumerated().map { (index, content) in
            TravelInsItemModel(
                content: content,
                viewNumberString: {
                    content.postDate
                        .flatMap { date in
                            viewNumberString(postDate: date, index: index)
                        }
                }(),
                isNew: isNewContent(content)
            )
        }
        
        bottomTravelInsSection = travelIns.enumerated().dropFirst(4).map { (index, content) in
            TravelInsItemModel(
                content: content,
                viewNumberString: {
                    content.postDate
                        .flatMap { date in
                            viewNumberString(postDate: date, index: index)
                        }
                }(),
                isNew: isNewContent(content)
            )
        }
    }
    
    func isNewContentWithDate(_ d: Date) -> Bool {
        guard isDateIn3Days(d) else { return false }
        guard let newestPostDate = userDefaults.value(forKey: newestTravelInsPostDateKey) as? Date else {
            return true
        }
        return newestPostDate < d
    }
    
    func isDateIn3Days(_ d: Date) -> Bool {
        let timeInterval = date.timeIntervalSince(d)
        return Duration.seconds(timeInterval) < Duration.days(3)
    }
    
    func numberOfViews(postDate: Date, currentDate: Date = Date(), index: Int) -> Int {
        let absoluteMinValue = 3000.0
        let initialValueForIndex0 = 6000.0
        guard index >= 0 else { return Int(absoluteMinValue) }
        
        // Index influence factor (smaller index results in larger value)
        let indexFactor = 1.0 / (1.0 + Double(index) * 0.05)
        
        // Calculate initial value based on index
        let initialValue = initialValueForIndex0 * indexFactor
        
        let now = currentDate
        let timeInterval = now.timeIntervalSince(postDate)
        let hoursSincePost = timeInterval / 3600
        
        // Base growth amount
        let baseGrowth: Double
        
        let expRate = 3.0
        
        if hoursSincePost <= 72 {
            // Exponential growth in first 72 hours: y = e^(x) - 1
            let normalizedTime = hoursSincePost / 72.0
            baseGrowth = exp(normalizedTime * expRate) - 1 // Multiplied by 3 to amplify the growth curve
        } else {
            // Linear growth after 72 hours: y = x * k + C (where C is the connection value at 72 hours)
            let daysSincePeak = (hoursSincePost - 72) / 24.0
            let peakValue = exp(expRate) - 1 // Value at 72 hours
            let linearGrowthRate = 0.2 // Linear growth rate per day
            baseGrowth = peakValue + (daysSincePeak * linearGrowthRate)
        }
        
        // Calculate final result
        let result = initialValue + baseGrowth * initialValue
        return max(Int(absoluteMinValue), Int(result.rounded()))
    }
    
    func resetNewLabels() {
        func updateNewLabel(_ model: TravelInsItemModel) -> TravelInsItemModel {
            guard model.isNew else { return model }
            var newModel = model
            newModel.isNew = false
            return newModel
        }
        
        if let newestPostDate = (topTravelInsSection + bottomTravelInsSection).lazy.filter(\.isNew).compactMap(\.content.postDate).filter({ [date] in $0 < date }).max() {
            userDefaults.set(newestPostDate, forKey: newestTravelInsPostDateKey)
        }
        
        if topTravelInsSection.contains(where: \.isNew) {
            topTravelInsSection = topTravelInsSection.map(updateNewLabel(_:))
        }
        if bottomTravelInsSection.contains(where: \.isNew) {
            bottomTravelInsSection = bottomTravelInsSection.map(updateNewLabel(_:))
        }
    }
}

extension InspirationViewModel {
    func updateDestinations(_ model: DiscoverDestinationModel) {
        guard date <= (model.expirationDate ?? Date.distantFuture), let content = model.content else { return }
        destinations = content
    }
}

final class DailyPosterPresentationViewManager {
    static let DateKey: String = "DailyPosterViewDateKey"
    let dateFormatter: DateFormatter = {
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd"
        return dateFormatter
    }()
    let dateKey: String
    let userDefaults: UserDefaults
    var viewDays: [String] = [] {
        didSet {
            userDefaults.set(viewDays, forKey: dateKey)
        }
    }
    
    init(customerId: String? = nil, userDefaults: UserDefaults = .standard) {
        self.dateKey = DailyPosterPresentationViewManager.DateKey + ":" + (customerId ?? "")
        self.userDefaults = userDefaults
        self.viewDays =  userDefaults
            .array(forKey: dateKey) as? [String] ?? Array(
                repeating: "",
                count: 32
            )
    }
    
    func record(date: Date) {
        let dateComponents = Calendar.current.dateComponents([.day], from: date)
        guard let day = dateComponents.day else { return }
        viewDays[day] = dateFormatter.string(from: date)
    }
    
    func isCheckedout(_ date: Date) -> Bool {
        let dateString = dateFormatter.string(from: date)
        let dateComponents = Calendar.current.dateComponents([.day], from: date)
        guard let day = dateComponents.day else { return false }
        return viewDays[day] == dateString
    }
}
