//
//  WebNavListLink.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/16/25.
//

import SwiftUI
import CommonUI

struct WebNavListLink: View {
    var title: LocalizedStringResource
    var link: WebNav
    
    init(_ title: LocalizedStringResource, link: WebNav) {
        self.title = title
        self.link = link
    }
    
    var body: some View {
        NavigationLink(value: link) {
            LinkListItem(headline: title)
                .contentShape(Rectangle())
        }
    }
}
