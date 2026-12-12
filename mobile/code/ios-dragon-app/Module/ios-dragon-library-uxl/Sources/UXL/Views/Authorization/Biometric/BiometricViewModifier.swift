//
//  BiometricViewModifier.swift
//  Loyalty
//
//  Created by iwang632 on 2026/4/16.
//

import SwiftUI
import UXL

struct BiometricViewModifier: ViewModifier {
    @Binding var toggleBioMetricID: Bool
    @State var showBiometricMessageScreen: Bool = false
    @State var biometricMessageAgreed: Bool = false

    let needSaveBiometricState: Bool
    
    init(toggleBioMetricID: Binding<Bool>, needSaveBiometricState: Bool = true) {
        self._toggleBioMetricID = toggleBioMetricID
        self.needSaveBiometricState = needSaveBiometricState
    }

    func body(content: Content) -> some View {
        content
            .onChange(of: toggleBioMetricID, { _, newValue in
                if newValue && (!BiometricStateManager.sharedStateMgr.biometricToggledOn || !needSaveBiometricState) {
                    showBiometricMessageScreen.toggle()
                } else {
                    if needSaveBiometricState {
                        BiometricStateManager.sharedStateMgr.setBiometricToggledOn(false)
                    } else {
                        biometricMessageAgreed = false
                    }
                }
            })
            .onChange(of: showBiometricMessageScreen, { _, newValue in
                let shouldToggleOff =
                (!newValue && needSaveBiometricState && !BiometricStateManager.sharedStateMgr.biometricToggledOn) ||
                (!newValue && !needSaveBiometricState && !biometricMessageAgreed)
                if shouldToggleOff {
                    toggleBioMetricID = false
                } else if (BiometricStateManager.sharedStateMgr.biometricToggledOn && needSaveBiometricState) || (
                    !needSaveBiometricState && biometricMessageAgreed) {
                    BiometricStateManager.sharedStateMgr.authenticate { _, _ in }
                }
            })
            .sheetAdaptable(isPresented: $showBiometricMessageScreen, content: {
                BiometricMessageScreen {
                    if needSaveBiometricState {
                        BiometricStateManager.sharedStateMgr.setBiometricToggledOn(true)
                    } else {
                        biometricMessageAgreed = true
                    }
                }
                .presentationCornerRadius(36)
            })
    }
}

extension View {
    public func checkBiometric(toggleBioMetricID: Binding<Bool>, needSaveBiometricState: Bool = true) -> some View {
        modifier(BiometricViewModifier(toggleBioMetricID: toggleBioMetricID, needSaveBiometricState: needSaveBiometricState))
    }
}
