//
//  File.swift
//  MarriottShop
//
//  Created by Tao on 2025/12/4.
//

import SwiftUI
import CoreLocation
import Common

public extension EnvironmentValues {
    @Entry var locationService: LocationService = CoreLocationService.default
}

struct LocationAuthAlertView: View {
    @Environment(\.locationService) var locationService
    @Environment(\.dismiss) private var dismiss
    
    let authorized: () -> Void
    
    init(authorized: @escaping () -> Void = { }) {
        self.authorized = authorized
    }
    
    var body: some View {
        VStack(spacing: .space.large) {
            Image(icon: .hospitality(type: .location))
                .resizable()
                .frame(width: 40, height: 40)
            Text(.Localization.locationDeniedAlertTitle)
                .textStyle(.titleSmall)
            Text(.Localization.locationDeniedAlertBody)
                .textStyle(.bodyMedium)
            
            Divider()
                .ignoresSafeArea()
        }
        .padding(.vertical, .space.large)
        .padding(.top, .space.xLarge)
        .foregroundStyle(.theme.text.default)
        .safeAreaInset(edge: .top, spacing: 0) {
            HStack {
                Spacer()
                
                Button(action: dismiss.callAsFunction) {
                    Image(icon: .system(type: .clear))
                        .resizable()
                        .frame(width: 24, height: 24)
                        .foregroundStyle(.theme.icon.default)
                }
            }
            .appMargin()
            .padding(.vertical, .space.demiXLarge)
            .overlay(alignment: .bottom) {
                HorizontalDivider()
            }
            .ignoresSafeArea()
        }
        .safeAreaInset(edge: .bottom, spacing: 0) {
            PrimaryButton(.Localization.locationReenablePermissionCta) {
                Task {
                    if try await locationService.requestPermissionWithOpeningSettings().isLocationAuthorized {
                        authorized()
                    }
                }
            }
        }
        .safeAreaPadding(.horizontal, .space.xLarge)
    }
}

@Observable
@MainActor
public final class LocationAuthProxy {
    struct PresentAlert: Identifiable {
        let id = UUID()
        let action: (CLAuthorizationStatus) -> Void
        
        func callAsFunction(_ status: CLAuthorizationStatus) {
            action(status)
        }
    }
    
    var  alertPresentation: PresentAlert?
    
    public init() { }
    
    public func requestPermissionWithPresentingAlert() async -> CLAuthorizationStatus {
        defer { alertPresentation = nil }

        var executed = false
        return await withCheckedContinuation { continuation in
            alertPresentation = PresentAlert { status in
                guard !executed else { return }
                continuation.resume(returning: status)
                executed = true
            }
        }
    }
    
    public func requestPermission(_ locationService: any LocationService = CoreLocationService.default) async throws -> CLAuthorizationStatus {
        switch locationService.authorizationStatus {
        case .notDetermined:
            return try await locationService.requestLocationAccess()
        case .authorizedAlways, .authorizedWhenInUse:
            return locationService.authorizationStatus
        default:
            return await requestPermissionWithPresentingAlert()
        }
    }
}
 
public struct LocationAuthReaderView<Content: View>: View {
    @State var proxy = LocationAuthProxy()
    
    let contentBuilder: (LocationAuthProxy) -> Content
    
    public init(@ViewBuilder content: @escaping (LocationAuthProxy) -> Content) {
        self.contentBuilder = content
    }
    
    public var body: some View {
        contentBuilder(proxy)
            .modifier(LocationAuthModifier(proxy: $proxy))
    }
}

struct LocationAuthModifier: ViewModifier {
    @Environment(\.locationService) var locationService
    @Binding var proxy: LocationAuthProxy
    @State var height: CGFloat = 400
    
    func body(content: Content) -> some View {
        let alertPresentation = proxy.alertPresentation
        content
            .sheet(
                item: $proxy.alertPresentation,
                onDismiss: {
                    alertPresentation?(locationService.authorizationStatus)
                },
                content: { action in
                    LocationAuthAlertView {
                        Task {
                            let status = try await locationService.requestLocationAccess()
                            action(status)
                        }
                    }
                    .fixedSize(horizontal: false, vertical: true)
                    .onGeometryChange(for: CGFloat.self, of: \.size.height, action: { newValue in
                        height = newValue
                    })
                    .presentationDetents([.height(height)])
                    .presentationDragIndicator(.visible)
                    .presentationBackground(.theme.background.base)
                }
            )
    }
}

public extension View {
    func locationAuthManagement(_ proxy: Binding<LocationAuthProxy>) -> some View {
        modifier(LocationAuthModifier(proxy: proxy))
    }
}

#Preview {
    Text("Location Permission is denied")
        .sheet(isPresented: .constant(true)) {
            LocationAuthAlertView()
        }
}
