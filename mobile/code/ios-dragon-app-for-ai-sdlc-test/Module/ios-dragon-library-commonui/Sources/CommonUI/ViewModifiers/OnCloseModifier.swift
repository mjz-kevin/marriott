//
//  OnCloseModifier.swift
//  CommonUI
//
//  Created by Tao on 2026/3/20.
//  

import SwiftUI

struct OnCloseModifier: ViewModifier {
    @State var releaser = OnRelease()
    
    let onClose: () -> Void
    
    func body(content: Content) -> some View {
        content
            .task { [releaser] in
                releaser.onRelease = {
                    Task { @MainActor in
                        onClose()
                    }
                }
            }
    }
}

extension View {
    public func onClose(perform action: @escaping () -> Void) -> some View {
        modifier(OnCloseModifier(onClose: action))
    }
}

final class OnRelease {
    var onRelease: () -> Void
    
    init(onRelease: @escaping () -> Void = { }) {
        self.onRelease = onRelease
    }
    
    deinit {
        onRelease()
    }
}
