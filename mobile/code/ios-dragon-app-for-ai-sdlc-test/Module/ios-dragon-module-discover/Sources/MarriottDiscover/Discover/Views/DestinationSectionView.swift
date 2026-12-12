//
//  DestinationSectionView.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/18.
//  

import SwiftUI
import CommonUI
import MBoxes

struct DestinationSectionTitle: PreferenceKey {
    static func reduce(value: inout LocalizedStringResource?, nextValue: () -> LocalizedStringResource?) {
        value = nextValue()
    }
}

extension View {
    @ViewBuilder
    func destinationSectionTitle(_ title: LocalizedStringResource?) -> some View {
        preference(key: DestinationSectionTitle.self, value: title)
    }
}

struct DestinationSectionView<Data, ID, Content>: View where Content: View, Data : RandomAccessCollection, ID : Hashable {
    let data: Data
    let id: KeyPath<Data.Element, ID>
    let content: (Data.Element) -> Content
    
    var element: Data.Element? {
        if index < data.endIndex {
            return data[index]
        } else {
            return nil
        }
    }
    @State var title: LocalizedStringResource = .Discover.destinationTitle
    @State var index: Data.Index

    init(_ data: Data, id: KeyPath<Data.Element, ID>, @ViewBuilder content: @escaping (Data.Element) -> Content) {
        self.data = data
        self.id = id
        self.content = content
        
        self.index = data.startIndex
    }
    
    var body: some View {
        Group {
            if let element {
                content(element)
                    .id(element[keyPath: id])
            }
        }
        .onPreferenceChange(DestinationSectionTitle.self) { newTitle in
            guard let newTitle, !newTitle.toString().isEmpty  else {
                title = .Discover.destinationTitle
                return
            }
            title = newTitle
        }
        .safeAreaInset(edge: .top) {
            HStack {
                Text(title)
                    .lineLimit(1)
                    .textStyle(.subtitleMedium)
                Spacer()
                if 1 < data.count {
                    TertiaryButton(
                        LocalizedStringResource.Discover.shiftDestination,
                        type: .rightIcon(icon: .loyalty(type: .renew)),
                        action: {
                            let nextIndex = data.index(after: index)
                            withAnimation {
                                index = nextIndex == data.endIndex ? data.startIndex : nextIndex
                            }
                        }
                    )
                    .frame(width: 87, height: 32)
                    .border(
                        .theme.text.defaultInverse,
                        borderStyle: .borderStyleSolid,
                        borderWidth: .borderWidthThin,
                        borderRadius: .borderRadiusCircle(radius: 32)
                    )
                }
            }
            .foregroundStyle(.theme.text.defaultInverse)
            .background(alignment: .top) {
                ThemeStyle.theme.gradientOverlay.default
                    .rotationEffect(.degrees(180))
                    .frame(height: 100)
                    .ignoresSafeArea()
            }
            .padding(.bottom, .space.demiLarge)
        }
        .safeAreaPadding(.vertical, .space.demiXLarge)
        .background {
            ThemeStyle.loyaltyGradient.ambassador
                .ignoresSafeArea()
        }
    }
}

struct Destiantion3CardsLayout: Layout {
    let horizontalSpacing: CGFloat
    let verticalSpacing: CGFloat
    
    init(horizontalSpacing: CGFloat, verticalSpacing: CGFloat) {
        self.horizontalSpacing = horizontalSpacing
        self.verticalSpacing = verticalSpacing
    }
    
    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        guard let proposedWidth: CGFloat = proposal.width else { return .zero }
        let smallCardWidth = (proposedWidth - horizontalSpacing) * 0.5
        
        return CGSize(
            width: proposedWidth,
            height: smallCardWidth * 2 + verticalSpacing
        )
    }
    
    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        let bigCardWidth = bounds.width
        let cardHeight = (bounds.width - horizontalSpacing) * 0.5
        
        guard 3 <= subviews.count else { return }
        
        let topCard = subviews[0]
        topCard.place(
            at: CGPoint(x: bounds.origin.x, y: bounds.origin.y),
            proposal: ProposedViewSize(width: bigCardWidth, height: cardHeight)
        )
        
        let bottomLeadingCard = subviews[1]
        bottomLeadingCard.place(
            at: CGPoint(
                x: bounds.origin.x,
                y: bounds.origin.y + cardHeight + verticalSpacing
            ),
            proposal: ProposedViewSize(width: cardHeight, height: cardHeight)
        )
        
        let bottomTraillingCard = subviews[2]
        bottomTraillingCard.place(
            at: CGPoint(
                x: bounds.origin.x + cardHeight + horizontalSpacing,
                y: bounds.origin.y + cardHeight + verticalSpacing
            ),
            proposal: ProposedViewSize(width: cardHeight, height: cardHeight)
        )
    }
}

struct Destination3CardsView: View {
    let items: [DiscoverDestinationModel.Content.TopWideItem.Content]
    let onCardTapped: (DiscoverDestinationModel.Content.TopWideItem.Content) -> Void
    
    @Environment(\.analytics) var tracker
    
    var body: some View {
        Destiantion3CardsLayout(horizontalSpacing: 16, verticalSpacing: 16) {
            ForEach(Array(items.enumerated()), id: \.offset) { (offset, item) in
                DiscoverStandardLayeredCard(
                    overline: item.subTitle?.localizedStringResource,
                    title: item.title?.localizedStringResource,
                    backgroundImageURL: item.image,
                )
                .onTapGesture {
                    onCardTapped(item)
                    tracker.track(event: DiscoverAnalytics.Inspiration.merchandising(lane: Mbox.Name.CNAPP_Destination_iOS.rawValue,
                                                                                     tracking: item.tracking,
                                                                                     position: offset + 1, type: .click))
                }.trackViewAnalytics(for: .onAppear) {
                    DiscoverAnalytics.Inspiration.merchandising(lane: Mbox.Name.CNAPP_Destination_iOS.rawValue,
                                                                tracking: item.tracking,
                                                                position: offset + 1, type: .load)
                }
            }
        }
    }
}

struct Destination4CardsView: View {
    let items: [DiscoverDestinationModel.Content.GridFourItem.Content]
    let onCardTapped: (DiscoverDestinationModel.Content.GridFourItem.Content) -> Void
    
    @Environment(\.analytics) var tracker
    
    var body: some View {
        LazyVGrid(columns: [
            GridItem(.flexible(minimum: 10, maximum: .infinity), spacing: .space.large),
            GridItem(.flexible(minimum: 10, maximum: .infinity))
        ], spacing: .space.large) {
            ForEach(Array(items.enumerated()), id: \.offset) { (offset, item) in
                DiscoverStandardLayeredCard(
                    overline: item.subTitle?.localizedStringResource,
                    title: item.title?.localizedStringResource,
                    backgroundImageURL: item.image,
                )
                .aspectRatio(1, contentMode: .fit)
                .onTapGesture {
                    onCardTapped(item)
                    tracker.track(event: DiscoverAnalytics.Inspiration.merchandising(lane: Mbox.Name.CNAPP_Destination_iOS.rawValue,
                                                                                     tracking: item.tracking,
                                                                                     position: offset + 1, type: .click))
                }.trackViewAnalytics(for: .onAppear) {
                        DiscoverAnalytics.Inspiration.merchandising(lane: Mbox.Name.CNAPP_Destination_iOS.rawValue,
                                                                    tracking: item.tracking,
                                                                    position: offset + 1, type: .load)
                }
            }
        }
    }
}

struct Destination2CardsView: View {
    let item: DiscoverDestinationModel.Content.RightStackItem
    let onTagTapped: (DiscoverDestinationModel.Content.RightStackItem) -> Void
    let onCardTapped: (DiscoverDestinationModel.Content.RightStackItem.Content) -> Void
    
    @Environment(\.analytics) var tracker
    
    var body: some View {
        
        HStack(alignment: .bottom, space: .spaceLarge) {
            if let label = item.label {
                OverlayTagView(
                    icon: .hospitality(type: .location),
                    text: LocalizedStringResource.init(stringLiteral: label),
                    isFullCornerRadius: true
                )
                .frame(
                    maxWidth: .infinity,
                    maxHeight: .infinity,
                    alignment: .bottomLeading
                )
                .onTapGesture {
                    onTagTapped(item)
                    tracker.track(event: DiscoverAnalytics.Inspiration.merchandising(lane: Mbox.Name.CNAPP_Destination_iOS.rawValue,
                                                                                     tracking: item.tracking,
                                                                                     position: 1, type: .click))
                }.trackViewAnalytics(for: .onAppear) {
                    DiscoverAnalytics.Inspiration.merchandising(lane: Mbox.Name.CNAPP_Destination_iOS.rawValue,
                                                                tracking: item.tracking,
                                                                position: 1, type: .load)
                }
            } else {
                Color.clear
            }
            
            VStack(space: .spaceLarge) {
                ForEach(Array(item.content.enumerated()), id: \.offset) { (offset, it) in
                    DiscoverStandardLayeredCard(
                        title: it.title?.localizedStringResource,
                        backgroundImageURL: it.image,
                    )
                    .aspectRatio(1, contentMode: .fit)
                    .onTapGesture {
                        onCardTapped(it)
                        tracker.track(event: DiscoverAnalytics.Inspiration.merchandising(lane: Mbox.Name.CNAPP_Destination_iOS.rawValue,
                                                                                         tracking: it.tracking,
                                                                                         position: offset + 2, type: .click))
                    }.trackViewAnalytics(for: .onAppear) {
                        DiscoverAnalytics.Inspiration.merchandising(lane: Mbox.Name.CNAPP_Destination_iOS.rawValue,
                                                                    tracking: it.tracking,
                                                                    position: offset + 3, type: .load)
                    }
                }
            }
        }
        .background {
            let url = item.backgroundImage.map { url in
                // TODO: Temp solution for image loading performance
                url.appending(queryItems: [URLQueryItem(name: "imwidth", value: "800")])
            }
            
            AsyncImageView.BasicView(url) { phase in
                switch phase {
                case .success(let image):
                    image.resizable().aspectRatio(contentMode: .fill)
                default:
                    SkeletonImage()
                }
            }
            .ignoresSafeArea()
        }
    }
}


