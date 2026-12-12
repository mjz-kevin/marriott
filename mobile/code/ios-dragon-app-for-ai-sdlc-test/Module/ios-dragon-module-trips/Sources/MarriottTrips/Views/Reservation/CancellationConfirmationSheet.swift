//
//  CancellationConfirmationSheet.swift
//  MarriottTrips
//
//  Created by Paul Kim on 7/30/25.
//

import SwiftUI
import CommonUI

struct CancellationConfirmationSheet: View {
    let cancellationCost: TripOperationCost?
    let selectedRooms: Set<String>
    @Binding var isPresented: Bool
    let onConfirm: () -> Void
    
    @Environment(Trip.self) private var trip: Trip
    
    var body: some View {
        VStack(spacing: 0) {
            // Handle bar
            RoundedRectangle(cornerRadius: 2.5)
                .fill(Color.gray.opacity(0.3))
                .frame(width: 36, height: 5)
                .padding(.top, .space.small)
                .padding(.bottom, .space.large)
            
            // Content
            ScrollView {
                VStack(alignment: .leading, spacing: .space.xLarge) {
                    headerSection
                    warningSection
                    if let cost = cancellationCost {
                        costSection(cost: cost)
                    }
                    actionButtons
                }
                .padding(.horizontal, .space.xLarge)
                .padding(.bottom, .space.xLarge)
            }
        }
        .background(.theme.background.base)
        .presentationDetents([.medium])
        .presentationDragIndicator(.hidden)
    }
    
    // MARK: - Header Section
    
    @ViewBuilder
    private var headerSection: some View {
        VStack(alignment: .leading, spacing: .space.small) {
            Text("Confirm Cancellation")
                .textStyle(.titleSmall)
                .foregroundStyle(.theme.text.default)
            
            if selectedRooms.count > 1 {
                Text("You are about to cancel \(selectedRooms.count) rooms")
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.alternate)
            } else {
                Text("You are about to cancel your reservation")
                    .textStyle(.bodyMedium)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
    }
    
    // MARK: - Warning Section
    
    @ViewBuilder
    private var warningSection: some View {
        HStack(alignment: .top, spacing: .space.medium) {
            Icon.system(type: .warning).image
                .resizable()
                .scaledToFit()
                .frame(width: 24, height: 24)
                .foregroundStyle(.theme.text.attention)
            
            VStack(alignment: .leading, spacing: .space.small) {
                Text("This action cannot be undone")
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.default)
                
                Text("Once cancelled, you will need to make a new reservation if you wish to stay at this property.")
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
                    .fixedSize(horizontal: false, vertical: true)
            }
        }
        .padding(.all, .space.large)
        .background(.theme.errorAttentionSuccess.messageBackgroundError.opacity(0.1))
        .overlay(
            RoundedRectangle(cornerRadius: .borderRadius.medium)
                .stroke(.theme.errorAttentionSuccess.messageBorderAttention, lineWidth: 1)
        )
        .cornerRadius(.borderRadius.medium)
    }
    
    // MARK: - Cost Section
    
    @ViewBuilder
    private func costSection(cost: TripOperationCost) -> some View {
        VStack(alignment: .leading, spacing: .space.medium) {
            HStack {
                Image(systemName: "dollarsign.circle")
                    .resizable()
                    .scaledToFit()
                    .frame(width: 20, height: 20)
                    .foregroundStyle(.theme.text.error)
                
                Text("Cancellation Fee")
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.text.error)
            }
            
            if let costDescription = cost.totalCostDescription {
                HStack(alignment: .bottom, spacing: .space.small) {
                    Text(cost.currencyCode)
                        .textStyle(.bodyLarge)
                        .foregroundStyle(.theme.text.error)
                    
                    Text(costDescription)
                        .textStyle(.subtitleExtraLarge)
                        .foregroundStyle(.theme.text.error)
                }
            }
            
            Text("This amount will be charged to your payment method on file.")
                .textStyle(.bodySmall)
                .foregroundStyle(.theme.text.alternate)
        }
        .padding(.all, .space.large)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(.theme.background.card)
        .cornerRadius(.borderRadius.medium)
    }
    
    // MARK: - Action Buttons
    
    @ViewBuilder
    private var actionButtons: some View {
        VStack(spacing: .space.medium) {
            // Confirm button
            Button {
                onConfirm()
                isPresented = false
            } label: {
                Text("Confirm Cancellation")
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 16)
                    .background(.theme.text.error)
                    .cornerRadius(.borderRadius.medium)
            }
            
            // Cancel button
            Button {
                isPresented = false
            } label: {
                Text("Keep Reservation")
                    .textStyle(.subtitleMedium)
                    .foregroundStyle(.theme.icon.action)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 16)
                    .background(.theme.background.card)
                    .overlay(
                        RoundedRectangle(cornerRadius: .borderRadius.medium)
                            .stroke(.theme.border.action, lineWidth: 1)
                    )
                    .cornerRadius(.borderRadius.medium)
            }
        }
        .padding(.top, .space.large)
    }
}

#Preview("Cancellation Confirmation") {
    @Previewable @State var isPresented = true

    CancellationConfirmationSheet(
        cancellationCost: nil,
        selectedRooms: ["1234"],
        isPresented: $isPresented,
        onConfirm: { print("Confirmed") }
    )
    .previewLocale(Locale.current.identifier, showControl: true)
    .environment(TripBuilder.future)
    .hotelBrand(.sheraton)
}
