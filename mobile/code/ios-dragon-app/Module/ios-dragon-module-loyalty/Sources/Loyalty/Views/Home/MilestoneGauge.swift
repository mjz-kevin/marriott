//
//  MilestoneGauge.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/6/24.
//

import SwiftUI
import CommonUI

struct MilestoneGauge: View {
    @Environment(\.colorScheme) var colorScheme
    @Environment(\.colorTheme) var colorTheme
    @Environment(\.analytics) var analytics
    
    var loyaltyTier: LoyaltyTier
    var nightsStayed: Int
    var totalRevenue: Int
    var eliteNightsToRenewCurrent: Int
    var eliteNightsToAchieveNext: Int
    @Binding var memberTierMessageAlreadyDisplayed: Bool
    
    @State private var counter: Int = 0
    private let lineWidth: CGFloat = 4
    @State private var memberMessageSize: CGSize? = nil
    @State private var showMemberMessage: Bool = false
    @State private var showMemberTierLabel: Bool = false
    @State private var showMemberTierLabelWorkItem: DispatchWorkItem?
    
    @State private var timer: Timer?
    
    var milestones: [Int] {
        return LoyaltyTier.loyaltyMilestones(for: loyaltyTier.nextLoyaltyTier)
    }

    var totalNights: Int {
        return loyaltyTier.nextLoyaltyTier.nightsRequired
    }
    
    var initialFlag: Bool {
        nightsStayed == 0
    }
    
    var counterForegroundColor: AnyShapeStyle {
        if colorScheme == .dark {
            AnyShapeStyle(colorTheme.textColor.defaultText.colorValue)
        } else {
            AnyShapeStyle(TintShapeStyle())
        }
    }
    
    
    @ViewBuilder
    var totalNightsStayed: some View {
        VStack(spacing: initialFlag ? 10 : 0) {
            if initialFlag {
                LottieView(name: "NewYearMoonAnimation",
                           loopMode: .playOnce,
                           autoplay: true,
                           tintColor: loyaltyTier.newYearMoonTintColor(in: colorTheme))
                .frame(width: 90, height: 90)
                
                Text(.Loyalty.loyaltyMilestoneBookStayToEarnNights)
                    .multilineTextAlignment(.center)
                    .textStyle(.labelSmall)
                    .foregroundStyle(colorTheme.textColor.alternateTextInverse.colorValue)
                    .accessibilityIdentifier("milestoneEarnNightsText")
            } else {
            
                Text(String(format: "%02d", counter))
                    .textStyle(.numericLarge)
                    .foregroundStyle(counterForegroundColor)
                    .padding(.bottom, 0)
                    .offset(y: 10)
                    .accessibilityIdentifier("milestoneCounter")
                
                TertiaryButtonNavigation(.Loyalty.loyaltyNightsThisYear,
                                        type: .rightIcon(icon: .system(type: .arrow_right)),
                                        value: AccountRootNavigation.nightsActivity)
                    .foregroundStyle(colorTheme.textColor.defaultText.colorValue)
                    .accessibilityIdentifier("nightsThisYearButton")
            }
        }
    }
    
    var memberTierMessage: LocalizedStringResource? {
        var message: LocalizedStringResource? = nil
        if loyaltyTier == .titanium {
            if eliteNightsToRenewCurrent > 0 {
                message = .Loyalty.loyaltyTierNightsToRenew(eliteNightsToRenewCurrent)
            } else if eliteNightsToAchieveNext > 0 {
                message = .Loyalty.loyaltyTierNightsAndSpendToUpgrade(eliteNightsToAchieveNext)
            } else if LoyaltyTier.ambassador.requiredRevenue ?? 0 > totalRevenue {
                message = .Loyalty.loyaltyTierSpendToUpgrade
            }
        } else if loyaltyTier == .ambassador {
            if eliteNightsToRenewCurrent > 0 && loyaltyTier.requiredRevenue ?? 0 > totalRevenue {
                message = .Loyalty.loyaltyTierNightsAndSpendToRenew(eliteNightsToRenewCurrent)
            } else if loyaltyTier.requiredRevenue ?? 0 > totalRevenue {
                message = .Loyalty.loyaltyTierSpendToRenew
            }
        } else if eliteNightsToRenewCurrent > 0 {
            message = .Loyalty.loyaltyTierNightsToRenew(eliteNightsToRenewCurrent)
        } else if eliteNightsToAchieveNext > 0 {
            message = .Loyalty.loyaltyTierNightsToUpgrade(eliteNightsToAchieveNext)
        }
        
        return message
    }
    
    var memberTierMessageFontColor: Color {
        colorScheme == .dark ? .white : loyaltyTier.bannerGradientColor.1
    }
    
    var memberTierMessageBackgroundColor: ThemeStyle {
        colorScheme == .dark ? .theme.solidOverlay.solid : .theme.solidOverlay.blurDark
    }
    
    func milestoneIcon(for milestone: Int) -> some View {
        Milestone(value: milestone, checked: milestone <= counter)
    }
    
    var animationProgress: CGFloat {
        CGFloat(counter) / CGFloat(totalNights)
    }
    
    var body: some View {
        ZStack {
            // Background Arc (Full Half Circle)
            ArcShape()
                .stroke(colorTheme.backgroundColor.actionTertiary.colorValue, lineWidth: lineWidth)
            
            // Foreground Arc (Progress Half Circle)
            ArcShape()
                .trim(from: 0.0, to: min(animationProgress, 1.0))
                .stroke(TintShapeStyle(), lineWidth: lineWidth)
                .animation(.easeInOut, value: animationProgress)
        }
        .padding()
        .overlay {
            Rectangle()
                .fill(Color.clear)
                .contentShape(Rectangle())
                .onTapGesture {
                    let isShowing = showMemberTierLabel
                    showMemberTierLabel = true
                    showMemberMessage = true
                    if isShowing {
                        showMemberTierLabelWorkItem?.cancel()
                        let workItem = DispatchWorkItem {
                            showMemberTierLabel = false
                        }
                        showMemberTierLabelWorkItem = workItem
                        DispatchQueue.main.asyncAfter(deadline: .now() + 5, execute: workItem)
                    }
                    analytics.track(event: LoyaltyAnalytics.AccountLanding.showMemberTierCTA)
                    analytics.track(event: LoyaltyAnalytics.AccountLanding.renewUpgradeTooltipCTA)
                }
        }
        .overlay(totalNightsStayed.offset(y: initialFlag ? 20 : 0), alignment: initialFlag ? .center : .bottom)
        .overlay {
            // Milestones
            
            GeometryReader { reader in
                ForEach(milestones.indices, id: \.self) { index in
                    let milestone = milestones[index]
                    let point = milestonePoint(night: milestone, max: totalNights, size: reader.size)
                    let labelPoint = milestonePoint(night: milestone, max: totalNights, size: CGSize(width: reader.size.width + 48, height: reader.size.height + 24))
                    milestoneIcon(for: milestone)
                        .position(point)
                    if showMemberTierLabel, let tierLabel = memberTierLabel(tier: LoyaltyTier.allCases[index]) {
                        Text(tierLabel)
                            .textStyle(.bodyExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                            .position(x: labelPoint.x - 24, y: labelPoint.y - 24)
                            .accessibilityIdentifier("\(tierLabel)")
                    }
                }
                
                let point = milestonePoint(night: min(counter, totalNights), max: totalNights, size: reader.size)
                let leftAligned = counter < (totalNights / 2)
                
                if counter < totalNights && counter > 0 {
                    Button(action: {
                        showMemberMessage.toggle()
                        analytics.track(event: LoyaltyAnalytics.AccountLanding.renewUpgradeTooltipCTA)
                    }) {
                        Image(systemName: "circle.fill")
                            .resizable()
                            .frame(width: 10, height: 10)
                            .foregroundStyle(TintShapeStyle())
                    }
                    .position(point)
                    .accessibilityIdentifier("showMemberMessageButton")
                }
                
                if showMemberMessage, let memberTierMessage = memberTierMessage {
                    VStack(alignment: leftAligned ? .leading : .trailing, spacing: 0) {
                        Text(memberTierMessage)
                            .textStyle(.bodyExtraSmall)
                            .foregroundStyle(memberTierMessageFontColor)
                            .padding(.vertical, with: .spaceMedium)
                            .padding(.horizontal, with: .spaceDemiLarge)
                            .background(memberTierMessageBackgroundColor)
                            .background(.regularMaterial)
                            .clipShape(RoundedRectangle(cornerRadius: BorderStyleModifier.BorderRadius.borderRadiusMedium.radius))
                            .onGeometryChange(for: CGSize.self) { proxy in
                                proxy.size
                            } action: {
                                memberMessageSize = $0
                            }

                        TriangleShape()
                            .fill(.theme.solidOverlay.blurDark)
                            .background(.regularMaterial)
                            .frame(width: 16, height: 8)
                            .clipShape(TriangleShape())
                            .padding(.horizontal, with: .spaceDemiLarge)
                    }
                    .offset(
                        x: leftAligned ? (-40 + (memberMessageSize?.width ?? 0) / 2) : ( 0 - (memberMessageSize?.width ?? 0) / 2),
                        y: -12 - (memberMessageSize?.height ?? 0) / 2
                    )
                    .position(point)
                    .padding(.horizontal, 20)
                }
            }
            .padding()
            .animation(.easeInOut, value: counter)

        }
        .frame(height: 200)
        .tint(loyaltyTier.highlightColor())
        .onAppear {
            syncCounter(with: nightsStayed, animated: true)
        }
        .onChange(of: nightsStayed) { oldValue, newValue in
            guard oldValue != newValue else { return }
            syncCounter(with: newValue, animated: false)
        }
        .trackViewAnalytics(for: .onAppear) {
            LoyaltyAnalytics.AccountLanding.showMemberTierCTA
        }
        .onChange(of: showMemberMessage) { oldValue, newValue in
            if newValue && !oldValue {
                DispatchQueue.main.asyncAfter(deadline: .now() + 5) {
                    showMemberMessage = false
                    showMemberTierLabel = false
                }
            }
        }
        .appMargin()
    }
    
    func milestonePoint(night: Int, max: Int, size: CGSize) -> CGPoint {
        let percentage = Double(night) / Double(max)
        
        let angle = 180 - percentage * 180
        
        let radius = size.width / 2
        let midX = size.width / 2
        let midY = size.height
        
        let x = midX + radius * cos(angle * Double.pi / 180)
        let y = (midY + radius * sin(angle * Double.pi / 180))
       
        let point = CGPoint(x: x, y: -(y - size.height) + size.height)
        
        return point
    }
    
    func syncCounter(with nights: Int, animated: Bool) {
        guard nights > 0, nights != counter else { return }

        if animated {
            Task {
                try? await Task.sleep(nanoseconds: 1_300_000_000)
                guard !Task.isCancelled else { return }
                await MainActor.run {
                    withAnimation(.easeInOut(duration: 1.7)) {
                        runCounter()
                    }
                }
            }
        } else {
            counter = nights
        }
    }

    func runCounter() {
        let interval = 1.7 / Double(nightsStayed)
        timer = Timer.scheduledTimer(withTimeInterval: interval, repeats: true) { _ in
            MainActor.assumeIsolated {
                if counter < nightsStayed {
                    counter += 1
                } else {
                    if !memberTierMessageAlreadyDisplayed {
                        memberTierMessageAlreadyDisplayed = true
                        showMemberMessage = true
                    }
                    timer?.invalidate()
                }
            }
        }
    }
    
    func memberTierLabel(tier: LoyaltyTier) -> LocalizedStringResource? {
        switch (tier) {
        case .silver:
            return .Loyalty.loyaltyTierLevelNameSilver
        case .gold:
            return .Loyalty.loyaltyTierLevelNameGold
        case .platinum:
            return .Loyalty.loyaltyTierLevelNamePlatinum
        case .titanium:
            return .Loyalty.loyaltyTierLevelNameTitanium
        case .ambassador:
            return .Loyalty.loyaltyTierLevelNameAmbassador
        default:
            return nil
        }
    }
}


struct MilestoneFlip: ViewModifier {
    @Environment(\.colorScheme) var colorScheme
    @Environment(\.colorTheme) var colorTheme
    var checked: Bool = false

    var offColor: Color {
        colorScheme == .dark ?
            .white :
        colorTheme.backgroundColor.actionTertiary.colorValue
    }
    
    func body(content: Content) -> some View {
        if checked {
            content
                .foregroundStyle(offColor, TintShapeStyle())
        } else {
            content
                .foregroundStyle(TintShapeStyle(), offColor)
        }
    }
}


// Define the ArcShape to represent progress as a half-circle
struct ArcShape: Shape {
    var progress: Double = 1.0
    
    func path(in rect: CGRect) -> Path {
        var path = Path()
        path.addArc(
            center: CGPoint(x: rect.midX, y: rect.size.height),
            radius: rect.width / 2,
            startAngle: .degrees(180),
            endAngle: .degrees(180 + 180 * progress),
            clockwise: false
        )
        
        
        return path
    }
}

struct TriangleShape: Shape {
    func path(in rect: CGRect) -> Path {
        var path = Path()
        path.move(to: CGPoint(x: 0, y: 0))
        path.addLine(to: CGPoint(x: rect.width, y: 0))
        path.addLine(to: CGPoint(x: rect.midX, y: rect.height))
        path.addLine(to: CGPoint(x: 0, y: 0))
        return path
    }
}

struct Milestone: View {
    @Environment(\.colorScheme) var colorScheme
    @Environment(\.colorTheme) var colorTheme
    let value: Int
    let checked: Bool
    
    func foregroundColor(_ checked: Bool) -> AnyShapeStyle {
        if checked {
            AnyShapeStyle(TintShapeStyle())
        } else {
            AnyShapeStyle(colorTheme.backgroundColor.actionTertiary.colorValue)
            
        }
    }
    
    var body: some View {
        Circle()
            .frame(width: 16, height: 16)
            .foregroundStyle(foregroundColor(checked))
            .overlay {
                if checked {
                    Image(systemName: "checkmark")
                        .foregroundStyle(colorScheme == .dark ? AnyShapeStyle(.white) :  AnyShapeStyle(foregroundColor(!checked)))
                        .font(Font.marriott(name: .swiss721BT_Medium, size: 9))
                        .accessibilityIdentifier("milestoneCompleted")
                } else {
                    Text("\(value)")
                        .foregroundStyle(.theme.text.alternate)
                        .font(Font.marriott(name: .swiss721BT_Medium, size: 9))
                        .accessibilityIdentifier("milestone\(value)Value")
                }
            }

    }
}


#Preview("Gauge", traits: .chinese, .loyalty) {
    @Previewable @Environment(\.colorTheme) var theme
    
    VStack {
        ScrollView {
            MilestoneGauge(loyaltyTier: .member, nightsStayed: 6, totalRevenue: 0, eliteNightsToRenewCurrent: 0, eliteNightsToAchieveNext: 4, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .silver, nightsStayed: 17, totalRevenue: 0, eliteNightsToRenewCurrent: 10, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .gold, nightsStayed: 27, totalRevenue: 0, eliteNightsToRenewCurrent: 10, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .platinum, nightsStayed: 62, totalRevenue: 0, eliteNightsToRenewCurrent: 10, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .titanium, nightsStayed: 86, totalRevenue: 22999, eliteNightsToRenewCurrent: 10, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .titanium, nightsStayed: 86, totalRevenue: 22999, eliteNightsToRenewCurrent: 0, eliteNightsToAchieveNext: 10, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .titanium, nightsStayed: 86, totalRevenue: 22999, eliteNightsToRenewCurrent: 0, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .titanium, nightsStayed: 86, totalRevenue: 22999, eliteNightsToRenewCurrent: 14, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .ambassador, nightsStayed: 122, totalRevenue: 22999, eliteNightsToRenewCurrent: 0, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .ambassador, nightsStayed: 122, totalRevenue: 23000, eliteNightsToRenewCurrent: 0, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
        }
        .safeAreaPadding(.vertical)
        
    }
    .background {
        theme.backgroundColor.contentBackground.colorValue
    }
    .ignoresSafeArea()
}

#Preview("GaugeInitial", traits: .chinese, .loyalty) {
    @Previewable @Environment(\.colorTheme) var theme
    
    VStack {
        ScrollView {
            MilestoneGauge(loyaltyTier: .member, nightsStayed: 0, totalRevenue: 0, eliteNightsToRenewCurrent: 10, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .silver, nightsStayed: 0, totalRevenue: 0, eliteNightsToRenewCurrent: 10, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .gold, nightsStayed: 0, totalRevenue: 0, eliteNightsToRenewCurrent: 10, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .platinum, nightsStayed: 0, totalRevenue: 0, eliteNightsToRenewCurrent: 10, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .titanium, nightsStayed: 0, totalRevenue: 22999, eliteNightsToRenewCurrent: 10, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            
            MilestoneGauge(loyaltyTier: .ambassador, nightsStayed: 0, totalRevenue: 22999, eliteNightsToRenewCurrent: 0, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
        }
        .safeAreaPadding(.vertical)
    }
    .background {
        theme.backgroundColor.contentBackground.colorValue
    }
    .ignoresSafeArea()
}

#Preview("Ambassador Gauge", traits: .chinese, .loyalty) {
    VStack {
        
        MilestoneGauge(loyaltyTier: .ambassador, nightsStayed: 122, totalRevenue: 23000, eliteNightsToRenewCurrent: 0, eliteNightsToAchieveNext: 0, memberTierMessageAlreadyDisplayed: Binding.constant(false))
            .padding(.horizontal, 50)
    
    }
}

#Preview("Circlular Milestones", traits: .chinese, .loyalty) {
    let numbers = [0, 10, 25, 50, 75, 100]
    
    VStack(spacing: 0) {
    
        ForEach(numbers, id: \.self) { index in
            HStack {
                Milestone(value: index, checked: false)
                Divider()
                    .frame(height: 10)
                Image(systemName: "\(index).circle.fill")
                    .resizable()
                    .frame(width: 16, height: 16)
            }
            .padding()
            Divider()
        }
    }
    .tint(Color.red)
}

