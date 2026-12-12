//
//  WishlistEnvironment.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/8/25.
//

import Foundation
import UXL
import SwiftUI
import Apollo
import CommonData

protocol GuestWishlist: Hashable {
    var name: String? { get }
    var propertyIds: [String] { get }
}

enum WishlistError: Error {
    case notLoggedIn
    case wishlistNotFound
    case wishlistNameLength
    case wishlistNameSame
}

typealias UXLWishlistData = LoyaltyUXLGraph.IOSChinaMutateGuestWishlistsMutation.Data
typealias UXLWishlist = LoyaltyUXLGraph.IOSChinaGuestWishlistsQuery.Data.CustomerWishlist.AsWishlistResponse.Wishlist
typealias UXLWishlistStatus = UXLWishlistData.CreateCustomerWishlist.Status

// Add Basic Auth to Wishlist Query for property information
extension LoyaltyUXLGraph.IOSChinaGuestWishlistsQuery: TwoTokenOperation {}


extension UXLWishlist: GuestWishlist {
    var propertyIds: [String] {
        return []
    }
}

// MARK: - AuthAwareObserver
extension WishlistEnvironment: AuthAwareObserver {
    
    public nonisolated func observeAuthState(_ stream: some AsyncSequence<AuthState, Never>) async {
        for await state in stream {
            Task { @MainActor in
                switch state {
                case .loggedIn(let guestData):
                    // Update altCustomerId when user logs in
                    self.altCustomerId = guestData.altCustomerId
                    try? await self.handleWishlistFetch(fullRefresh: true)
                case .loggedOut:
                    // Clear altCustomerId when user logs out
                    self.altCustomerId = nil
                    self.currentWishlists = []
                    
                case .authenticating, .unknown:
                    // No action needed for these states
                    break
                }
            }
        }
    }
}

@MainActor
@Observable
public class WishlistEnvironment {
    let fetcher: FetcherAsync
    var store: PropertyStore?
    
    // If altCustomerId changes reset wishlist value.
    var altCustomerId: String?
    
    var fetching: Bool = false
    var currentWishlists: [Wishlist] = []
    var mostLovedProperties: [PropertyData] = []
    var selectedWishList: Wishlist?
    var wishlistAllProperties: [PropertyData] {
        var props: [PropertyData] = []
        currentWishlists.forEach { wishlist in
            wishlist.properties.forEach { propertyData in
                if !props.compactMap({ $0.id }) .contains(propertyData.id) {
                    props.append(propertyData)
                }
            }
        }
        return props
    }
    
    var updateStatusMessage: String = ""
    
    public init(fetcher: FetcherAsync, propertyStore: PropertyStore?) {
        self.fetcher = fetcher
        self.store = propertyStore
    }
    
    public func isPropertyInWishlists(_ propertyId: String) async -> Bool {
        await arePropertiesInWishlists([propertyId]).first ?? false
    }
    
    public func arePropertiesInWishlists(_ propertyIds: [String]) async -> [Bool] {
        guard !propertyIds.isEmpty else { return [] }
        if currentWishlists.isEmpty {
            try? await handleWishlistFetch(fullRefresh: true)
        }
        let wishlistedIds = Set(wishlistAllProperties.compactMap(\.id))
        return propertyIds.map { wishlistedIds.contains($0) }
    }
    
    func isPropertyInWishlists(_ propertyId: String) -> Bool {
        wishlistAllProperties.compactMap { $0.id }.contains(propertyId)
    }
    
    func fetchMostLovedProperties(ids: [String]) async {
        guard let store: PropertyStore, altCustomerId != nil, !ids.isEmpty else { return }
        self.mostLovedProperties = await store.properties(for: ids, cachePolicy: .networkFirst)
            .discardingError()
            .unsafeSendable()
            .collect()
    }
    
    func fetchWishListProperties(with wishList: Wishlist, completion: (() -> Void)? = nil) async {
        guard let store: PropertyStore, altCustomerId != nil, !wishList.properties.isEmpty else { return }
        self.selectedWishList = wishList
        self.selectedWishList?.properties = await store.properties(for: wishList.propertyIds)
            .discardingError()
            .unsafeSendable()
            .collect()
        
        if let completion: (() -> Void) {
            completion()
        }
    }
    
    @MainActor
    func handleWishlistFetch(fullRefresh: Bool = false, completion: (() async -> Void)? = nil) async throws  {
        guard altCustomerId != nil else { return }
        
        self.fetching = true
        defer { self.fetching = false }
        
        for try await wishlist in try fetchWishlist(fullRefresh: fullRefresh) {
            self.currentWishlists = hydrateWishlistImages(in: wishlist)
        }
        
        if let completion: (() async -> Void) {
            await completion()
        }
    }
    
    private func fetchWishlist(fullRefresh: Bool) throws -> any AsyncSequence<[Wishlist], any Error> {
        guard let altCustomerId else {
            throw WishlistError.notLoggedIn
        }
        
        let query = LoyaltyUXLGraph.IOSChinaGuestWishlistsQuery(customerId: altCustomerId)
        
        // If we want to just refresh we need to hit the server ignoring cache data.
        //        let cachePolicy: CachePolicy = fullRefresh ? .fetchIgnoringCacheData : .returnCacheDataAndFetch
        
        do {
            let result = try fetcher.fetchStream(query: query)
            
            return result.map {
                guard let customerWishlist = $0.data?.customerWishlist?.asWishlistResponse,
                      let apolloLists = customerWishlist.wishlists else {
                    print("Empty Wishlist")
                    return []
                }
                
                return apolloLists
                    .compactMap { $0 }
                    .compactMap { wishlistData in
                        let wishlistProperties = wishlistData.properties?
                            .compactMap { $0?.toWishListProperty }
                        
                        let wishlist = Wishlist(
                            id: wishlistData.id ?? UUID().uuidString,
                            name: wishlistData.name,
                            startDate: wishlistData.startDate,
                            endDate: wishlistData.endDate,
                            numberOfRooms: wishlistData.numberOfRooms,
                            numberOfGuests: wishlistData.numberOfGuests,
                            properties: wishlistProperties ?? [])
                        
                        return wishlist
                    }
            }
        } catch {
            return AsyncThrowingStream { $0.finish(throwing: error )}
        }
    }
    
    func hasSameWishlist(for name: String) -> Bool {
        currentWishlists.compactMap({ $0.name?.lowercased() }).contains(name.lowercased())
    }
    
    @MainActor
    func createWishlist(name: String, with property: PropertyData? = nil) async throws {
        guard let altCustomerId else { throw WishlistError.notLoggedIn }
        guard name.count >= 2, name.count <= 50 else { throw WishlistError.wishlistNameLength }
        guard !hasSameWishlist(for: name) else { throw WishlistError.wishlistNameSame }
        
        let rightNow = Date()
        let dateString = rightNow.iso8601WithFractional
        var properties: [String] = []
        
        if let property {
            properties.append(property.id)
        }
        
        let wishlistToCreate = LoyaltyUXLGraph.CustomerWishlistInput(
            id: .some(UUID().uuidString),
            name: .some(name),
            startDate: .some(dateString),
            endDate: .some(dateString),
            numberOfRooms: 1,
            numberOfGuests: 1,
            properties: .some(properties)
        )
        
        // Convert existing Wishlists
        var wishlistsInput: [LoyaltyUXLGraph.CustomerWishlistInput] = currentWishlists.compactMap { wishlist in
            return LoyaltyUXLGraph.CustomerWishlistInput(
                id: .some(wishlist.id),
                name: wishlist.name ?? nil,
                startDate: wishlist.startDate ?? nil,
                endDate: wishlist.endDate ?? nil,
                numberOfRooms: .some(Int32(wishlist.numberOfRooms ?? 1)),
                numberOfGuests: .some(Int32(wishlist.numberOfGuests ?? 1)),
                properties: .some(wishlist.properties.compactMap(\.id))
            )
        }
        
        wishlistsInput.append(wishlistToCreate)
        let result = try await withCheckedThrowingContinuation { continuation in
            Task {
                do {
                    let mutation = LoyaltyUXLGraph.IOSChinaMutateGuestWishlistsMutation(input: .init(customerId: altCustomerId, wishlists: wishlistsInput))
                    let result = try await fetcher.perform(mutation: mutation)
                    
                    continuation.resume(returning: result)
                } catch {
                    continuation.resume(throwing: error)
                }
            }
        }
        
        print("Result: \(String(describing: result))")
        try? await handleWishlistFetch(fullRefresh: true)
    }
    
    @MainActor
    func renameWishlist(_ wishlistToChange: Wishlist, to name: String, completion: (() -> Void)? = nil) async throws {
        guard let altCustomerId else { throw WishlistError.notLoggedIn }
        guard name.count >= 2, name.count <= 50 else { throw WishlistError.wishlistNameLength }
        guard currentWishlists.compactMap({ $0.id }).contains(wishlistToChange.id) else { throw WishlistError.wishlistNotFound }
        
        let wishlistInput: [LoyaltyUXLGraph.CustomerWishlistInput] = currentWishlists.compactMap { wishlist in
            
            let wishlistName = wishlistToChange.id == wishlist.id ? name : wishlist.name ?? ""
            
            return LoyaltyUXLGraph.CustomerWishlistInput(
                id: .some(wishlist.id),
                name: .some(wishlistName),
                startDate: wishlist.startDate ?? nil,
                endDate: wishlist.endDate ?? nil,
                numberOfRooms: .some(Int32(wishlist.numberOfRooms ?? 1)),
                numberOfGuests: .some(Int32(wishlist.numberOfGuests ?? 1)),
                properties: .some(wishlist.properties.compactMap(\.id))
            )
        }
        
        Task {
            let mutation = LoyaltyUXLGraph.IOSChinaMutateGuestWishlistsMutation(input: .init(customerId: altCustomerId, wishlists: wishlistInput))
            let result = try await fetcher.perform(mutation: mutation)
            print("Result: \(String(describing: result))")
            try? await handleWishlistFetch(fullRefresh: true, completion: {
                if let completion: (() -> Void) {
                    await MainActor.run {
                        completion()
                    }
                }
            })
        }
    }
    
    @MainActor
    func update(property: PropertyData, in wishlists: [Wishlist], completion: ((String?) -> Void)? = nil) async throws {
        guard let altCustomerId else { throw WishlistError.notLoggedIn }
        
        updateStatusMessage = ""
        let targetWishlistIds = Set(wishlists.map(\.id))
        
        let wishlistsToChange = currentWishlists.map { old in
            var wishlist = old
            if targetWishlistIds.contains(wishlist.id) {
                if !wishlist.properties.contains(where: { $0.id == property.id }) {
                    wishlist.properties.append(property)
                } else {
                    wishlist.properties.removeAll { $0.id == property.id }
                }
            }
            
            return wishlist
        }
        
        let wishlistInput: [LoyaltyUXLGraph.CustomerWishlistInput] = wishlistsToChange.compactMap { wishlist in
            return LoyaltyUXLGraph.CustomerWishlistInput(
                id: .some(wishlist.id),
                name: wishlist.name ?? nil,
                startDate: wishlist.startDate ?? nil,
                endDate: wishlist.endDate ?? nil,
                numberOfRooms: .some(Int32(wishlist.numberOfRooms ?? 1)),
                numberOfGuests: .some(Int32(wishlist.numberOfGuests ?? 1)),
                properties: .some(wishlist.properties.compactMap(\.id))
            )
        }
        
        Task {
            let mutation = LoyaltyUXLGraph.IOSChinaMutateGuestWishlistsMutation(input: .init(customerId: altCustomerId, wishlists: wishlistInput))
            let result = try await fetcher.perform(mutation: mutation)
            if let status = result.data?.createCustomerWishlist.status?.first, status?.isSuccess ?? false {
                var storedWishListsString: String = ""
                self.currentWishlists = wishlistsToChange
                let storedWishLists = wishlistsToChange.filter { $0.properties.compactMap { $0.id}.contains(property.id) }
                if !storedWishLists.isEmpty {
                    storedWishListsString = storedWishLists.compactMap { $0.name }.joined(separator: ", ")
                }
                try? await handleWishlistFetch(fullRefresh: true) {
                    if let completion: ((String?) -> Void) = completion {
                        let propertyName: String = self.wishlistAllProperties.first(where: { $0.id == property.id })?.name ?? property.name
                        if !storedWishListsString.isEmpty {
                            let message: String = String(format: WishlistScreen.WishlistLocalizable.toastPropertySavedToMessageTitle.localizedString, propertyName, storedWishListsString)
                            self.updateStatusMessage = message
                        }
                        completion(self.updateStatusMessage)
                    }
                }
            }
        }
    }

    private func hydrateWishlistImages(in wishlists: [Wishlist]) -> [Wishlist] {
        let currentPropertiesById = Dictionary(
            currentWishlists
                .flatMap(\.properties)
                .filter { $0.primaryImageUrl != nil }
                .map { ($0.id, $0) },
            uniquingKeysWith: { current, _ in current }
        )

        return wishlists.map { wishlist in
            var wishlist = wishlist
            wishlist.properties = wishlist.properties.map { property in
                guard property.primaryImageUrl == nil,
                      let currentProperty = currentPropertiesById[property.id] else {
                    return property
                }

                return currentProperty
            }

            return wishlist
        }
    }
        
        @MainActor
        func removeWishlist(_ wishlistToRemove: Wishlist?) async throws {
            
            
            guard let altCustomerId, let wishlistToRemove else { throw WishlistError.notLoggedIn }
            guard currentWishlists.compactMap(\.id).contains(wishlistToRemove.id) else { throw WishlistError.wishlistNotFound }
            
            let wishlistInput: [LoyaltyUXLGraph.CustomerWishlistInput] = currentWishlists
                .filter { $0.id != wishlistToRemove.id }
                .map { wishlist in
                    LoyaltyUXLGraph.CustomerWishlistInput(
                        id: .some(wishlist.id),
                        name: wishlist.name ?? nil,
                        startDate: wishlist.startDate ?? nil,
                        endDate: wishlist.endDate ?? nil,
                        numberOfRooms: .some(Int32(wishlist.numberOfRooms ?? 1)),
                        numberOfGuests: .some(Int32(wishlist.numberOfGuests ?? 1)),
                        properties: .some(wishlist.properties.compactMap(\.id))
                    )
                }
            
            let result = Task {
                let mutation = LoyaltyUXLGraph.IOSChinaMutateGuestWishlistsMutation(input: .init(customerId: altCustomerId, wishlists: wishlistInput))
                let result = try await fetcher.perform(mutation: mutation)
                
                try? await handleWishlistFetch(fullRefresh: true)
                return result
            }
            
            print("Result: \(String(describing: result))")
            
        }
    }


extension WishlistEnvironment {
    // configure the most loved wishlist property with plist file
    func loadMostLovedProperties() -> [String] {
        guard let urlPath: URL = Bundle.module.url(forResource: "wishlistConfiguration", withExtension: "plist") else { return [] }
        do {
            let data = try Data(contentsOf: urlPath)
            let plistData: [String: String]? = try PropertyListSerialization.propertyList(from: data, options: [], format: nil) as? [String : String]
            let mostLovedProperties: [String] = plistData?["mostLovedProperties"]?.components(separatedBy: ",") as? [String] ?? []
            return mostLovedProperties
        } catch {
            return []
        }
    }
}

struct WishlistEnvironmentTrait: PreviewModifier {
    static func makeSharedContext() async throws -> WishlistEnvironment{
        let fetcher = MockFetcher(mockRegistry: .defaultMockRegistry)
        guard let apolloService = fetcher as? ApolloGQLService else  {
            throw PropertyStoreError.unexpectedError
        }
        let wishlistEnvironment = WishlistEnvironment(fetcher: fetcher, propertyStore: PropertyStore(uxl: apolloService))
        wishlistEnvironment.altCustomerId = "alt-customer-id"
        return wishlistEnvironment
    }
    
    func body(content: Content, context: WishlistEnvironment) -> some View {
        content
            .environment(context)
    }
}

extension PreviewTrait where T == Preview.ViewTraits {
    static let wishlist: Self = .modifier(WishlistEnvironmentTrait())
}

extension Date {
    
    @available(*, deprecated, message: "Use Date.iso8601WithFractional from Common")
     var iso8601WithFractional: String {
        let dateFormatter = ISO8601DateFormatter()
         dateFormatter.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        
        return dateFormatter.string(from: self)
    }
    
    @available(*, deprecated, message: "Use Date.getISO8601FullDate() from Common")
    var mmddyyyy: String {
        let dateFormatter = ISO8601DateFormatter()
        dateFormatter.formatOptions = [.withFullDate]
        
        return dateFormatter.string(from: self)
    }
}

extension String {
    var urlPath: String? {
        let trimmed = trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return nil }

        if let url: URL = .init(string: trimmed) {
            let components = URLComponents(url: url, resolvingAgainstBaseURL: true)
            return components?.path.nilIfBlank()
        }
        return trimmed
    }
}

extension LoyaltyUXLGraph.IOSChinaMutateGuestWishlistsMutation.Data.CreateCustomerWishlist.Status {
    var isSuccess: Bool {
        self.asResponseStatus?.httpStatus == 200 || asResponseStatus?.code == "SUCCESS"
    }
}
