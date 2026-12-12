//
//  SeparatedListStackStyle.swift
//  CommonUI
//
//  Created by Paul Kim on 4/7/25.
//

import SwiftUI

public struct SeparatedListStackStyle: ListStackStyle {
    
    public func makeBody(configuration: Configuration) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            ForEach(Array(configuration.subviewsCollection.enumerated()), id: \.offset) { index, subview in
                if index > 0 {
                    separator
                }
                subview
            }
        }
    }
    
    var separator: some View {
        Rectangle()
            .frame(height: 1)
            .foregroundStyle(.theme.uiElement.divider)
    }
    
}

public extension ListStackStyle where Self == SeparatedListStackStyle {
    static var separatedList: Self { .init() }
}


#Preview {
    ListStack {
        ListImageLink(image: Image("Preview/Golf", bundle: .module), title: "Golf") {
            
        }
        
        ListLink("Link", leadingIcon: .system(type: .mail)) {
            
        }
        
        ListItemSmall("Small Item", leadingIcon: .system(type: .account)) {
            Text("Some body text")
        } onTap: {
        }
    }
    .previewLocale()
}

