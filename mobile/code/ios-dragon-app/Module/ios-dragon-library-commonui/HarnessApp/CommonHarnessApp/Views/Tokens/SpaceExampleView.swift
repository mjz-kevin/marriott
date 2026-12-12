//
//  SwiftUIView.swift
//  Common
//
//  Created by Alan Downs on 10/16/24.
//

import SwiftUI
import CommonUI

struct SpaceExampleView: View {
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 30) {
                ForEach(SpaceToken.allCases, id: \.self) { spaceToken in
                    HStack() {
                        Text(spaceToken.name)
                            .frame(maxWidth: .infinity)
                        
                        VStack(spacing: 0) {
                            Divider()
                                .background(Color.blue)
                            
                            spaceToken.view(for: .vertical)
                            
                            Divider()
                                .background(Color.blue)
                        }
                        .frame(maxWidth: .infinity)
                    }
                    
                }
            }
            .padding()
        }
    }
}

#Preview {
    SpaceExampleView()
}

// MARK: - Space Token name extension
fileprivate extension SpaceToken {
    var name: String {
        switch self {
        case .spaceSmall:
            return "space-small"
        case .spaceMedium:
            return "space-medium"
        case .spaceDemiLarge:
            return "space-demi-large"
        case .spaceLarge:
            return "space-large"
        case .demiXLarge:
            return "space-demi-x-large"
        case .spaceXLarge:
            return "space-x-large"
        case .spaceXXLarge:
            return "space-xx-large"
        case .spaceXXXLarge:
            return "space-xxx-large"
        case .spaceJumbo:
            return "space-jumbo"
        case .appMargin:
            return "app-margin"
        }
    }
}
