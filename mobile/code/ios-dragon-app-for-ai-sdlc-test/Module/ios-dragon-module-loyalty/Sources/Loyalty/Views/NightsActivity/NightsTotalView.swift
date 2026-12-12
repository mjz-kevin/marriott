//
//  NightsTotalView.swift
//  Loyalty
//
//  Created by Bain Kennedy on 5/6/25.
//

import SwiftUI
import CommonUI

struct NightsTotalView: View {
    @Environment(\.colorTheme) var colorTheme
    
    var nightsTotals: [NightsTotal] = []
    
    @State var selectedYear: Int = Calendar.current.component(.year, from: Date())
    @State var nightsTotal: NightsTotal = NightsTotal.init()
    @State var showYearSelection: Bool = false
    @State var showMissingStayView: Bool = false
    @State private var showNightsStayedTooltip = false
    @State private var showBonusNightsTooltip = false
    
    var body: some View {
        VStack(space: .demiXLarge) {
            // Header
            HStack {
                Text(.Loyalty.nightsActivityNightsTotal)
                    .textStyle(.subtitleLarge)
                    .accessibilityIdentifier("nightsTotalHeader")
                Spacer()
                Button {
                    withAnimation {
                        showYearSelection = true
                    }
                } label: {
                    HStack(spacing: 0) {
                        Text(verbatim: "\(selectedYear)")
                        Image(icon: .system(type: .arrow_down))
                    }
                    .textStyle(.buttonSmall)
                }
                .tint(colorTheme.textColor.defaultText.colorValue)
                .accessibilityIdentifier("selectedYearButton")
            }
            
            // Nights Stayed
            VStack(space: .spaceMedium) {
                subtitleLineItemWithTooltip(
                    .Loyalty.nightsActivityNightsStayed,
                    value: nightsTotal.nightsStayedTotal,
                    tooltipAccessibilityIdentifier: "nightsStayedTooltipButton"
                ) {
                    showNightsStayedTooltip = true
                }
                .accessibilityElement(children: .combine)
                .accessibilityIdentifier("nightsStayed")
                HorizontalDivider()
                lineItem(.Loyalty.nightsActivityPaidNights, value: nightsTotal.paidNights)
                    .accessibilityElement(children: .combine)
                    .accessibilityIdentifier("paidNights")
                lineItem(.Loyalty.nightsActivityRedeemedNights, value: nightsTotal.redeemedNights)
                    .accessibilityElement(children: .combine)
                    .accessibilityIdentifier("redeemedNights")
            }
            // Bonus Nights
            VStack(space: .spaceMedium) {
                subtitleLineItemWithTooltip(
                    .Loyalty.nightsActivityBonusNights,
                    value: nightsTotal.bonusNightsTotal,
                    tooltipAccessibilityIdentifier: "bonusNightsTooltipButton"
                ) {
                    showBonusNightsTooltip = true
                }
                .accessibilityElement(children: .combine)
                .accessibilityIdentifier("bonusNights")
                HorizontalDivider()
                lineItem(.Loyalty.nightsActivityPromotional, value: nightsTotal.promotionalNights)
                    .accessibilityElement(children: .combine)
                    .accessibilityIdentifier("promotional")
                lineItem(.Loyalty.nightsActivityMarriottBonvoyCreditCard, value: nightsTotal.bonvoyCreditCard)
                    .accessibilityElement(children: .combine)
                    .accessibilityIdentifier("creditCard")
                lineItem(.Loyalty.nightsActivityMarriottBonvoyEvents, value: nightsTotal.bonvoyEvents)
                    .accessibilityElement(children: .combine)
                    .accessibilityIdentifier("events")
            }
            // Total Nights
            VStack {
                subtitleLineItem(.Loyalty.nightsActivityTotalNights("\(selectedYear)"), value: nightsTotal.totalNights)
                    .accessibilityElement(children: .combine)
                    .accessibilityIdentifier("totalNights")
                HorizontalDivider()
            }
            
            if selectedYear == Calendar.current.component(.year, from: Date.now) {
                lineItem(.Loyalty.nightsActivityTopQualifiedSpend, value: nightsTotal.formattedTotalQualifiedSpend)
                    .accessibilityElement(children: .combine)
                    .accessibilityIdentifier("topQualifiedSpend")
            }
            
            // Bottom Container
            VStack(alignment: .leading, spacing: 0) {
                Group {
                    TertiaryButtonNavigation(.Loyalty.nightsActivitySeeAllAccountActivity,
                                             type: .rightIcon(icon: .system(type: .arrow_forward)),
                                             value: AccountRootNavigation.accountActivity)
                    .accessibilityIdentifier("seeAllActivityButton")
                    TertiaryButtonNavigation(.Loyalty.nightsActivitySeeLifetimeStatusProgress,
                                             type: .rightIcon(icon: .system(type: .arrow_forward)),
                                             value: AccountRootNavigation.lifetimeStatus)
                    .accessibilityIdentifier("seeLifetimeStatusButton")
                }
                .foregroundStyle(.theme.text.default)
                HorizontalDivider()
                ToolTipButton(.Loyalty.nightsActivityMissingStayTitle) {
                    showMissingStayView = true
                }
                .buttonStyle(.plain)
                .padding(.leading, -16)
                .padding(.top, with: .spaceLarge)
                .accessibilityIdentifier("missingPastStayButton")
                
            }
            Spacer()
        }
        .padding(.vertical, with: .spaceXLarge)
        .background {
            colorTheme.backgroundColor.baseBackground.colorValue
                .ignoresSafeArea()
        }
        .sheet(isPresented: $showYearSelection) {
            Picker("Select Year", selection: $selectedYear) {
                ForEach(yearValues, id: \.self) {
                    Text(verbatim: "\($0)")
                        .tag($0)
                }
                .labelsHidden()
            }
            .pickerStyle(.inline)
            .presentationDetents([.height(160)])
        }
        .sheet(isPresented: $showMissingStayView, onDismiss: {
            showMissingStayView = false
        }) {
            BonvoyNavigationStack {
                MissingStayView()
            }
        }
        .sheet(isPresented:  $showNightsStayedTooltip, content: {
            BonvoyNavigationStack {
                InformationSheetView(
                    title: .Loyalty.nightsActivityNightsStayed,
                    message: .Loyalty.nightsActivityNightsStayedTooltipMessage,
                    messageAccessibilityIdentifier: "nightsStayedTooltipMessage"
                )
            }
        })
        .sheet(isPresented: $showBonusNightsTooltip, content: {
            BonvoyNavigationStack {
                InformationSheetView(
                    title: .Loyalty.nightsActivityBonusNights,
                    message: .Loyalty.nightsActivityBonusNightsTooltipMessage,
                    messageAccessibilityIdentifier: "bonusNightsTooltipMessage"
                )
            }
        })
        .onChange(of: selectedYear) { oldValue, newValue in
            showYearSelection = false
            nightsTotal = nightsTotals.first(where: { $0.year == newValue }) ?? NightsTotal.init()
        }
        .onAppear() {
            nightsTotal = nightsTotals.first(where: { $0.year == selectedYear }) ?? NightsTotal.init()
        }
    }
    
    var yearValues: [Int] {
        nightsTotals.map { $0.year }.sorted().reversed()
    }
    
    func subtitleLineItem(_ name: LocalizedStringResource, value: Int) -> some View {
        lineItem(name,
                     value: "\(value)",
                     textStyle: .subtitleSmall,
                     color: colorTheme.textColor.defaultText.colorValue)
    }

    func subtitleLineItemWithTooltip(
        _ name: LocalizedStringResource,
        value: Int,
        tooltipAccessibilityIdentifier: String,
        tooltipAction: @escaping () -> Void
    ) -> some View {
        HStack {
            Button {
                tooltipAction()
            } label: {
                HStack {
                    Text(name) + Text(verbatim:  " ⓘ")
                }
                .accessibilityIdentifier("lineItemName")
            }
            .buttonStyle(.plain)
            .accessibilityIdentifier(tooltipAccessibilityIdentifier)
            Spacer()
            Text(verbatim: "\(value)")
                .accessibilityIdentifier("lineItemValue")
        }
        .textStyle(.subtitleSmall)
        .foregroundStyle(.theme.text.default)
    }
    
    func lineItem(_ name: LocalizedStringResource,
                      value: Int,
                      textStyle: TextStyleModifier.Style = .labelExtraSmall,
                      color: Color? = nil) -> some View {
        lineItem(name, value: "\(value)")
    }
    
    func lineItem(_ name: LocalizedStringResource,
                      value: String,
                      textStyle: TextStyleModifier.Style = .labelExtraSmall,
                      color: Color? = nil) -> some View {
        HStack {
            Text(name)
                .accessibilityIdentifier("lineItemName")
            Spacer()
            Text(value)
                .accessibilityIdentifier("lineItemValue")
        }
        .textStyle(textStyle)
        .foregroundStyle(color ?? colorTheme.textColor.alternateText.colorValue)
    }
    
    
    private struct InformationSheetView: View {
        let title: LocalizedStringResource
        let message: LocalizedStringResource
        let messageAccessibilityIdentifier: String

        var body: some View {
            VStack {
                HorizontalDivider()
                    .padding(.bottom, .space.large)
                VStack(alignment: .leading, space: .spaceLarge) {
                    Text(message)
                        .textStyle(.bodySmall)
                        .accessibilityIdentifier(messageAccessibilityIdentifier)
                }
                .appMargin()
            }
            .scaffold(title: title.toString())
            .background(.theme.background.content)
            .presentationCornerRadius(36.0)
            .presentationDragIndicator(.visible)
            .presentationDetents([.fraction(0.2)])
        }
    }

    private struct MissingStayView: View {
        @Environment(\.dismiss) var dismiss
        @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
        @Environment(\.appConfig) var appConfig
        
        var body: some View {
            VStack {
                HorizontalDivider()
                    .padding(.bottom, .space.large)
                VStack(alignment: .leading, space: .spaceLarge) {
                    Text(.Loyalty.nightsActivityMissingStayMessage)
                        .textStyle(.bodySmall)
                        .accessibilityIdentifier("missingStayMessage")
                    TertiaryButton(.Loyalty.nightsActivityReportMissingStay, type: .rightIcon(icon: .system(type: .arrow_forward))) {
                        guard let link = appConfig.link(for: .accountMissingStayRequestUrl, locale: "zh"),
                              let url = URL(string: link) else { return }
                        dismiss()
                        loyaltyEnvironment.navigateToWrapperWebView(url: url)
                    }
                    .accessibilityIdentifier("reportMissingStayButton")
                }
                .appMargin()
            }
            .scaffold(title: LocalizedStringResource.Loyalty.nightsActivityMissingStayTitle.toString())
            .presentationCornerRadius(36.0)
            .presentationDetents([.fraction(0.4)])
            .presentationDragIndicator(.visible)
        }
    }
}

#Preview("NightsTotalView", traits: .english, .loyalty) {
    NightsTotalView()
        .safeAreaPadding(.horizontal, SpaceToken.appMargin.size)
}
