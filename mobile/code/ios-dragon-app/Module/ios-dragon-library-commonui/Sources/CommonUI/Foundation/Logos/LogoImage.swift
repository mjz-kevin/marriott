//
//  LogoImage.swift
//  CommonUI
//
//  Created by Nobel on 2025/9/9.
//

import SwiftUI

public struct LogoImage: View {
    let logo: Logo
    let renderMode: Image.TemplateRenderingMode

    public init(logo: Logo, renderMode: Image.TemplateRenderingMode = .original) {
        self.logo = logo
        self.renderMode = renderMode
    }

    public var body: some View {
        image.aspectRatio(contentMode: .fit)
    }

    public var image: Image {
        Image(logo.imageName, bundle: .module)
            .resizable()
            .renderingMode(renderMode)
    }
}

public extension Image {
    @MainActor
    static func logo(_ logo: Logo) -> some View {
        LogoImage(logo: logo)
    }
}

#Preview {
    VStack {
        LogoImage(logo: .marriottBonvoy)
        Image.logo(.marriottBonvoy)
    }
    .appMargin()
}
