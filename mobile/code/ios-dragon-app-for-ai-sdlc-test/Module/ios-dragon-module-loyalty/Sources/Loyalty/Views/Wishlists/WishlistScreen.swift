//
//  WishlistScreen.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/7/25.
//

import SwiftUI
import CommonData
import CommonUI

enum WishlistNavigation: Hashable {
    case wishlistDetail(Wishlist)
    case wishlistMap(Wishlist)
}

extension WishlistNavigation: NavigationDestination {
    var view: some View {
        switch self {
        case .wishlistDetail(let wishlist):
            WishlistDetailView(wishlist: wishlist)
        case .wishlistMap(let wishlist):
            WishlistMapView(wishlist: wishlist)
        }
    }
}


public struct WishlistScreen: View {
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.snackbar) var snackbar
    @Environment(WishlistEnvironment.self) var wishlistEnvironment
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    
    @State var showCreateWishlist: Bool = false
    @State var updatedProperty: PropertyData?

    public init() {}
    
    var wishlists: [Wishlist] {
        wishlistEnvironment.currentWishlists
    }
    
    public var body: some View {
        @Bindable var wishlistEnvironment = wishlistEnvironment
        VStack(space: .spaceXLarge) {
            if wishlists.count > 0 {
                WishlistListView(wishlists: wishlists)
            } else { // Show Create Your First Wishlist View
                CreateYourFirstWishlist(showCreateWishlist: $showCreateWishlist)
            }
            
            if !wishlistEnvironment.mostLovedProperties.isEmpty {
                mostLovedProperties()
            }
        }
        .padding(.top, .space.demiXLarge)
        .appMargin()
        .scaffold(
            largeTitle: WishlistLocalizable.wishlistsPageTitle.localizedString,
            actions: [
                .icon(.system(type: .plus), action: {
                    self.showCreateWishlist.toggle()
                })
            ]
        )
        .refreshable {
            await refreshWishlist(fullRefresh: true)
        }
        .navigationDestination(for: WishlistNavigation.self) { $0.view }
        .hideBonvoyTabBar()
        .task {
            await refreshWishlist()
        }
        .sheet(isPresented: $showCreateWishlist) {
            NavigationStack {
                WishlistModifiyView()
            }
        }
        .sheet(item: $updatedProperty) { property in
            NavigationStack {
                WishlistAddPropertyView(property: property) { message in
                    if let message: String, !message.isEmpty {
                        snackbar.show(message: message, style: .standard, actions: [
                            .dismiss,
                            .button(title: WishlistScreen.WishlistLocalizable.toastChangeCTAButtonTitle.localizedString, action: {
                                self.updatedProperty = property
                            })
                        ])
                    }
                }
            }
        }
    }
    
    @MainActor
    func refreshWishlist(fullRefresh: Bool = false) async {
        do {
            try await wishlistEnvironment.handleWishlistFetch()
            await wishlistEnvironment.fetchMostLovedProperties(ids: wishlistEnvironment.loadMostLovedProperties())
        } catch {
            print("Error fetching wishlist: \(error)")
        }
    }
    
    var currentFavoriteIds: [String] {
        wishlistEnvironment.currentWishlists
            .flatMap { $0.properties }
            .map(\.id)
    }
    
    func isFavorite(property: PropertyData) -> Bool {
        return currentFavoriteIds.contains(property.id)
    }
    
    func mostLovedProperties() -> some View {
        VStack(alignment: .leading) {
            Text(WishlistLocalizable.mostLovedPropertyHeader)
                .textStyle(.overline)
                .textCase(.uppercase)
                .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                .accessibilityIdentifier("mostLovedPropertyHeader")
            
            ScrollableHStack(type: .fixedWidthLarge) {
                ForEach(wishlistEnvironment.mostLovedProperties) { property in
                    PropertySmallVerticalCard(property: property) {
                        SquareButton(icon: .system(type:  isFavorite(property: property) ? .heart_filled: .heart_outline), isSizeSmall: true, inverse: false) {
                            self.updatedProperty = property
                        }
                        .padding(8)
                        .accessibilityIdentifier("wishlistPropertyFavoriteButton")
                    }
                    .aspectRatio(3/4, contentMode: .fit)
                    .containerRelativeFrame(.horizontal, count: 2, span: 1, spacing: SpaceToken.spaceLarge.size)
                    .onTapGesture {
                        loyaltyEnvironment.navigateToHotelDetail(with: property.id)
                    }
                }
            }
            .accessibilityIdentifier("wishlistPropertyScrollView")
        }
    }
}



struct CreateYourFirstWishlist: View {
    @Environment(\.colorTheme) var colorTheme
    @Binding var showCreateWishlist: Bool
    
    var body: some View {
        StandardCard(cardType: .type8) {
            VStack(alignment: .center, space: .demiXLarge) {
                
                Image(icon: .system(type: .heart_filled))
                    .resizable()
                    .renderingMode(.template)
                    .frame(width: 48, height: 48)
                    .foregroundStyle(colorTheme.backgroundColor.actionTertiary.colorValue)
                    .accessibilityIdentifier("createWishlistIcon")
                
                VStack(alignment: .center, space: .spaceMedium) {
                    Text(WishlistScreen.WishlistLocalizable.emptyWishlistsTitle)
                        .textStyle(.subtitleLarge)
                        .accessibilityIdentifier("createWishlistTitle")
                    Text(WishlistScreen.WishlistLocalizable.emptyWishlistsBody)
                        .textStyle(.bodySmall)
                        .multilineTextAlignment(.center)
                        .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                        .fixedSize(horizontal: false, vertical: true)
                        .accessibilityIdentifier("createWishlistBody")
                }
                PrimaryButton(WishlistScreen.WishlistLocalizable.createWishlistCTALabel, type: .small) {
                    showCreateWishlist.toggle()
                }
                .accessibilityIdentifier("createWishlistButton")
            }
            .padding(with: .demiXLarge)
        }
    }
}

extension WishlistScreen {
    
    struct WishlistLocalizable {
    
        static var wishlistsPageTitle: LocalizedStringResource {
            .init(
                "wishlists_title",
                defaultValue: "Wishlists",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists page title"
            )
        }
        
        static var mostLovedPropertyHeader: LocalizedStringResource {
            .init(
                "wishlists_most_loved_properties_header",
                defaultValue: "Most Loved Properties",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists Most Loved Properties header"
            )
        }
        
        static var emptyWishlistsTitle: LocalizedStringResource {
            .init(
                "wishlists_empty_wishlists_title",
                defaultValue: "Create your first wishlist",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists empty wishlists title"
            )
        }
        
        static var emptyWishlistsBody: LocalizedStringResource {
            .init(
                "wishlists_empty_wishlists_body",
                defaultValue: "As you search, tap the heart icon to save your favorite hotels to a wishlist.",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists empty wishlists body"
            )
        }
        
        static var createWishlistCTALabel: LocalizedStringResource {
            .init(
                "wishlists_create_wishlist_cta_label",
                defaultValue: "Create Wishlist",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists Create Wishlist CTA Label"
            )
        }
        
        static var renameWishlistLabel: LocalizedStringResource {
            .init(
                "wishlists_rename_label",
                defaultValue: "Rename",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists Rename Label"
            )
        }
        
        static var saveWishlistButton: LocalizedStringResource {
            .init(
                "wishlists_save_button",
                defaultValue: "Save",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists Save button"
            )
        }
        
        static var wishlistInputPlaceholder: LocalizedStringResource {
            .init(
                "wishlists_input_placeholder",
                defaultValue: "Name",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists input placeholder"
            )
        }
        
        static var actionSheetTitle: LocalizedStringResource {
            .init(
                "wishlists_action_sheet_title",
                defaultValue: "Wishlist Options",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists Action Sheet title"
            )
        }
        
        static var actionSheetRename: LocalizedStringResource {
            .init(
                "wishlists_action_sheet_rename",
                defaultValue: "Rename",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists Action Sheet Rename"
            )
        }
        
        static var actionSheetDelete: LocalizedStringResource {
            .init(
                "wishlists_action_sheet_delete",
                defaultValue: "Delete this List",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists Action Sheet Delete this List"
            )
        }
        
        static func alertDeleteWishlist(name: LocalizedStringResource) -> LocalizedStringResource {
            .init(
                "wishlists_alert_delete_wishlist_confirmation",
                defaultValue: "Delete \(name)?",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists - Alert Delete Wishlist Confirmation"
            )
        }
        
        static var alertCancel: LocalizedStringResource {
            .init(
                "wishlists_alert_cancel_button",
                defaultValue: "Cancel",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists - Alert Cancel Button"
            )
        }
        
        static var alertDelete: LocalizedStringResource {
            .init(
                "wishlists_alert_delete_button",
                defaultValue: "Delete",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists - Alert Delete Button"
            )
        }
        
        static var alertMessage: LocalizedStringResource {
            .init(
                "wishlists_alert_message",
                defaultValue: "Your wishlist and all properties saved to this wishlist will be removed.",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists - Alert Message"
            )
        }
        
        static var emptyWishlistText: LocalizedStringResource {
            .init(
                "wishlists_empty_wishlist_text",
                defaultValue: "Ready to add hotels to this wishlist?",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists - Empty Wishlist text"
            )
        }
        
        static var startBrowsingButtonLabel: LocalizedStringResource {
            .init(
                "wishlists_start_browsing_button_label",
                defaultValue: "Start Browsing",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists - Start Browsing button label"
            )
        }
        
        static var saveToWishlistTitle: LocalizedStringResource {
            .init(
                "wishlists_save_to_title",
                defaultValue: "Save To",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists - Save To title"
            )
        }
        
        static var saveToWishlistDoneButton: LocalizedStringResource {
            .init(
                "wishlists_save_to_done_button",
                defaultValue: "Done",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlists - Done button"
            )
        }
        
        static var toastPropertySavedToMessageTitle: LocalizedStringResource {
            .init(
                "wishlists_name_and_property_saved_success_toast_message_text",
                defaultValue: "%@ saved to %@",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Text to display on toast after successful saving to wishlist."
            )
        }
        
        static var toastChangeCTAButtonTitle: LocalizedStringResource {
            .init(
                "wishlist_property_saved_success_toast_cta_button_title",
                defaultValue: "Change",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Button title to display on toast after successful saving and removing from wishlist."
            )
        }
        
        static var viewDetails: LocalizedStringResource {
            .init(
                "wishlist_menu_view_detail_text",
                defaultValue: "View Details",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Wishlist menu View Details Title"
            )
        }
        
        static var recentlyViewedShareHeaderText: LocalizedStringResource {
            .init(
                "recently_viewed_property_share_header_text",
                defaultValue: "Check out this amazing hotel in %@",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Share recently viewed header text."
            )
        }
        
        static var recentlyViewedShareText: LocalizedStringResource {
            .init(
                "recently_viewed_property_share_text",
                defaultValue: "Check out this amazing hotel",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Share recently viewed header text."
            )
        }
        
        static var wishlistDetailsMapViewButtonTitle: LocalizedStringResource {
            .init(
                "wishlist_details_map_view_button_title",
                defaultValue: "Map View",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the button to navigate to wishlist map view on wishlist details page."
            )
        }
        
        static var wishlistMapListViewButtonTitle: LocalizedStringResource {
            .init(
                "wishlist_map_list_view_button_title",
                defaultValue: "List View",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the button to navigate back to wishlist details page on wishlist map view."
            )
        }
        
        static var wishlistMapFiltersTitleLabel: LocalizedStringResource {
            .init(
                "wishlist_map_filters_title_label",
                defaultValue: "Filters",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the map filters modal view."
            )
        }
        
        static var wishlistMapFilterHotelTypeCTAButtonTitle: LocalizedStringResource {
            .init(
                "search_filter_clear_button",
                defaultValue: "Clear all",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Clear All"
            )
        }
        
        static var wishlistMapFiltersHotelTypeTitleLabel: LocalizedStringResource {
            .init(
                "wishlist_map_filters_hotel_type_title_label",
                defaultValue: "Hotel Type",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The hotel type title for map filters modal view."
            )
        }
        
        // TODO: - Localization smartling
        static var wishlistMapFiltersAmenitiesSectionHeaderTitleLabel: LocalizedStringResource {
            .init(
                "‌wishlist_map_filters_amenities_section_header_title_label",
                defaultValue: "Amenities",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The amenity section title for amenities modal view"
            )
        }
        
        static var wishlistMapFiltersActivitiesSectionHeaderTitleLabel: LocalizedStringResource {
            .init(
                "wishlist_map_filters_activities_section_header_title_label",
                defaultValue: "Activities",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The actvity section title for amenities modal view"
            )
        }
        
        static var wishlistMapFiltersTransportationSectionHeaderTitleLabel: LocalizedStringResource {
            .init(
                "‌wishlist_map_filters_transportation_section_header_title_label",
                defaultValue: "Transportation",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The transportation section title for amenities modal view"
            )
        }
        
        static var wishlistMapFiltersBusinessEventsSectionHeaderTitleLabel: LocalizedStringResource {
            .init(
                "wishlist_map_filters_business_events_section_header_title_label‌",
                defaultValue: "Business & Events",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The business & events section title for amenities modal view"
            )
        }
        
        static var wishlistMapFiltersHotelTypeResortTitleLabel: LocalizedStringResource {
            .init(
                "wishlist_map_filters_hotel_type_resort_title_label",
                defaultValue: "Resort",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The hotel type title for map filters modal view selection."
            )
        }
        
        static var wishlistMapFiltersHotelTypeExtendedStayTitleLabel: LocalizedStringResource {
            .init(
                "wishlist_map_filters_hotel_type_extended_stay_title_label",
                defaultValue: "Extended Stay",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The hotel type title for map filters modal view selection."
            )
        }
        
        static var wishlistMapFiltersHotelTypeNewHotelTitleLabel: LocalizedStringResource {
            .init(
                "wishlist_map_filters_hotel_type_new_hotel_title_label",
                defaultValue: "New Hotel",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The hotel type title for map filters modal view selection."
            )
        }
        
        static var wishlistAmenityPoolLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_pool_label",
                defaultValue: "Pool",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the pool amenity."
            )
        }
        
        static var wishlistAmenityKitchenLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_kitchen_label",
                defaultValue: "Kitchen",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the kitchen amenity."
            )
        }
        
        static var wishlistAmenityPetsLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_pets_label",
                defaultValue: "Pets Welcome",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the pets welcome amenity."
            )
        }
        
        static var wishlistAmenityAirportShuttleLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_airportshuttle_label",
                defaultValue: "Airport Shuttle",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the airport shuttle amenity."
            )
        }
        
        static var wishlistAmenityFamilyLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_family_label",
                defaultValue: "Family Friendly",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the family friendly amenity."
            )
        }
        
        static var wishlistAmenityFitnessLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_fitness_label",
                defaultValue: "Fitness Center",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the fitness amenity."
            )
        }
        
        static var wishlistAmenityMobileKeyLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_mobile_key_label",
                defaultValue: "Mobile Key",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the mobile key amenity."
            )
        }
        
        static var wishlistAmenityBusinessCenterLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_business_center_label",
                defaultValue: "Business Center",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the business center amenity."
            )
        }
        
        static var wishlistAmenityWeddingPlannerLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_wedding_planer_label",
                defaultValue: "Certified Wedding Planner",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the wedding planner amenity."
            )
        }
        
        static var wishlistAmenityParkingLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_parking_label",
                defaultValue: "Parking",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the parking amenity."
            )
        }
        
        static var wishlistAmenitySkiLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_ski_label",
                defaultValue: "Ski",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the ski amenity."
            )
        }
        static var wishlistAmenityInternetLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_internet_label",
                defaultValue: "High-speed Internet",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the internet amenity."
            )
        }
        static var wishlistAmenityMeetingPlannerLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_meeting_planner_label",
                defaultValue: "Certified Meeting Planner",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the certified meeting planner amenity."
            )
        }
        static var wishlistAmenityRoomServiceLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_room_service_label",
                defaultValue: "Room Service",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the certified meeting planner amenity."
            )
        }
        
        static var wishlistAmenityAllInclusiveLabel: LocalizedStringResource {
            .init(
                "all_inclusive_filter_label",
                defaultValue: "All-Inclusive",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the All-Inclusive amenity."
            )
        }
        
        static var wishlistAmenityBreakfastLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_breakfast_label",
                defaultValue: "Free breakfast",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the breakfast amenity."
            )
        }
        
        static var wishlistAmenityDiningLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_dining_label",
                defaultValue: "Dining",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the dining amenity."
            )
        }
        
        static var wishlistAmenitySpaLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_spa_label",
                defaultValue: "Spa",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the spa amenity."
            )
        }
        
        static var wishlistAmenityGolfLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_golf_title",
                defaultValue: "Golf",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the golf amenity."
            )
        }
        
        static var wishlistAmenityTennisLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_tennis_label",
                defaultValue: "Tennis",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the tennis amenity."
            )
        }
        
        static var wishlistAmenityCasinoLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_casino_label",
                defaultValue: "Casino",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the casino amenity."
            )
        }
        
        static var wishlistAmenityBeachLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_beach_label",
                defaultValue: "Beach",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the beach amenity."
            )
        }
        
        static var wishlistAmenityEVChargingLabel: LocalizedStringResource {
            .init(
                "wishlist_amenity_ev_label",
                defaultValue: "EV Charging",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The title for the ev charging amenity."
            )
        }
        
        static var wishlistMapFiltersShowFilterResultsCtaTitle: LocalizedStringResource {
            .init(
                "wishlist_map_filters_show_filter_results_cta_title",
                defaultValue: "Show %@ Results",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "The hotel type title for map filters modal view selection."
            )
        }
        
        static var wishlistMapFiltersNoResultsFoundCtaTitle: LocalizedStringResource {
            .init(
                "wishlist_map_filters_no_results_found_cta_title",
                defaultValue: "No results found",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "CTA title for when no results are found."
            )
        }
        
        static var wishlistInvalidName: LocalizedStringResource {
            .init(
                "wishlist_invalid_name_error",
                defaultValue: "Must be between 2 and 50 characters.",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "errors for invalid wishlist name."
            )
        }
        
        static var wishlistExsitedName: LocalizedStringResource {
            .init(
                "wishlist_existed_name_error",
                defaultValue: "This name already exists.",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "errors for same wishlist name."
            )
        }
    }
}

#Preview(traits: .loyalty, .english, .wishlist) {
    NavigationStack {
        WishlistScreen()
    }
}
