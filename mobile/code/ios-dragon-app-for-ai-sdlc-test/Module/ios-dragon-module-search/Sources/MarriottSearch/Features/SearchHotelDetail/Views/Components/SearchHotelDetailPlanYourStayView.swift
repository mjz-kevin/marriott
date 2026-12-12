//
//  HotelPlanYourStaySection.swift
//  MarriottShop
//
//  Created by Bain Kennedy on 7/30/25.
//

import SwiftUI
import CommonUI
import Common
import CommonData


extension SearchHotelDetail {
    struct PlanYourStayView: View {
        @Environment(\.navControl) var navControl
        @Environment(\.appConfig) var appConfig
        @State private var url: URL?
        
        let propertyId: String
        let appLinkName: AppLinkName
        
        var body: some View {
            Button {
                if let link = appConfig.link(for: appLinkName),
                   let linkURL = URL(string: "\(link)/\(propertyId)") {
                    url = linkURL
                } else {
                    print("ImProper Link: \(appConfig.link(for: appLinkName) ?? "Not found")")
                }
            } label: {
                LinkListItem(
                    type: .large,
                    headline: .HotelDetail.planYourStayTitle,
                    secondary: .HotelDetail.planYourStayDescription,
                    noDivider: true
                )
                .multilineTextAlignment(.leading)
//                .padding(.horizontal, .spaceRole.appMargin)
                .padding(.vertical, -.space.demiXLarge)
                .contentShape(Rectangle())
            }
            .fullScreenCover(item: $url, content: { url in
                WrappedWebView(url: url, needDismiss: false)
            })
        }
    }
}
