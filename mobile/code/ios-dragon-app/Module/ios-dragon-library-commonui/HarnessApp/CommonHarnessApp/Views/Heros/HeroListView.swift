//
//  File.swift
//  CommonHarnessApp
//
//  Created by Tao on 2025/8/4.
//

import SwiftUI
import CommonUI

struct HeroListView: View {
    var body: some View {
        List {
            Section("SmallHeroView") {
                SmallHeroView(
                    tag: "Tag",
                    brandLogo: .marriott,
                    imageContent: {
                        Image(
                            "PlaceholderTableImage",
                            bundle: .main
                        ).resizable()
                    }
                )
            }
            Section("StandardHeroView") {
                StandardHeroView(
                    brandLogo: .acHotels,
                    type: .default,
                    imageContent: {
                        Image(
                            "PlaceholderTableImage",
                            bundle: .main
                        )
                            .resizable()
                    }
                )
            }
        }
        .listStyle(.plain)
        .navigationTitle(Text("Heros"))
    }
}

#Preview {
    NavigationStack {
        HeroListView()
    }
}
