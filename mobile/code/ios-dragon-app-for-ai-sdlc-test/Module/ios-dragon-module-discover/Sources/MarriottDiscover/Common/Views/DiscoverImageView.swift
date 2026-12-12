//
//  DiscoverImageView.swift
//  MarriottDiscover
//
//  Created by jjin477 on 2026/4/16.
//

import SwiftUI
import CommonUI

struct DiscoverImageView<Content: View>: View {
    let url: URL?
    let buildContent: (AsyncImagePhase) -> Content
    
    public init(
        url: URL?,
        @ViewBuilder buildContent: @escaping (AsyncImagePhase) -> Content = { phase in
            Group {
                switch phase {
                case .success(let image):
                    image.resizable().aspectRatio(contentMode: .fill)
                default:
                    SkeletonImage()
                }
            }
        }
    ) {
        self.url = url
        self.buildContent = buildContent
    }
    
    var body: some View {
        if let icon = url.mappedLocalIcon {
            buildContent(.success(icon.image))
        } else if let urlComponents = url.flatMap({ URLComponents(url: $0, resolvingAgainstBaseURL: false) }) {
            switch urlComponents.scheme?.lowercased() {
            case "bundleimage" where urlComponents.path.first == Character("/"):
                buildContent(.success(Image(String(urlComponents.path.dropFirst(1)), bundle: .module)))
            case "https", "file":
                AsyncImageView.BasicView(url, buildContent: buildContent)
            default:
                SkeletonImage()
            }
        } else {
            SkeletonImage()
        }
    }
}
