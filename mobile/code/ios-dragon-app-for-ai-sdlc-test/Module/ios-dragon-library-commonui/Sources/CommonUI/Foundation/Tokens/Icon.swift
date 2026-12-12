//
//  Icon.swift
//  Common
//
//  Created by Bain Kennedy on 10/21/24.
//

import SwiftUI

/// Icons that were migrated over from Marriott Global app asset catalog
public enum Icon: Hashable, Sendable {
    case china(type: China)
    case hospitality(type: Hospitality)
    case socialMedia(type: SocialMedia)
    case loyalty(type: Loyalty)
    case system(type: System)
    case weather(type: Weather)
    
    /// Icon image name mapping to asset name
    var imageName: String {
        switch self {
        case .china(let type): return "china/\(type.rawValue)"
        case .hospitality(let type): return type.rawValue
        case .loyalty(let type): return type.rawValue
        case .socialMedia(let type): return type.rawValue
        case .system(let type): return type.rawValue
        case .weather(let type): return type.rawValue
        }
    }
    
    /// Icon image asset
    public var image: Image {
        switch self {
        case .china(type: let type): return Image(type.rawValue, bundle: .module)
        case .hospitality(let type): return Image(type.rawValue, bundle: .module)
        case .loyalty(let type): return Image( type.rawValue, bundle: .module)
        case .socialMedia(let type): return Image(type.rawValue, bundle: .module)
        case .system(let type): return Image(type.rawValue, bundle: .module)
        case .weather(let type): return Image(type.rawValue, bundle: .module)
        }
    }
    
    /// China specific icon category
    public enum China: String, CaseIterable, Sendable {
        case added_to_wallet
        case back_to_top
        case balcony
        case calendar_month
        case copy
        case corner
        case download
        case eye
        case image_arrow_down
        case image_arrow_up
        case locate
        case pets
        case scan
        case smoke_free
        case smoking_rooms
        case thumb_up_fill
        case thumb_up
    }
    
    /// Hospitality icon category
    public enum Hospitality: String, CaseIterable, Sendable {
        case all_inclusive = "All Inclusive"
        case wine_tasting = "Wine Tasting"
        case outdoor_grill = "Outdoor Grill"
        case mini_bar = "Mini Bar"
        case conditioner = "Conditioner"
        case upgrade_requested = "Upgrade Requested"
        case globe = "Globe"
        case vanity_kit = "Vanity Kit"
        case casino = "Casino"
        case skiing = "Skiing"
        case slippers = "Slippers"
        case high_floor = "High Floor"
        case kids_activities = "Kids Activities"
        case city = "City"
        case pool = "Pool"
        case wedding_planner = "Wedding Planner"
        case smart_tv = "Smart TV"
        case bike_share = "Bike Share"
        case fitness_center = "Fitness Center"
        case asterisk = "Asterisk"
        case capacity_chart = "Capacity Chart"
        case rollaway_crib = "Rollaway Crib"
        case concierge = "Concierge"
        case events = "Events"
        case location = "Location"
        case beach = "Beach"
        case transportation = "Transportation"
        case soap = "Soap"
        case checkin = "Checkin"
        case rollaway_bed_or_cot = "Rollaway Bed or Cot"
        case shower_cap = "Shower Cap"
        case guest_room_entertainment = "Guest Room Entertainment"
        case parking = "Parking"
        case calendar = "Calendar"
        case bar = "Bar"
        case shaving_kit = "Shaving Kit"
        case tag = "Tag"
        case clock = "Clock"
        case hangers = "Hangers"
        case towel_set = "Towel Set"
        case maid_service = "Maid Service"
        case room_ready = "Room Ready"
        case apple_wallet = "Apple Wallet"
        case upgrade_requested_left = "Upgrade Requested Left"
        case restaurant_on_site = "Restaurant On Site"
        case valet = "Valet"
        case hand_towels = "Hand Towels"
        case tennis = "Tennis"
        case wifi = "Wifi"
        case shield = "Shield"
        case resort = "Resort"
        case luggage = "Luggage"
        case sheet_set = "Sheet Set"
        case golf = "Golf"
        case luxury = "Luxury"
        case high_speed_internet = "High Speed Internet"
        case early_check_in = "Early Check-In"
        case overview = "Overview"
        case parking_package = "Parking Package"
        case robe = "Robe"
        case cart = "Cart"
        case ev_charging_station = "EV Charging Station"
        case do_not_disturb = "Do Not Disturb"
        case body_wash = "Body Wash"
        case dental_kit = "Dental Kit"
        case stay_dates = "Stay Dates"
        case plug_in_panel = "Plug-In Panel"
        case activity = "Activity"
        case family_travel = "Family Travel"
        case comb = "Comb"
        case bed = "Bed"
        case foam_pillow = "Foam Pillow"
        case new = "New"
        case extra_towels = "Extra Towels"
        case art_gallery = "Art Gallery"
        case gift = "Gift"
        case room_ready_alerts = "Room Ready Alerts"
        case dry_cleaning = "Dry Cleaning"
        case late_check_out = "Late Check Out"
        case bath_mat = "Bath Mat"
        case whirlpool_in_room = "Whirlpool In-room"
        case bath_towel = "Bath Towel"
        case alarm = "Alarm"
        case accessibility = "Accessibility"
        case whirpool_onsite = "Whirpool Onsite"
        case join_now = "Join Now"
        case free_beach_access = "Free Beach Access"
        case requests = "Requests"
        case airport = "Airport"
        case shampoo = "Shampoo"
        case ritz_kids = "Ritz Kids"
        case power_supply = "Power Supply"
        case map = "Map"
        case service_request = "Service Request"
        case iconic_landmark = "Iconic Landmark"
        case near_elevator = "Near Elevator"
        case promotion_achieved = "Promotion Achieved"
        case feather_free = "Feather-free"
        case amenities = "Amenities"
        case checkout = "Checkout"
        case current_location = "Current Location"
        case no_parking = "No Parking"
        case dining = "Dining"
        case cigar_bar = "Cigar Bar"
        case keyless_entry = "Keyless Entry"
        case chat = "Chat"
        case kitchen = "Kitchen"
        case business_center = "Business Center"
        case ramen = "Ramen"
        case fingerprint = "Fingerprint"
        case opt_out = "Opt Out"
        case wake_up_call = "Wake Up Call"
        case body_lotion = "Body Lotion"
        case edit_dates = "Edit Dates"
        case trips = "Trips"
        case washcloth = "Washcloth"
        case pet_friendly = "Pet Friendly"
        case car_rental = "Car Rental"
        case device_cast = "Device Cast"
        case breakfast = "Breakfast"
        case identification_card = "Identification Card"
        case nearby = "Nearby"
        case movie_theater = "Movie Theater"
        case laundry_services = "Laundry Services"
        case currency = "Currency"
        case blanket = "Blanket"
        case shuttle = "Shuttle"
        case meeting_space = "Meeting Space"
        case shoe_shine = "Shoe Shine"
        case make_a_green_choice = "Make A Green Choice"
        case low_floor = "Low Floor"
        case private_garden = "Private Garden"
        case homes___villas = "Homes & Villas Icon"
        case spa = "Spa"
        case feather_pillow = "Feather Pillow"
        case concierge_lounge = "Concierge Lounge"
        case universal_access = "Universal Access"
        case directions = "Directions"
        case shopping_bag = "Shopping Bag"
        case didi = "didi"
    }
    
    /// Social media icon category
    public enum SocialMedia: String, CaseIterable, Sendable {
        case vk = "VK"
        case x = "X"
        case facebook = "Facebook"
        case weibo = "Weibo"
        case whatsapp = "Whatsapp"
        case uber = "Uber"
        case pinterest = "Pinterest"
        case wechat = "WeChat"
        case instagram = "Instagram"
        case messenger = "Messenger"
        case youtube = "YouTube"
        case tiktok = "tiktok"
        case linkedin = "LinkedIn"
    }
    
    /// Loyalty icon category
    public enum Loyalty: String, CaseIterable, Sendable {
        case elite_status = "Elite Status"
        case gift_points = "Gift Points"
        case next_level_general = "Next Level General"
        case residence_club_member = "Residence Club Member"
        case mobile_check_in = "Mobile Check In"
        case extra_free_nights = "Extra Free Nights"
        case ultimate_reservation_guarantee = "Ultimate Reservation Guarantee"
        case cash_and_points = "Cash And Points"
        case lounge_access = "Lounge Access"
        case transfer_points = "Transfer Points"
        case priority_late_checkout = "Priority Late Checkout"
        case next_level_2_day = "Next Level 2 Day"
        case next_level_5_day = "Next Level 5 Day"
        case elite_night_credit = "Elite Night Credit"
        case vip = "VIP"
        case more_points_on_stays = "More Points On Stays"
        case book_direct_shield = "Book Direct Shield"
        case next_level_4_day = "Next Level 4 Day"
        case next_level_3_day = "Next Level 3 Day"
        case buy_points = "Buy Points"
        case suite_night_awards = "Suite Night Awards"
        case next_level_1_day = "Next Level 1 Day"
        case next_level_6_day = "Next Level 6 Day"
        case ambassador = "Ambassador"
        case next_level_7_day = "Next Level 7 Day"
        case lifetime = "Lifetime"
        case status = "Status"
        case your_24 = "Your 24"
        case member_rates = "Member Rates"
        case promotions_offers = "Promotions Offers"
        case fortyeight_hour_guarantee = "48-Hour Guarantee"
        case all_suite_room = "All Suite Room"
        case renew = "Renew"
        case free_night_certificates = "Free Night Certificates"
        case free_night_award = "Free Night Award"
        case donate_points = "Donate Points"
        case promotion_achieved = "Promotion Achieved"
        case points_wallet = "Points Wallet"
        case verified_rates = "Verified Rates"
        case verified = "Verified"
        case wallet_logo = "Wallet Bonvoy Logo"
        case wallet_connector = "Wallet Card Connector"
        case wallet_activity = "Wallet Activity"
        case wallet_qr_code = "Wallet QR Code"
        case gift_card_image_asset = "Gift Card Image Asset"
        case gift_card_lock = "GiftCard Lock"
        case gift_card_success_ambassador = "GiftCard Success Ambassador"
        case gift_card_success_homes_villas = "GiftCard Success Homes Villas"
        case add_gift_card = "Add GiftCard"
    }
    
    /// System icon category
    public enum System: String, CaseIterable, Sendable {
        case down_arrow = "Down Arrow"
        case arrow_drop_down = "Arrow Drop Down"
        case threed_box = "3D-Box"
        case three_sixty_image = "360-Image"
        case mail = "Mail"
        case play = "Play"
        case double_chevron_left_ = "Double Chevron-Left "
        case warning = "Warning"
        case language = "Language"
        case nav___account__active_ = "Nav - Account (Active)"
        case nav___book = "Nav - Book"
        case double_chevron_right = "Double Chevron-Right"
        case cancel = "Cancel"
        case city = "City"
        case star_half = "Star Half"
        case bell = "Bell"
        case filter = "Filter"
        case pause = "Pause"
        case nav___account_alt = "Nav - Account ALT"
        case search_list_sort = "Search List Sort"
        case lock_open = "Lock Open"
        case ocr_scan_payment = "OCR Scan Payment"
        case volume = "Volume"
        case gear = "Gear"
        case information = "Information"
        case increment_minus = "Increment Minus"
        case mute = "Mute"
        case nav___home = "Nav - Home"
        case nav___account_alt__active_ = "Nav - Account ALT (Active)"
        case print = "Print"
        case arrow_left = "Arrow-Left"
        case account = "Account"
        case lock = "Lock"
        case nav___trips = "Nav - Trips"
        case visability = "Visability"
        case plus = "Plus"
        case add_to_calendar = "Add to Calendar"
        case calendar = "Calendar"
        case phone = "Phone"
        case alert = "Alert"
        case visability_off = "Visability Off"
        case merge = "Merge"
        case collapse = "Collapse"
        case external_arrow = "External Arrow"
        case biz_chat_1 = "Biz Chat 1"
        case share_ios = "Share-iOS"
        case bell_filled = "Bell Filled"
        case chat_bot_1 = "Chat Bot 1"
        case up_arrow = "Up Arrow"
        case grid_view = "Grid View"
        case nav_home_active_ = "Nav - Home (Active)"
        case download = "Download"
        case photo_gallery = "Photo-Gallery"
        case more = "More"
        case forward = "Forward"
        case arrow_back = "Arrow Back"
        case menu = "Menu"
        case arrow_forward = "Arrow Forward"
        case add_to_wallet = "Add to Wallet"
        case check = "Check"
        case expand = "Expand"
        case star_filled = "Star Filled"
        case star_outline = "Star Outline"
        case sort = "Sort"
        case edit = "Edit"
        case delete = "Delete"
        case sign_in = "Sign In"
        case arrow_down = "Arrow-Down"
        case help = "Help"
        case list_view = "List View"
        case share = "Share"
        case arrow_up = "Arrow-Up"
        case list_view_alt_ = "List View (Alt)"
        case customer_support = "Customer Support"
        case nav_trips_active_ = "Nav - Trips (Active)"
        case add = "Add"
        case search = "Search"
        case arrow_right = "Arrow-Right"
        case heart_outline = "Heart Outline"
        case key_station = "Key Station"
        case nav_book__active_ = "Nav - Book (Active)"
        case scan = "Scan"
        case spinner = "Spinner"
        case success = "Success"
        case map_zoom = "Map Zoom"
        case heart_filled = "Heart Filled"
        case minus = "Minus"
        case smartphone = "Smartphone"
        case clear = "Clear"
        case bluetooth = "Bluetooth"
        case gift_card = "Gift Card"
        case newProperty = "newProperty"
    }
    
    /// Weather icon category
    public enum Weather: String, CaseIterable, Sendable {
        case light_showers = "Light Showers"
        case storm_lightning = "Storm-Lightning"
        case scattered_showers = "Scattered Showers"
        case snow_heavy = "Snow-Heavy"
        case snow = "Snow"
        case hail = "Hail"
        case storm_rain = "Storm-Rain"
        case partly_cloudy = "Partly Cloudy"
        case storm_day = "Storm-Day"
        case cloud_wind = "Cloud-Wind"
        case snow_medium = "Snow-Medium"
        case moon = "Moon"
        case sunny = "Sunny"
        case storm_night = "Storm-Night"
        case rain_night = "Rain-Night"
        case cloud_fog = "Cloud-Fog"
        case temperature_cold = "Temperature-Cold"
        case cloudy = "Cloudy"
        case windy = "Windy"
        case snow_night = "Snow-Night"
        case rain = "Rain"
        case cloud_hail = "Cloud-Hail"
        case tornado = "Tornado"
        case temperature_hot = "Temperature-Hot"
        case night_cloud = "Night Cloud"
        case partly_sunny = "Partly Sunny"
    }
}

// MARK: - Image Extension

public extension Image {

    enum IconSize {
        case extraSmall
        case small
        case medium
        case large
        case extraLarge
        case custom(size: CGSize)

        var value: CGSize {
            switch self {
            case .extraSmall:
                return .init(width: 12, height: 12)
            case .small:
                return .init(width: 16, height: 16)
            case .medium:
                return .init(width: 24, height: 24)
            case .large:
                return .init(width: 32, height: 32)
            case .extraLarge:
                return .init(width: 48, height: 48)
            case .custom(let size):
                return size
            }
        }
    }
    
    /// Convenience init Image with icon type. Fetches vector image from library
    /// - Parameters:
    ///   - icon: Icon; one of 5 other enums, hospitality, loyalty, socialmedia, system, and weather
    /// - Returns: Vector icon image from asset catalog
    init(icon: Icon) {
        self.init(icon.imageName, bundle: .module)
    }

    static func icon(_ icon: Icon) -> Self {
        Image(icon: icon)
    }

    static func icon(_ icon: Icon, size: IconSize, renderingMode: Image.TemplateRenderingMode = .template) -> some View {
        Self.icon(icon)
            .renderingMode(renderingMode)
            .resizable()
            .aspectRatio(contentMode: .fit)
            .frame(width: size.value.width, height: size.value.height)
    }

    @MainActor
    static func icon(_ icon: Icon, size: IconSize, color: ThemeStyleToken.Icon) -> some View {
        Self.icon(icon, size: size)
            .foregroundStyle(ThemeStyle(token: color))
    }

}

// MARK: - Icon Preview View
#Preview("Icons") {
    VStack {
            HStack {
                ForEach(Icon.China.allCases, id: \.rawValue) { icon in
                    VStack {
                        Image.icon(Icon.china(type: icon))
                            .resizable()
                            .frame(width: 16, height: 16)
                    }
                }
            }
        Image(icon: .loyalty(type: .ambassador))
//        Image(icon: .weather(type: .cloud_fog))
//            .renderingMode(.template)
//            .resizable()
//            .frame(width: 100, height: 100)
        Image.icon(.socialMedia(type: .facebook), size: .large, color: .gold)
    }
    .tint(.red)
}
