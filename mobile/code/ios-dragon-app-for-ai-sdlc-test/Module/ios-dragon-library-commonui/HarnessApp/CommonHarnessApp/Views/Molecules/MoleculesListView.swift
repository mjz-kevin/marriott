//
//  MoleculesListView.swift
//  CommonHarnessApp
//
//  Created by Sebastian Dombrowski on 4/18/25.
//

import SwiftUI
import CommonUI

struct MoleculesListView: View {
    var body: some View {
        List {
            Section("Loyalty Gradient") {
                NavigationLink {
                    LoyaltyGradientExampleView()
                } label: {
                    Text("Loyalty Gradient")
                }
            }

            Section("Brand Selection Tile") {
                HStack {
                    BrandSelectionTile(logo: BrandLogo.stRegis)
                    BrandSelectionTile(logo: BrandLogo.stRegis, state: .selected)
                    BrandSelectionTile(logo: BrandLogo.stRegis, state: .unavailable)
                }
            }
            
            Section("Counter") {
                Counter(type: .pastPoints(label: "3500 Points Earned"))
                Counter(type: .pastAwards(label: "Gold Elite Status Achieved", icon: .loyalty(type: .elite_status)))
                Counter(type: .activePoints(points: 3500))
                Counter(type: .activeAward(label: "Free Night Award", icon: .loyalty(type: .free_night_award), count: 1))
                Counter(type: .noProgressPoints)
                Counter(type: .noProgressAward(label: "Free Night Award", icon: .loyalty(type: .free_night_award)))
            }
            
            Section("Icon Text") {
                IconText(icon: Icon.system(type: .search), text: "Lorem ipsum dolor")
                IconText(icon: Icon.system(type: .search), text: "Lorem ipsum dolor", isIconLeft: true)
                IconText(icon: Icon.system(type: .search), text: "Lorem ipsum dolor", isLarge: true)
                IconText(icon: Icon.system(type: .search), text: "Lorem ipsum dolor", isLarge: true, isIconLeft: true)
            }
            
            Section("Image Pagination") {
                ImagePagination(currentPage: 1, pageCount: 64) {}
                    .background(Color.black)
            }
            
            Section("Image Text") {
                ImageText(image: Image("MGMIcon"), heading: "Heading", label1: "January 23-26 (3 nights)", label2: "1 Room, 1 Guest", label3: "Guest Room, 1 King")
                ImageText(image: Image("MGMIcon"), heading: "Heading", label1: "January 23-26 (3 nights)", label2: "1 Room, 1 Guest", label3: "Guest Room, 1 King") {}
            }
            
            Section("Image Text Carousel Thumbnail") {
                ImageTextCarouselThumbnail(image: Image("MGMIcon"), label: "Bedroom")
                ImageTextCarouselThumbnail(image: Image("MGMIcon"), label: "Bedroom", isTextCentered: true)
                ImageTextCarouselThumbnail(image: Image("MGMIcon"), label: "Bedroom", isTextCentered: true) {}
            }
            
            Section("Member Welcome") {
                MemberWelcome(status: .member, label1: "Hello, Brittany", label2: "3 Nights • 24,000 Pts")
                MemberWelcome(status: .silver, label1: "Hello, Brittany", label2: "3 Nights • 24,000 Pts")
                MemberWelcome(status: .gold, label1: "Hello, Brittany", label2: "3 Nights • 24,000 Pts")
                MemberWelcome(status: .platinum, label1: "Hello, Brittany", label2: "3 Nights • 24,000 Pts")
                MemberWelcome(status: .titanium, label1: "Hello, Brittany", label2: "3 Nights • 24,000 Pts")
                MemberWelcome(status: .ambassador, label1: "Hello, Brittany", label2: "3 Nights • 24,000 Pts")
            }
            
            Section("Rating") {
                Rating(rating: 4.5, ratingCount: 1234)
                Rating(rating: 4.5, ratingCount: 234)
                Rating(rating: 4.5, ratingCount: 234, isBranded: false)
            }
            .environment(\.hotelBrand, .moxyHotels)
            
            Section("Search Price Type") {
                SearchPrice(priceType: .default(price: 500), description: "Taxes & Fees Included", buttonLabel: "Select Room", buttonAction: {})
                SearchPrice(priceType: .promo(price: 500, promoName: "Promo Name"), description: "Taxes & Fees Included", buttonLabel: "Select Room", buttonAction: {})
                SearchPrice(priceType: .pointsCash(price: 500, points: 4000), description: "Includes 50 USD Resort Fee", buttonLabel: "Select Room", buttonAction: {})
                SearchPrice(priceType: .unavailable(message: "Unavailable Copy"), buttonLabel: "Select Room", buttonAction: {})
                SearchPrice(priceType: .informationIcon(price: 500, action: {}), description: "Includes 33 USD fee", buttonLabel: "Select Room", buttonAction: {})
            }
            
            Section("Side by Side Text") {
                SideBySideText(text1: "Arrival Time", text2: "a-text*2", textSize: .xsmall)
                SideBySideText(text1: "a-text*1", text2: "a-text*2", textSize: .small)
                SideBySideText(text1: "a-text*1", text2: "a-text*2", textSize: .medium)
                SideBySideText(text1: "a-text*1", text2: "a-text*2", textSize: .large)
            }
        }
        .listStyle(.plain)
        .navigationTitle(Text("Molecules"))
    }
}

#Preview {
    MoleculesListView()
}
