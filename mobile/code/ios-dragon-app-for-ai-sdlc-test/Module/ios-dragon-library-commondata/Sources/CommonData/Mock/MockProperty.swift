//
//  MockProperty.swift
//  CommonData
//
//  Created by Paul Kim on 6/8/25.
//

import Foundation

private typealias ImageData = MockProperty.Builder.ImageData

public enum MockProperty {
    
    public static var sheratonGrandLA: PropertyData {
        try! Builder()
            .property(id: "LAXGR", name: "Sheraton Grand Los Angeles")
            .brand(code: "SI", name: "Sheraton")
            .contact(
                address: "711 South Hope Street",
                city: "Los Angeles",
                state: "CA",
                country: "USA",
                countryCode: "US",
                postalCode: "90017",
                phones: ["+18882362427", "+12134884110", "+12134883500"]
            )
            .currency("USD")
            .timezone(gmtOffset: "-08:00")
            .openingDate("1999-01-01")
            .newProperty(false)
            .maxNumberInRooms(4)
            .mobileKey(true)
            .bookable(true)
            .spa(true)
            .golf(true)
            .fitness(true)
            .searchFacets(["restaurant-on-site", "fitness-center", "business-center", "internet", "room-service", "pet-friendly", "parking", "certified-meeting-planner", "meeting-space"])
            .hotelViewImages {
                ImageData(
                    name: "laxgr-exterior-7467",
                    title: "Exterior",
                    caption: "Situated in the Financial District, our hotel is near LA must-sees, including Staples Center, Dodger Stadium, Koreatown, the Fashion District and Little Tokyo.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-exterior-7467:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-exterior-7467:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-exterior-7467:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-exterior-7467:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-exterior-7467:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "laxgr-exterior-0607",
                    title: "Exterior",
                    caption: "No matter the reason for your stay in Los Angeles, you'll find that our upscale downtown hotel meets your needs.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0607-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0607-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0607-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0607-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0607-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-entrance-7459",
                    title: "Entrance",
                    caption: "Sheraton Grand Los Angeles is ideally situated in downtown LA and boasts the best in service, making it perfect for business and leisure travelers alike.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-entrance-7459-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-entrance-7459-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-entrance-7459-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-entrance-7459-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-entrance-7459-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-exterior-0608",
                    title: "Entrance - Mall Side",
                    caption: "Sheraton Grand Los Angeles caters to families and solo travelers, thanks to its excellent downtown location, variety of services and helpful amenities.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0608-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0608-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0608-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0608-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0608-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-lobby-4541",
                    title: "Entrance",
                    caption: "From the moment you step through our downtown hotel's front doors, you'll be impressed by our stunning accommodations and impeccable service.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4541-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4541-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4541-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4541-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4541-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-lobby-4552",
                    title: "Front Desk",
                    caption: "Check in quickly and with ease in our modern lobby so that your vacation or business trip in Los Angeles gets off to a fabulous start.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4552-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4552-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4552-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4552-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4552-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-lobby-4549",
                    title: "Lobby - Seating",
                    caption: "Spend time with friends and colleagues in our upscale lobby. It's the perfect place to wait for your group or catch up on your reading before a day out in Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4549-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4549-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4549-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4549-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4549-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "si-laxgr-lobby-14-14101",
                    title: "Lobby",
                    caption: "Our modern, welcoming lobby will immerse you in the DTLA community. Offering the opportunity to relax, work, and recharge.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-lobby-14-14101:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-lobby-14-14101:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-lobby-14-14101:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-lobby-14-14101:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-lobby-14-14101:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "si-laxgr-welcome-39982",
                    title: "Welcome to Sheraton Grand Los Angeles",
                    caption: "Enjoy your stay at Sheraton Grand and arrive in style at our sun drenched lobby.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-welcome-39982:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-welcome-39982:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-welcome-39982:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-welcome-39982:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-welcome-39982:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "laxgr-lobby-4542",
                    title: "Lobby",
                    caption: "Lobby",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4542-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4542-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4542-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4542-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-lobby-4542-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-casual-4544",
                    title: "Outdoor Deck - Seating",
                    caption: "Outdoor Deck - Seating",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-casual-4544-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-casual-4544-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-casual-4544-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-casual-4544-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-casual-4544-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-deck-4548",
                    title: "Outdoor Deck - Cabana",
                    caption: "Spend time on our deck in one of our luxurious private cabanas, which is perfect for spending time with friends or family in Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-deck-4548-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-deck-4548-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-deck-4548-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-deck-4548-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-deck-4548-hor-wide.jpg"
                    ]
                )
            }
            .suiteImages {
                ImageData(
                    name: "laxgr-king-suite-2710",
                    title: "King Suite",
                    caption: "Get the rest you need to take on a day in LA with our Sheraton Sleep Experience Beds.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-2710-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-2710-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-2710-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-2710-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-2710-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-king-suite-1021",
                    title: "King Suite with Patio",
                    caption: "Bask in the Los Angeles sunshine from the comfort of your spacious patio, where a table and chairs make it possible to dine al fresco.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-1021-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-1021-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-1021-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-1021-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-1021-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "si-laxgr-parlor-king-suite-74-39121",
                    title: "Parlor King Suite",
                    caption: "A large purple sectional, other upholstered armchairs and a separate sleeping area will ensure that you have all the space you need during your stay in Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-parlor-king-suite-74-39121:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-parlor-king-suite-74-39121:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-parlor-king-suite-74-39121:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-parlor-king-suite-74-39121:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-parlor-king-suite-74-39121:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "laxgr-suite-0603",
                    title: "King Suite",
                    caption: "Plug in your laptop at our King Suite's work desk, and take advantage of high-speed Wifi to stay productive outside of the office.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-0603-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-0603-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-0603-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-0603-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-0603-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-suite-livingarea-1024",
                    title: "King Suite Living Area",
                    caption: "Enjoy the amazing city view of the King Suite Guestroom.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-livingarea-1024-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-livingarea-1024-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-livingarea-1024-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-livingarea-1024-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-livingarea-1024-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-king-suite-living-1022",
                    title: "King Suite - Living Space",
                    caption: "Enjoy a separate spacious living space in the King Suite.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-living-1022-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-living-1022-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-living-1022-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-living-1022-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-living-1022-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-king-suite-livingarea-2711",
                    title: "King Suite - Living Area",
                    caption: "Feel at home in our King Suite living area.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-livingarea-2711-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-livingarea-2711-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-livingarea-2711-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-livingarea-2711-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-suite-livingarea-2711-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-suite-1578",
                    title: "Parlor King Suite",
                    caption: "Stretch out and make yourself at home in the lavish living area of our downtown hotel's upscale Suite.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-1578-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-1578-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-1578-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-1578-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-suite-1578-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-parlor-suite-3284",
                    title: "Parlor King Suite",
                    caption: "A large purple sectional, other upholstered armchairs and a separate sleeping area will ensure that you have all the space you need during your stay in Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-parlor-suite-3284-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-parlor-suite-3284-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-parlor-suite-3284-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-parlor-suite-3284-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-parlor-suite-3284-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-parlor-suite-3285",
                    title: "Parlor Suite - City View",
                    caption: "Gaze out over downtown Los Angeles from the comfort of your Parlor Suite and enjoy a lovely evening in.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-parlor-suite-3285-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-parlor-suite-3285-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-parlor-suite-3285-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-parlor-suite-3285-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-parlor-suite-3285-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-guestbathroom-1020",
                    title: "Sutie Bathroom - Shower-Tub",
                    caption: "Refresh yourself in our guest bathroom, featuring a gleaming marble vanity, plenty of plush towels and a host of high-end amenities.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guestbathroom-1020-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guestbathroom-1020-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guestbathroom-1020-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guestbathroom-1020-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guestbathroom-1020-hor-wide.jpg"
                    ]
                )
            }
            .guestRoomImages {
                ImageData(
                    name: "si-laxgr-deluxe-king-guest-room-7-38435",
                    title: "Deluxe King Guest Room City View",
                    caption: "Elegant décor, a plush king bed, a flat-screen TV and a view of downtown will help ensure that you have a pleasant stay in Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-deluxe-king-guest-room-7-38435:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-deluxe-king-guest-room-7-38435:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-deluxe-king-guest-room-7-38435:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-deluxe-king-guest-room-7-38435:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-deluxe-king-guest-room-7-38435:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "si-laxgr-deluxe-queen-7-31838",
                    title: "Deluxe Queen/Queen Guest Room City View",
                    caption: "Travel to Los Angeles with friends, family or colleagues, and reserve a queen/queen guest room, which provides two beds for all the space and comfort you deserve.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-deluxe-queen-7-31838:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-deluxe-queen-7-31838:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-deluxe-queen-7-31838:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-deluxe-queen-7-31838:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-deluxe-queen-7-31838:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "laxgr-queen-guestroom-2713",
                    title: "Queen/Queen Guest Room",
                    caption: "Spacious queen/queen guest rooms provide ample space and comfort for all travelers.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-guestroom-2713-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-guestroom-2713-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-guestroom-2713-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-guestroom-2713-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-guestroom-2713-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-king-guestroom-1023",
                    title: "King Guest Room - Patio",
                    caption: "Elegant décor, a plush king-size bed and a flat-screen TV ensure a relaxing stay.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-guestroom-1023-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-guestroom-1023-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-guestroom-1023-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-guestroom-1023-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-guestroom-1023-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-queen-guestroom-2712",
                    title: "Queen Guest Room - Murphy Bed",
                    caption: "Sink into the plush bedding and crisp linens on our murphy bed and never have to sacrifice space",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-guestroom-2712-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-guestroom-2712-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-guestroom-2712-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-guestroom-2712-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-guestroom-2712-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-guest-room-0610",
                    title: "King Guest Room",
                    caption: "Catch up on your favorite television shows or settle in for a good night's sleep in the comfort of your spacious king guest room.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-0610-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-0610-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-0610-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-0610-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-0610-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "si-cnssi-studio-1-king-lagoon--27732",
                    title: "Studio, 1 King, Lagoon view",
                    caption: "Featuring expansive views of our sparkling blue lagoons, a spacious lounge area and private balcony, your Studio is one of the largest rooms in the resort.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-cnssi-studio-1-king-lagoon--27732:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-cnssi-studio-1-king-lagoon--27732:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-cnssi-studio-1-king-lagoon--27732:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-cnssi-studio-1-king-lagoon--27732:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-cnssi-studio-1-king-lagoon--27732:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "laxgr-king-guestroom-2709",
                    title: "King Corner Guest Room",
                    caption: "Soak up the Los Angeles skyline from all angels in a King Corner guest room",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-guestroom-2709-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-guestroom-2709-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-guestroom-2709-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-guestroom-2709-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-king-guestroom-2709-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-standard-1582",
                    title: "Queen/Queen Guest Room - City View",
                    caption: "Travel to Los Angeles with friends, family or colleagues, and reserve a queen/queen guest room, which provides two beds for all the space and comfort you deserve.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-standard-1582-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-standard-1582-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-standard-1582-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-standard-1582-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-standard-1582-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-queen-corner-view-1019",
                    title: "Queen/Queen Corner Guest Room",
                    caption: "Travel to Los Angeles with friends, family or colleagues, and reserve a queen/queen corner guest room, which provides two beds for all the space and comfort you deserve.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-corner-view-1019-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-corner-view-1019-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-corner-view-1019-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-corner-view-1019-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-queen-corner-view-1019-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-guest-room-0612",
                    title: "Queen/Queen Guest Room",
                    caption: "Crisp white linens, plush pillows and views of Los Angeles await you in our queen/queen guest rooms.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-0612-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-0612-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-0612-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-0612-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-0612-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-bathroom-1579",
                    title: "Guest Bathroom - Shower/Tub",
                    caption: "Refresh yourself in our guest bathroom, featuring a gleaming marble vanity, plenty of plush towels and a host of high-end amenities.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bathroom-1579-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bathroom-1579-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bathroom-1579-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bathroom-1579-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bathroom-1579-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-guest-bathroom-3286",
                    title: "Accessible Guest Bathroom",
                    caption: "Be comfortable and safe no matter your needs, thanks to our spacious and well-equipped accessible guest bathrooms at our Los Angeles accommodations.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-bathroom-3286-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-bathroom-3286-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-bathroom-3286-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-bathroom-3286-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-bathroom-3286-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-guest-bathroom-3287",
                    title: "Guest Bathroom - Walk-In Shower",
                    caption: "Wash away the day when you step into our all-glass shower with the perfect water pressure and luxurious amenities.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-bathroom-3287-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-bathroom-3287-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-bathroom-3287-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-bathroom-3287-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-bathroom-3287-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-bathroom-1583",
                    title: "Accessible Bathroom",
                    caption: "Call in advance to reserve our accessible guest bathrooms, which are ADA-compliant and ensure that all travelers have a safe and pleasant stay.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bathroom-1583-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bathroom-1583-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bathroom-1583-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bathroom-1583-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bathroom-1583-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-guest-room-3282",
                    title: "Guest Room - View",
                    caption: "Look out the window of your guest room to the city streets below and get a sense for the energy of downtown Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3282-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3282-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3282-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3282-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3282-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-guest-room-3283",
                    title: "City View",
                    caption: "Marvel at the sights of the bustling downtown Los Angeles as you relax in comfort and style in our upscale city view guest room.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3283-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3283-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3283-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3283-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3283-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-guest-room-3289",
                    title: "Guest Room - View",
                    caption: "Take in stunning views of the surrounding Los Angeles area without leaving the comfort of your room.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3289-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3289-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3289-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3289-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3289-hor-wide.jpg"
                    ]
                )
            }
            .servicesImages {
                ImageData(
                    name: "si-laxgr-club-lounge-5-36795",
                    title: "Club Lounge",
                    caption: "Enjoy the beautiful DTLA skyline from our Elite Club Lounge available for Bonvoy Members only. A perfect space to plug in and answer a few emails, sip on a variety of coffee beverages, and grab a bite to eat.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-club-lounge-5-36795:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-club-lounge-5-36795:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-club-lounge-5-36795:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-club-lounge-5-36795:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-club-lounge-5-36795:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "si-laxgr--club-lounge-buffet-6-41320",
                    title: "Club Lounge Buffet",
                    caption: "Grab a complete and balanced breakfast in our Elite Club Lounge for Bonvoy members only while soaking in the views of Downtown Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr--club-lounge-buffet-6-41320:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr--club-lounge-buffet-6-41320:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr--club-lounge-buffet-6-41320:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr--club-lounge-buffet-6-41320:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr--club-lounge-buffet-6-41320:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "si-laxgr-room-service-breakfasts-29808",
                    title: "Room service breakfasts, perfected.",
                    caption: "Start your day with breakfast in bed at Sheraton Grand Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-room-service-breakfasts-29808:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-room-service-breakfasts-29808:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-room-service-breakfasts-29808:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-room-service-breakfasts-29808:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-room-service-breakfasts-29808:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "si-laxgr-bubbles-and-fruit-19220",
                    title: "Bubbles and fruit, delivered to your door.",
                    caption: "Toast to in-room champagne and fruit in Downtown Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-bubbles-and-fruit-19220:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-bubbles-and-fruit-19220:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-bubbles-and-fruit-19220:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-bubbles-and-fruit-19220:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-bubbles-and-fruit-19220:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "si-laxgr-in-room-dining-34867",
                    title: "In Room Dining with a View",
                    caption: "Take in the view of Downtown LA, all while enjoying a quiet breakfast in the comfort of your own room.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-in-room-dining-34867:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-in-room-dining-34867:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-in-room-dining-34867:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-in-room-dining-34867:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-in-room-dining-34867:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "si-laxgr-start-the-day-right-41171",
                    title: "Start the day right, from your room.",
                    caption: "Morning comfort foods, delivered to you.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-start-the-day-right-41171:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-start-the-day-right-41171:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-start-the-day-right-41171:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-start-the-day-right-41171:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-start-the-day-right-41171:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "si-laxgr-in-room-dining-13798",
                    title: "In-room dining: where mornings shine.",
                    caption: "Delicious mornings, just a call away for added comfort and convenience.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-in-room-dining-13798:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-in-room-dining-13798:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-in-room-dining-13798:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-in-room-dining-13798:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-in-room-dining-13798:Wide-Hor"
                    ]
                )
            }
            .preferredImages {
                ImageData(
                    name: "laxgr-exterior-0607",
                    title: "Exterior",
                    caption: "No matter the reason for your stay in Los Angeles, you'll find that our upscale downtown hotel meets your needs.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0607-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0607-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0607-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0607-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-exterior-0607-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-guest-room-3288",
                    title: "King Guest Room",
                    caption: "Elegant décor, a plush king bed, a flat-screen TV and a view of downtown will help ensure that you have a pleasant stay in Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3288-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3288-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3288-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3288-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-guest-room-3288-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-event-0606",
                    title: "Deck Event",
                    caption: "A large fire pit, chic cocktail tables and plenty of lush greenery make our deck a wonderful site for a sophisticated event in downtown LA.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-event-0606:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-event-0606:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-event-0606:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-event-0606:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-event-0606:Wide-Hor"
                    ]
                )
            }
            .featuresImages {
                ImageData(
                    name: "laxgr-casual-4544",
                    title: "Outdoor Deck - Seating",
                    caption: "",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-casual-4544-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-casual-4544-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-casual-4544-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-casual-4544-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-casual-4544-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-deck-4548",
                    title: "Outdoor Deck - Cabana",
                    caption: "Spend time on our deck in one of our luxurious private cabanas, which is perfect for spending time with friends or family in Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-deck-4548-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-deck-4548-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-deck-4548-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-deck-4548-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-deck-4548-hor-wide.jpg"
                    ]
                )
            }
            .fitnessImages {
                ImageData(
                    name: "laxgr-fitness-center-7460",
                    title: "Fitness Center",
                    caption: "Keep up on your exercise routine during your stay in Los Angeles in our state-of-the-art fitness center, where you'll find the latest in cardiovascular equipment and more.",
                    urls: [
                        .classic: "https://cache.marriott.com/marriottassets/marriott/LAXGR/laxgr-fitness-center-7460-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/marriottassets/marriott/LAXGR/laxgr-fitness-center-7460-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/marriottassets/marriott/LAXGR/laxgr-fitness-center-7460-hor-pano.jpg",
                        .square: "https://cache.marriott.com/marriottassets/marriott/LAXGR/laxgr-fitness-center-7460-sq.jpg",
                        .wide: "https://cache.marriott.com/marriottassets/marriott/LAXGR/laxgr-fitness-center-7460-hor-wide.jpg"
                    ]
                )
            }
            .diningImages {
                ImageData(
                    name: "laxgr-hope-bar-7465",
                    title: "Hope Street Bar",
                    caption: "Savor light bites and refreshing drinks after a busy day in downtown Los Angeles at Hope Street Bar, located in our hotel's lobby.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-hope-bar-7465-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-hope-bar-7465-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-hope-bar-7465-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-hope-bar-7465-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-hope-bar-7465-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-bar-4551",
                    title: "The District on the Bloc Bar",
                    caption: "Join us at the bar of District on the Bloc, which is the perfect place to settle in with a handcrafted cocktail or your favorite beer or fine wine.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4551-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4551-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4551-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4551-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4551-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-bar-4553",
                    title: "The District on the Bloc Bar",
                    caption: "Sample farm-to-table cuisine in downtown Los Angeles at District on the Bloc, our flagship hotel restaurant. This modern restaurant welcomes diners with a casual Southern California atmosphere.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4553-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4553-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4553-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4553-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4553-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-restaurant-4550",
                    title: "The District on the Bloc Restaurant",
                    caption: "For a truly delectable meal, indulge in an entrée prepared with only the finest and freshest ingredients at our onsite restaurant, which offers plenty of seating an old Hollywood-style vibe.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-restaurant-4550-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-restaurant-4550-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-restaurant-4550-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-restaurant-4550-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-restaurant-4550-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-dining-0611",
                    title: "Private Dining Room",
                    caption: "Your business colleagues or your friends and family will appreciate an intimate meal held in our hotel's private dining room, where impeccable service is standard.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-dining-0611-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-dining-0611-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-dining-0611-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-dining-0611-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-dining-0611-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "si-laxgr-hope-street-market-11724",
                    title: "Hope Street Market",
                    caption: "Grab a quick bite before hitting the street, from our fresh daily market filled with tasty, and healthy treats.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-hope-street-market-11724:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-hope-street-market-11724:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-hope-street-market-11724:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-hope-street-market-11724:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-hope-street-market-11724:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "laxgr-bar-4554",
                    title: "Lobby Bar",
                    caption: "Sip your favorite beverage or allow us to prepare one of our house specialties for you at our hotel's lobby bar.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4554-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4554-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4554-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4554-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-bar-4554-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "si-laxgr-wake-up-to-breakfast-39036",
                    title: "Wake up to breakfast at Sheraton Grand.",
                    caption: "Start your day with an energizing breakfast before exploring Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-wake-up-to-breakfast-39036:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-wake-up-to-breakfast-39036:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-wake-up-to-breakfast-39036:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-wake-up-to-breakfast-39036:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-wake-up-to-breakfast-39036:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "si-laxgr-breakfast-10029",
                    title: "Breakfast at Sheraton Grand",
                    caption: "Whether traveling for business or pleasure, our breakfast at Sheraton Grand Los Angeles has something perfect for all tastes.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-breakfast-10029:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-breakfast-10029:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-breakfast-10029:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-breakfast-10029:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-breakfast-10029:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "si-laxgr-fresh-mornings-13135",
                    title: "Fresh mornings, fresh flavors.",
                    caption: "Room service breakfasts, perfected.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-fresh-mornings-13135:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-fresh-mornings-13135:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-fresh-mornings-13135:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-fresh-mornings-13135:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-fresh-mornings-13135:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "si-laxgr-lobby-bar-15652",
                    title: "Sheraton Grand Lobby Bar",
                    caption: "Enjoy a cocktail and relax in our grand lobby bar in downtown Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-lobby-bar-15652:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-lobby-bar-15652:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-lobby-bar-15652:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-lobby-bar-15652:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-lobby-bar-15652:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "si-laxgr-fresh-fruit-and-champagne-33630",
                    title: "Fresh fruit and Champagne",
                    caption: "Celebrate with champagne and fresh fruit in-room.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-fresh-fruit-and-champagne-33630:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-fresh-fruit-and-champagne-33630:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-fresh-fruit-and-champagne-33630:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-fresh-fruit-and-champagne-33630:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-fresh-fruit-and-champagne-33630:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "si-laxgr-smoked-old-fashioned-31318",
                    title: "Smoked Old Fashioned",
                    caption: "Experience an extensive list of craft cocktails including an old fashioned.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-smoked-old-fashioned-31318:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-smoked-old-fashioned-31318:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-smoked-old-fashioned-31318:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-smoked-old-fashioned-31318:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/si-laxgr-smoked-old-fashioned-31318:Wide-Hor"
                    ]
                )
            }
            .eventsAndMeetingsImages {
                ImageData(
                    name: "laxgr-ballroom-4556",
                    title: "California Ballroom - Pre-Function Area",
                    caption: "California Ballroom - Pre-Function Area",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4556-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4556-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4556-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4556-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4556-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-ballroom-4546",
                    title: "California Ballroom -Theater-Style Meeting",
                    caption: "",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4546-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4546-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4546-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4546-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4546-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-ballroom-4547",
                    title: "California Ballroom - Banquet",
                    caption: "Flowers, linens and table settings can all be customized to ensure that you have the event of your dreams in our Los Angeles hotel ballroom.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4547-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4547-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4547-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4547-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-ballroom-4547-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-meeting-0613",
                    title: "Wiltern Room - Rounds Meeting",
                    caption: "High-speed internet, impeccable service and plenty of light keep attendees focused in our meeting space for your next corporate event at Sheraton Grand Los Angeles.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-meeting-0613-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-meeting-0613-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-meeting-0613-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-meeting-0613-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-meeting-0613-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-meeting-4555",
                    title: "Orpheum Room - Classroom-Style Meeting",
                    caption: "Business associates will appreciate the thought that our professional event staff puts into every detail of your function at our Los Angeles accommodations.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-meeting-4555-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-meeting-4555-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-meeting-4555-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-meeting-4555-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-meeting-4555-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-oviatt-reception-7461",
                    title: "Oviatt Reception",
                    caption: "Allow guests to mix and mingle and get to know each other in our flexible Oviatt Reception space, which offers indoor and outdoor areas depending on the weather.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-oviatt-reception-7461-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-oviatt-reception-7461-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-oviatt-reception-7461-hor-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-oviatt-reception-7461-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/LAXGR/laxgr-oviatt-reception-7461-hor-wide.jpg"
                    ]
                )
                ImageData(
                    name: "laxgr-event-0606",
                    title: "Deck Event",
                    caption: "A large fire pit, chic cocktail tables and plenty of lush greenery make our deck a wonderful site for a sophisticated event in downtown LA.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-event-0606:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-event-0606:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-event-0606:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-event-0606:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/laxgr-event-0606:Wide-Hor"
                    ]
                )
            }
            .weddingsImages {
                ImageData(
                    name: "laxgr-event-0605",
                    title: "Outdoor Deck - Wedding Ceremony",
                    caption: "Host a wedding or other special event in the pleasant Los Angeles weather on our luxurious deck, and ensure a memorable occasion that meets all your expectations.",
                    urls: [
                        .classic: "https://cache.marriott.com/marriottassets/marriott/LAXGR/laxgr-event-0605-hor-clsc.jpg",
                        .feature: "https://cache.marriott.com/marriottassets/marriott/LAXGR/laxgr-event-0605-hor-feat.jpg",
                        .pano: "https://cache.marriott.com/marriottassets/marriott/LAXGR/laxgr-event-0605-hor-pano.jpg",
                        .square: "https://cache.marriott.com/marriottassets/marriott/LAXGR/laxgr-event-0605-sq.jpg",
                        .wide: "https://cache.marriott.com/marriottassets/marriott/LAXGR/laxgr-event-0605-hor-wide.jpg"
                    ]
                )
            }
            .build()
    }
    
    public static var jwMarriottShanghai: PropertyData {
        let prop = try! Builder()
            .property(id: "SHAJW", name: "JW Marriott Hotel Shanghai at Tomorrow Square")
            .brand(code: "JW", name: "JW Marriott")
            .contact(
                address: "399 Nanjing West Road, 106",
                city: "Shanghai",
                state: "SG",
                country: "China",
                countryCode: "CN",
                postalCode: "200003",
                phones: ["+862153594969", "+862163755988"]
            )
            .currency("CNY")
            .timezone(gmtOffset: "+08:00")
            .openingDate("2003-10-01")
            .newProperty(true)
            .maxNumberInRooms(4)
            .mobileKey(true)
            .bookable(true)
            .spa(false)
            .golf(true)
            .fitness(true)
            .searchFacets(["restaurant-on-site", "fitness-center", "business-center", "internet", "room-service", "parking", "certified-meeting-planner", "meeting-space", "golf", "family-friendly", "ev-charging"])
            .hotelViewImages {
                ImageData(
                    name: "shajw-exterior-tomorrow-square",
                    title: "JW Marriott Shanghai at Tomorrow Square",
                    caption: "JW Marriott Hotel Shanghai at Tomorrow Square rises 60 stories above downtown Puxi and is located in the heart of the Shanghai commercial and shopping district.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/jw-shajw-hotel-exterior-26855:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/jw-shajw-hotel-exterior-26855:Feature-Hor", 
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/jw-shajw-hotel-exterior-26855:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/jw-shajw-hotel-exterior-26855:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/jw-shajw-hotel-exterior-26855:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "shajw-lobby-reception",
                    title: "Lobby Reception",
                    caption: "Experience luxury hospitality at our elegant lobby reception area with modern amenities and sophisticated design.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-lobby-0001-classic.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-lobby-0001-feature.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-lobby-0001-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-lobby-0001-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-lobby-0001-wide.jpg"
                    ]
                )
            }
            .guestRoomImages {
                ImageData(
                    name: "shajw-guestroom-king",
                    title: "King Guest Room",
                    caption: "Immerse yourself in our luxury rooms with spectacular city views and modern amenities.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-guestroom-king-classic.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-guestroom-king-feature.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-guestroom-king-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-guestroom-king-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-guestroom-king-wide.jpg"
                    ]
                )
            }
            .diningImages {
                ImageData(
                    name: "shajw-restaurant-dining",
                    title: "Fine Dining Restaurant", 
                    caption: "Embark on a culinary journey with authentic Chinese cuisine and contemporary specialties.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-restaurant-classic.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-restaurant-feature.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-restaurant-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-restaurant-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-restaurant-wide.jpg"
                    ]
                )
            }
            .fitnessImages {
                ImageData(
                    name: "shajw-fitness-center",
                    title: "Fitness Center",
                    caption: "Modern health club with state-of-the-art equipment and indoor/outdoor pools.",
                    urls: [
                        .classic: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-fitness-classic.jpg",
                        .feature: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-fitness-feature.jpg",
                        .pano: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-fitness-pano.jpg",
                        .square: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-fitness-sq.jpg",
                        .wide: "https://cache.marriott.com/content/dam/marriott-renditions/SHAJW/shajw-fitness-wide.jpg"
                    ]
                )
            }
            .build()
        prop.setAttributes(from: MockProperty.Attribute.jwMarriottShanghai)
        return prop
    }
    
    public static var editionShanghai: PropertyData {
        try! Builder()
            .property(id: "SHAED", name: "EDITION 上海艾迪逊酒店")
            .brand(code: "ED", name: "EDITION")
            .contact(
                address: "黄浦区京西路399号",
                city: "上海",
                state: "上海",
                country: "中国",
                countryCode: "CN",
                postalCode: "200003",
                phones: ["+862163684888"]
            )
            .currency("CNY")
            .timezone(gmtOffset: "+08:00")
            .openingDate("2024-06-01")
            .newProperty(true)
            .maxNumberInRooms(4)
            .mobileKey(true)
            .bookable(true)
            .spa(true)
            .golf(false)
            .fitness(true)
            .searchFacets(["restaurant-on-site", "fitness-center", "business-center", "internet", "room-service", "spa", "luxury", "city-center"])
            .hotelViewImages {
                ImageData(
                    name: "shaed-lobby-hero",
                    title: "EDITION Shanghai Lobby",
                    caption: "Experience luxury in the heart of Shanghai at EDITION, where contemporary design meets traditional Chinese hospitality.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/ed-lobby-classic:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/ed-lobby-feature:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/ed-lobby-pano:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/ed-lobby-square:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/ed-lobby-wide:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "shaed-exterior",
                    title: "EDITION Shanghai Exterior", 
                    caption: "A stunning architectural landmark in Shanghai's prestigious Huangpu District.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/ed-exterior-classic:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/ed-exterior-feature:Feature-Hor", 
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/ed-exterior-pano:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/ed-exterior-square:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/ed-exterior-wide:Wide-Hor"
                    ]
                )
            }
            .diningImages {
                ImageData(
                    name: "jw-california-grill-private",
                    title: "JW's California Grill - Private Dining Room",
                    caption: "Located on the 40th floor, above Shanghai's stunning skyline, the relaxed and classy setting of our private dining room offers refined lifestyle dining with seasonal, market-fresh cuisine.",
                    urls: [
                        .classic: "/content/dam/marriott-renditions/SHAJW/shajw-dining-0143-hor-clsc.jpg",
                        .feature: "/content/dam/marriott-renditions/SHAJW/shajw-dining-0143-hor-clsc.jpg",
                        .pano: "/content/dam/marriott-renditions/SHAJW/shajw-dining-0143-hor-clsc.jpg", 
                        .square: "/content/dam/marriott-renditions/SHAJW/shajw-dining-0143-hor-clsc.jpg",
                        .wide: "/content/dam/marriott-renditions/SHAJW/shajw-dining-0143-hor-clsc.jpg"
                    ]
                )
                ImageData(
                    name: "wan-hao-restaurant",
                    title: "Wan Hao Chinese Restaurant - Dining",
                    caption: "Contemporary, elegant and comfortable, Wan Hao Chinese restaurant on the 39th floor showcases fine Cantonese cuisine and contemporary market fresh Shanghainese specialties.",
                    urls: [
                        .classic: "/content/dam/marriott-renditions/SHAJW/shajw-dining-0140-hor-clsc.jpg",
                        .feature: "/content/dam/marriott-renditions/SHAJW/shajw-dining-0140-hor-clsc.jpg",
                        .pano: "/content/dam/marriott-renditions/SHAJW/shajw-dining-0140-hor-clsc.jpg", 
                        .square: "/content/dam/marriott-renditions/SHAJW/shajw-dining-0140-hor-clsc.jpg",
                        .wide: "/content/dam/marriott-renditions/SHAJW/shajw-dining-0140-hor-clsc.jpg"
                    ]
                )
                ImageData(
                    name: "lobby-lounge",
                    title: "Lobby Lounge",
                    caption: "The 38th Lobby Lounge commands a stunning panoramic view of the city. This is the ideal venue to enjoy classic drinks, exquisite snacks, and afternoon tea or simply watch the world go by.",
                    urls: [
                        .classic: "/is/image/marriotts7prod/jw-shajw-lobby-lounge-16209:Classic-Hor",
                        .feature: "/is/image/marriotts7prod/jw-shajw-lobby-lounge-16209:Classic-Hor",
                        .pano: "/is/image/marriotts7prod/jw-shajw-lobby-lounge-16209:Classic-Hor", 
                        .square: "/is/image/marriotts7prod/jw-shajw-lobby-lounge-16209:Classic-Hor",
                        .wide: "/is/image/marriotts7prod/jw-shajw-lobby-lounge-16209:Classic-Hor"
                    ]
                )
                ImageData(
                    name: "marriott-cafe",
                    title: "Marriott Cafe",
                    caption: "Marriott Café on the 38th floor features international casual dining, serving elaborate buffets throughout the day, as well as an extensive a la carte menu.",
                    urls: [
                        .classic: "/content/dam/marriott-renditions/SHAJW/shajw-cafe-0134-hor-clsc.jpg",
                        .feature: "/content/dam/marriott-renditions/SHAJW/shajw-cafe-0134-hor-clsc.jpg",
                        .pano: "/content/dam/marriott-renditions/SHAJW/shajw-cafe-0134-hor-clsc.jpg", 
                        .square: "/content/dam/marriott-renditions/SHAJW/shajw-cafe-0134-hor-clsc.jpg",
                        .wide: "/content/dam/marriott-renditions/SHAJW/shajw-cafe-0134-hor-clsc.jpg"
                    ]
                )
            }
            .guestRoomImages {
                ImageData(
                    name: "shaed-suite",
                    title: "Executive Suite",
                    caption: "Spacious suites with panoramic city views and contemporary luxury amenities.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/ed-suite-classic:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/ed-suite-feature:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/ed-suite-pano:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/ed-suite-square:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/ed-suite-wide:Wide-Hor"
                    ]
                )
            }
            .fitnessImages {
                ImageData(
                    name: "shaed-fitness",
                    title: "24-Hour Fitness Center",
                    caption: "State-of-the-art fitness facility with the latest equipment and personal training services.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/ed-fitness-classic:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/ed-fitness-feature:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/ed-fitness-pano:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/ed-fitness-square:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/ed-fitness-wide:Wide-Hor"
                    ]
                )
            }
            .spaImages {
                ImageData(
                    name: "shaed-spa",
                    title: "EDITION Spa",
                    caption: "Indulgent spa treatments combining traditional Chinese wellness with modern luxury.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/ed-spa-classic:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/ed-spa-feature:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/ed-spa-pano:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/ed-spa-square:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/ed-spa-wide:Wide-Hor"
                    ]
                )
            }
            .featuresImages {
                ImageData(
                    name: "shaed-palm-island",
                    title: "Palm Island Views",
                    caption: "Stunning views of the tropical palm island landscape from premium suites.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/ed-palm-classic:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/ed-palm-feature:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/ed-palm-pano:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/ed-palm-square:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/ed-palm-wide:Wide-Hor"
                    ]
                )
                ImageData(
                    name: "shaed-beach-access",
                    title: "Beach Access",
                    caption: "Direct access to pristine beach areas with exclusive amenities.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/ed-beach-classic:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/ed-beach-feature:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/ed-beach-pano:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/ed-beach-square:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/ed-beach-wide:Wide-Hor"
                    ]
                )
            }
            .activitiesImages {
                ImageData(
                    name: "shaed-convention",
                    title: "Convention Center",
                    caption: "State-of-the-art convention facilities for business events and conferences.",
                    urls: [
                        .classic: "https://cache.marriott.com/is/image/marriotts7prod/ed-convention-classic:Classic-Hor",
                        .feature: "https://cache.marriott.com/is/image/marriotts7prod/ed-convention-feature:Feature-Hor",
                        .pano: "https://cache.marriott.com/is/image/marriotts7prod/ed-convention-pano:Pano-Hor",
                        .square: "https://cache.marriott.com/is/image/marriotts7prod/ed-convention-square:Square",
                        .wide: "https://cache.marriott.com/is/image/marriotts7prod/ed-convention-wide:Wide-Hor"
                    ]
                )
            }
            .build()
    }
    
    /// Get all available mock properties
    public static var all: [PropertyData] {
        [sheratonGrandLA, editionShanghai]
    }
    
    /// Get a property by ID
    public static func withId(_ id: String) -> PropertyData? {
        switch id {
        case "LAXGR": return sheratonGrandLA
        case "SHAED": return editionShanghai
        default: return nil
        }
    }

}
