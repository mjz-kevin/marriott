//
//  SwiftUIView.swift
//  CommonUI
//
//  Created by Sebastian Dombrowski on 4/16/25.
//

import SwiftUI

public struct ImageText: View {
    var image: Image
    var heading: String
    var label1: String
    var label2: String
    var label3: String
    var action: (() -> Void)? = nil
    
    public init(image: Image, heading: String, label1: String, label2: String, label3: String, action: (() -> Void)? = nil) {
        self.image = image
        self.heading = heading
        self.label1 = label1
        self.label2 = label2
        self.label3 = label3
        self.action = action
    }
    
    public var body: some View {
        if let action = action {
            Button {
                action()
            } label: {
                content()
            }
        } else {
            content()
        }
    }
    
    @MainActor
    func content() -> some View {
        HStack(alignment: .center, space: .spaceLarge) {
            image
                .resizable()
                .frame(width: 103, height: 132)
                .aspectRatio(contentMode: .fill)
                .clipShape(RoundedRectangle(cornerRadius: .borderRadius.large))
            
            VStack(alignment: .leading, space: .spaceSmall) {
                Text(heading)
                    .textStyle(.subtitleMedium)
                    .padding(.bottom, with: .spaceSmall)
                Text(label1)
                    .textStyle(.bodyExtraSmall)
                Text(label2)
                    .textStyle(.bodyExtraSmall)
                Text(label2)
                    .textStyle(.bodyExtraSmall)
            }
            .foregroundStyle(.theme.text.default)
        }
    }
}

#Preview {
    VStack {
        ImageText(image: Image("MGMIcon", bundle: .module), heading: "Heading", label1: "January 23-26 (3 nights)", label2: "1 Room, 1 Guest", label3: "Guest Room, 1 King")
        ImageText(image: Image("MGMIcon", bundle: .module), heading: "Heading", label1: "January 23-26 (3 nights)", label2: "1 Room, 1 Guest", label3: "Guest Room, 1 King") {}
    }
    .previewLocale()
}
