//
//  OverlayButtonView.swift
//  CommonHarnessApp
//
//  Created by Bain Kennedy on 10/28/24.
//


import SwiftUI
import CommonUI


struct OverlayButtonView: View {
    
    
    var body: some View {
        VStack {
            
            HStack(spacing: 20) {
                OverlayButton("Overlay Button", icon: .hospitality(type: .activity)) {
                    print("Action Pressed")
                }.accessibilityIdentifier("overlayIconButton")
                
                OverlayButton("Overlay Button") {
                    print("Action Pressed")
                }.accessibilityIdentifier("overlayButton")
            }
            
            HStack(spacing: 20) {
                OverlayButton("Overlay Button", icon: .hospitality(type: .activity), isOnScrim: true) {
                    print("Action Pressed")
                }.accessibilityIdentifier("onScrimOverlayIconButton")
                
                OverlayButton("Overlay Button", isOnScrim: true) {
                    print("Action Pressed")
                }.accessibilityIdentifier("onScrimOverlayButton")
            }
            
            HStack (spacing:20) {
                OverlayButton(icon: .system(type: .plus)) {
                    print("ActionPressed")
                }.accessibilityIdentifier("iconOverlayButton")
                
                OverlayButton(icon: .system(type: .plus), isOnScrim: true) {
                    print("ActionPressed")
                }.accessibilityIdentifier("onScrimIconOverlayButton")
            }
           
            Spacer()
            
            
        }
        .padding()
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background {
            Image("backgroundImage")
                .resizable()
                .aspectRatio(contentMode: .fill)
        }
        .navigationTitle("Overlay Button")
        
    }
}

#Preview {
    NavigationStack {
        OverlayButtonView()
    }
}
