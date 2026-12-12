//
//  ShareYourKeyView.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 10/24/25.
//

import SwiftUI
import CommonUI

struct ShareYourKeyView: View {
    var body: some View {
        TrackableScrollView(title: .ShareYourKey.title) {
            Text(.ShareYourKey.description)
        }
    }
}

#Preview(traits: .english) {
    ShareYourKeyView()
}
