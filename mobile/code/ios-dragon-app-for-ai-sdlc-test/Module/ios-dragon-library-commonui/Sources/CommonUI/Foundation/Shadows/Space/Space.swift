//
//  File.swift
//  Common
//
//  Created by Alan Downs on 10/16/24.
//

import SwiftUI

/// Defines a spacing type as outlined in https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=329-13265&m=dev.  Types map to a defined space token
public enum SpaceToken: String, CaseIterable {
    case spaceSmall
    case spaceMedium
    case spaceDemiLarge
    case spaceLarge
    case demiXLarge
    case spaceXLarge
    case spaceXXLarge
    case spaceXXXLarge
    case spaceJumbo
    case appMargin
    
    /// Defines the size of the space in points
    public var size: CGFloat {
        switch self {
        case .spaceSmall:
            return 4
        case .spaceMedium:
            return 8
        case .spaceDemiLarge:
            return 12
        case .spaceLarge:
            return 16
        case .demiXLarge:
            return 24
        case .spaceXLarge:
            return 32
        case .spaceXXLarge:
            return 64
        case .spaceXXXLarge:
            return 128
        case .spaceJumbo:
            return 256
        case .appMargin:
            return 32
        }
    }
    
    /// Defines the axis for the space to occupy
    public enum SpaceAxis {
        case horizontal
        case vertical
    }
    
    /// Used to create a spacing view.  Based on a Color.clear view with a definitive frame, so space occupied is exact.
    /// - Parameter axis: Axis for spacing to occupy (horizontal or vertical)
    /// - Returns: Spacing view
    @ViewBuilder public func view(for axis: SpaceAxis) -> some View {
        switch axis {
        case .horizontal:
            Color.clear
                .frame(width: size)
        case .vertical:
            Color.clear
                .frame(height: size)
        }
    }
    
    /// Used to create a spacing view.  Based on a spacer view with a minimum length, so more space could be occupied.  Axis is not required since spacer will adjust according to its parent stack view.
    /// - Returns: Spacing view
    @MainActor @ViewBuilder public func spacerView() -> some View {
        Spacer(minLength: size)
    }
}

public extension View {
    @ViewBuilder
    func padding(_ edges: Edge.Set = .all, with spaceToken: SpaceToken) -> some View {
        padding(edges, spaceToken.size)
    }
}

