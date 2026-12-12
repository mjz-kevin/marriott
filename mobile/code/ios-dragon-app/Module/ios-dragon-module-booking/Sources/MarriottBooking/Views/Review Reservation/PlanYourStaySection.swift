//
//  PlanYourStaySection.swift
//  MarriottBooking
//
//  Created by Sebastian Dombrowski on 12/15/25.
//

import SwiftUI
import CommonUI
import Common
import CommonData

struct PlanYourStaySection: View {
    @Environment(\.navControl) var navControl
    @Environment(\.appConfig) var appConfig
    @State private var url: URL?

    var property: PropertyData

    var body: some View {
        Button {
            let linkType: AppLinkName = (property.brandCode.uppercased() == "RZ" ||
                                          property.brandCode.uppercased() == "ZC")
                ? .ritzWhatToExpectUrl
                : .whatToExpectUrl

            if let link = appConfig.link(for: linkType),
               let linkURL = URL(string: "\(link)\(property.id)?mimdevice=app") {
                url = linkURL
            } else {
                print("Error: Improper Link: \(appConfig.link(for: linkType) ?? "Not found")")
            }
        } label: {
            LinkListItem(
                type: .large,
                headline: .ReviewReservation.planYourStayTitle,
                secondary: .ReviewReservation.planYourStayDescription,
                noDivider: false
            )
            .multilineTextAlignment(.leading)
            .padding(.top, -.space.demiXLarge)
        }
        .fullScreenCover(item: $url, content: { url in
            WrappedWebView(url: url, needDismiss: false)
        })
    }
}

extension PropertyData {
    var isRitzCarlton: Bool {
        let brand = brandCode.uppercased()
        return brand == BrandLogo.theRitzCarlton.rawValue || brand == "ZC"
    }
}

#Preview {
    PlanYourStaySection(property: .mockProperty)
        .padding()
        .previewLocale()
        .previewFontLoading()
}
