//
//  FrameChangeModifier.swift
//  CommonUI
//
//  Created by Paul Kim on 1/20/25.
//

@preconcurrency import SwiftUI


@MainActor
struct FrameChangeModifier: ViewModifier {
    let coordinateSpace: CoordinateSpace //any CoordinateSpaceProtocol
    var action: (CGRect) -> Void
    
    init(coordinateSpace: CoordinateSpace, action: @escaping (CGRect) -> Void) {
        self.coordinateSpace = coordinateSpace
        self.action = action
    }
    
    func body(content: Content) -> some View {
        let space = self.coordinateSpace
        
        content
            .onGeometryChange(for: CGRect.self) { geometry in
                geometry.frame(in: space)
            } action: { newValue in
                Task { @MainActor in
                    action(newValue)
                }
            }

    }
}



fileprivate enum FramePreferenceKey: PreferenceKey {
    static let defaultValue: CGRect = .zero
    static func reduce(value: inout CGRect, nextValue: () -> CGRect) {}
}

public extension View {

    /// Adds a callback that is called when the view's frame changes within the specified coordinate space.
    ///
    /// This modifier provides a way to observe changes to a view's frame rectangle and respond to those changes.
    /// It handles both iOS 18+ (using the new `onGeometryChange` API) and earlier versions (using preference keys)
    /// with a unified interface.
    ///
    /// Note: `FrameChangeModifier`conditionally uses iOS 18's geometry change API when available.
    /// When the minimum deployment target becomes iOS 18, this implementation should be updated
    /// to exclusively use the new API.
    ///
    /// - Parameters:
    ///   - coordinateSpace: The coordinate space in which to measure the frame.
    ///   - action: A closure that receives the new frame rectangle whenever it changes.
    /// - Returns: A view with the frame change tracking modifier applied.
    ///
    /// Example:
    /// ```swift
    /// Text("Track my frame")
    ///     .onFrameChange(coordinateSpace: .named("custom")) { frame in
    ///         print("View frame changed to: \(frame)")
    ///     }
    /// ```
    func onFrameChange(
        coordinateSpace: CoordinateSpace = .global,
        perform action: @escaping (CGRect) -> Void
    ) -> some View {
        modifier(FrameChangeModifier(
            coordinateSpace: coordinateSpace,
            action: action
        ))
    }
    
}

#Preview {
    
    ScrollView {
        Text("Hello, World!")
            .onFrameChange(coordinateSpace: .global) { rect in
                print("Text", rect)
            }
    }
    .onFrameChange(coordinateSpace: .global) { rect in
        print("ScrollView", rect)
    }
    
}
 
