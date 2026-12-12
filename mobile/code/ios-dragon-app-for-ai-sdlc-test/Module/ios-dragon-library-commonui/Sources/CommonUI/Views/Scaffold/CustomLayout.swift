//
//  CustomLayout.swift
//  CommonUI
//
//  Created by Nobel on 2025/8/26.
//

import SwiftUI

extension AppBar {
    struct CustomLayout: Layout {
        let defaultHeight: Double
        
        func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
            guard let width = proposal.width else { return .zero }
            var height = defaultHeight
            if let bottomView = subviews.first(where: { $0.containerValues.hasTag(Element.bottom) }) {
                height = height + bottomView.sizeThatFits(.unspecified).height
            }
            return CGSize(width: width, height: height)
        }
        
        func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
            let leadingItemsView = subviews.first(where: { $0.containerValues.hasTag(AppBar.Element.leading) })
            let trailingItemsView = subviews.first(where: { $0.containerValues.hasTag(AppBar.Element.actions) })
            
            let itemsViewWidth = [leadingItemsView, trailingItemsView]
                .compactMap { $0?.sizeThatFits(.unspecified).width }
                .max() ?? 0.0
            
            let titleViewWidth = bounds.width
            - (2 * .spaceRole.appMargin)
            - (2 * .space.medium)
            - (2 * itemsViewWidth)
            
            let topContentBounds = CGRect(origin: bounds.origin, size: CGSize(width: bounds.width, height: defaultHeight))
            
            for subview in subviews {
                let viewSize = subview.sizeThatFits(.unspecified)
                if subview.containerValues.hasTag(AppBar.Element.leading) {
                    let placementProposal = ProposedViewSize(width: itemsViewWidth, height: defaultHeight)
                    subview.place(at: CGPoint(x: .spaceRole.appMargin, y: topContentBounds.midY), anchor: .leading, proposal: placementProposal)
                } else if subview.containerValues.hasTag(AppBar.Element.actions) {
                    let placementProposal = ProposedViewSize(width: itemsViewWidth, height: defaultHeight)
                    subview.place(at: CGPoint(x: bounds.maxX - .spaceRole.appMargin, y: topContentBounds.midY), anchor: .trailing, proposal: placementProposal)
                } else if subview.containerValues.hasTag(AppBar.Element.title) {
                    let placementProposal = ProposedViewSize(width: titleViewWidth, height: viewSize.height)
                    subview.place(at: CGPoint(x: bounds.midX, y: topContentBounds.midY), anchor: .center, proposal: placementProposal)
                } else if subview.containerValues.hasTag(AppBar.Element.bottom) {
                    let placementProposal = ProposedViewSize(width: bounds.width, height: viewSize.height)
                    subview.place(at: CGPoint(x: bounds.midX, y: bounds.maxY), anchor: .bottom, proposal: placementProposal)
                }
            }
        }
    }
}

#Preview {
    AppBar.CustomLayout(defaultHeight: 50) {
        Text("Back")
            .tag(AppBar.Element.leading)
        Text("Title")
            .tag(AppBar.Element.title)
        Text("Action")
            .tag(AppBar.Element.actions)
    }
}
