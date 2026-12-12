//
//  ContentView.swift
//  Module
//
//  Created by Alan Downs on 9/24/24.
//

import SwiftUI
import Common
import CommonUI

enum HarnessAppNavType: String, CaseIterable {
    case tokens = "Tokens"
    case molecules = "Molecules"
    case buttons = "Buttons"
    case chips = "Chips & Filters"
    case commonEntryView = "Common Entry View"
    case inputs = "Input"
    case video = "Test Video Asset"
    case cards = "Cards"
    case list = "List"
    case message = "Message"
    case tag = "Tag"
    case hero = "Hero"
}

struct ContentView: View {
    let module = TestModule()
    
    var body: some View {
        BonvoyNavigationStack {
            VStack(spacing: 0) {
                ForEach(HarnessAppNavType.allCases, id: \.self) { navType in
                    NavigationLink(value: navType) {
                        LinkListItem(type: .large, headline: LocalizedStringResource(stringLiteral: navType.rawValue))
                    }
                }
            }
            .appMargin()
            .scaffold(
                largeTitle: "Harness App",
                subtitle: "Common",
                icon: .system(type: .list_view_alt_)
            )
            .background(.theme.background.content)
            .navigationDestination(for: HarnessAppNavType.self) { navType in
                Group {
                    switch navType {
                    case .tokens:
                        TokenListView()
                    case .molecules:
                        MoleculesListView()
                    case .buttons:
                        ButtonListView()
                    case .chips:
                        ChipListView()
                    case .commonEntryView:
                        module.entryView()
                    case .inputs:
                        InputListView()
                    case .video:
                        if let url = videoAssetURL(fileName: "TestVideoAsset") {
                            VStack {
                                VideoView(url: url)
                            }
                            .navigationTitle("VideoView")
                        }
                    case .cards:
                        CardListView()
                    case .list:
                        ListListView()
                    case .message:
                        MessageListView()
                    case .tag:
                        TagListView()
                    case .hero:
                        HeroListView()
                    }
                }
                .navigationTitle(navType.rawValue)
            }
        }
    }
                                                   
                                                   
    func videoAssetURL(fileName: String) -> URL? {
        let fileManager = FileManager.default
        let cacheDirectory = fileManager.urls(for: .cachesDirectory, in: .userDomainMask)[0]
        let url = cacheDirectory.appendingPathComponent("\(fileName))")
        
        guard fileManager.fileExists(atPath: url.path) else {
            guard let video = NSDataAsset(name: fileName)  else { return nil }
            fileManager.createFile(atPath: url.path, contents: video.data, attributes: nil)
            return url
        }
        
        return url
    }
}

#Preview {
    ContentView()
}
