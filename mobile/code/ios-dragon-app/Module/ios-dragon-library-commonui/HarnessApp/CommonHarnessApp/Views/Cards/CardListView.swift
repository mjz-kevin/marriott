//
//  ChipList.swift
//  Common
//
//  Created by Bain Kennedy on 10/23/24.
//

import SwiftUI
import CommonUI


struct CardListView: View {
    @State var expandableCardViewSelected: Bool = false
    
    var body: some View {
        List {
            Section("MobileKeyCardView") {
                MobileKeyCardView(brandImage: Image("MGMIcon"), brandColor: .mgmCollection, downloadState: .notDownloaded)
                    .frame(width: 233, height: 147)
            }
                        
            Section("AttachableCardView") {
                AttachableCardView(type: .price(price1Heading: "70,000", price1Body: "Points/Stay"), action: {})
            }
            
            Section("CenteredCardView") {
                CenteredCardView(headerText: "Subtitle", bodyText: "asdfjalsdkjf laksjdf lakj asdlkfj lasdkfjas asdfasd asdf asdf asdf asdf asd fwegr")
            }
            
            Section("CircularQuickActionCardView") {
                CircularQuickActionCardView(icon: .hospitality(type: .activity), title: "Action", type: .hotelBranded(.cityExpress))
            }
            
            Section("CreditCardLargeView") {
                CreditCardLargeView(
                    imageURL: URL(string: "https://cache.marriott.com/content/dam/marriott-digital/digital-merchandising/global/en_us/cobrand-cards/assets/pdt-cardDays-1500x1404-957961178720116.png"),
                    headlineTitle: "Earn 75,000 Points",
                    caption: "With the Bonvoy Brilliant Amex Card.\nTerms Apply"
                ) {}
            }
            
            Section("EmptyStateCardView") {
                EmptyStateCardView(bodyText: "alskdjglkasjdg alskdj laskdjf lkwef wefwe f asdflk jasdlkfj asldkjf", icon: .hospitality(type: .accessibility), buttonTitle: "Button")
            }
            
            Section("ExpandableCardView") {
                ExpandableCardView(selected: $expandableCardViewSelected, brandColor: Color.HotelBrand.marriottHotels, image: .image(image: Image("Preview/Cruise"), maxHeight: 69), subtitle: "NRP Name", priceValue: "20", priceBody: "USD / Stay", buttonType: .text(text: expandableCardViewSelected ? "Remove" :"Add"), expandedBody: "Pets up to 50 pounds at $150 per stay or $20 per night, whichever is greater.")
            }
            
            Section("HorizontalQuickActionCard") {
                HorizontalQuickActionCard(title: "You’re Earning 25% Bonus Points as a Silver Elite Member")
            }
            
            Section("ImageTileCardView") {
                ImageTileCardView(cardType: .square, image: Image("PlaceholderTableImage"), heading: "Heading")
            }
            
            Section("LoyaltyCardView") {
                LoyaltyCardView(
                    name: "Brittany",
                    memberRewardsNumber: "1526374859",
                    tier: "Member",
                    backgroundGradientColors: (
                        Color.loyaltyGradient.memberLight,
                        Color.loyaltyGradient.memberMiddle,
                        Color.loyaltyGradient.memberDark)
                )
                .frame(width: 311, height: 216)
            }
            
            Section("MobileKeyCardView") {
                MobileKeyCardView(brandImage: Image("MGMIcon"), brandColor: .mgmCollection, downloadState: .notDownloaded)
                    .frame(width: 233, height: 147)
            }
            
            Section("PastPromoCardView") {
                PastPromoCardView(
                    heading: "Unlock More: Get 2,000 bonus points, then get even more.",
                    bodyLabel: "Completed 12/31/19",
                    pointsLabel: "3500 Points Earned",
                    awardsLabel: "Gold Elite Status Achieved"
                )
            }
            
            Section("StandardLayeredCard") {
                StandardLayeredCard(type: .fullWidth) {}
            }
            
            Section("PropertyVerticalCard") {
                VerticalPropertyCardView(
                    type: .small,
                    imageResource: ImageResource(name: "PlaceholderTableImage", bundle: .main),
                    brandLogo: .marriott,
                    title: "Marriott",
                    bodyContent: "Text Body Extra Small"
                )
            }
            
            Section("SmallVerticalCardView") {
                SmallVerticalCardView(
                    tag: "Tag",
                    imageResource: ImageResource(name: "PlaceholderTableImage", bundle: .main),
                    brandLogo: .marriott,
                    title: "Marriot",
                    bodyText: Text("Body")
                )
                .environment(\.smallVerticalCardHeroAspectRatio, 164.0 / 120.0)
            }
            
        }
        .listStyle(.plain)
        .navigationTitle(Text("Cards"))
    }
}


#Preview {
    NavigationStack {
        CardListView()
    }
}
