//
//  SwiftUIView.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 5/13/25.
//

import SwiftUI
import CommonUI
import LinkPresentation
import UIKit

struct ShareSheetView: View {
    @Environment(\.dismiss) var dismiss
    @Environment(LoyaltyEnvironment.self) var loyaltyEnvironment
    @State private var imageToShare: UIImage? = nil
    
    var body: some View {
        let achievementsCard = createAchievementsCardView()
        
        VStack(alignment: .leading, spacing: 0) {
            HStack {
                Spacer()
                Button {
                    dismiss()
                } label: {
                    Image(icon: .system(type: .clear))
                }
                .foregroundStyle(.theme.icon.default)
                .accessibilityIdentifier("dismissShareButton")
            }
            .padding(.vertical, with: .spaceXLarge)
            Text(Localizable.title)
                .textStyle(.subtitleExtraLarge)
                .padding(.bottom, with: .spaceLarge)
                .accessibilityIdentifier("shareTitle")
            VStack(spacing: 0) {
                Text(Localizable.message)
                    .textStyle(.bodySmall)
                    .padding(.vertical, with: .demiXLarge)
                    .accessibilityIdentifier("shareMessage")
            }
            
            achievementsCard
            Spacer()
        }
        .appMargin()
        .backgroundStyle(.theme.background.content)
        .overlay(alignment: .bottom) {
            VStack(spacing: 0) {
                HorizontalDivider()
                PrimaryButton(Localizable.share) {
                    imageToShare = renderShareImage(from: achievementsCard)
                }
                .padding(.top, with: .spaceLarge)
                .padding(.horizontal, with: .spaceXLarge)
                .accessibilityIdentifier("shareSheetCTA")
            }
        }
        .frame(maxHeight: .infinity)
        .sheet(isPresented: Binding(get: {
            imageToShare != nil
        }, set: { newValue in
            imageToShare = nil
        })) {
            if let imageToShare {
                let itemSource = ImageItemSource(image: imageToShare)
                ShareSheet(activityItems: [itemSource])
            }
        }
    }

    private func renderShareImage<Content: View>(from content: Content) -> UIImage? {
        let renderer = ImageRenderer(content: content)
        // At least @3x pixel density; avoids blurry exports when scale defaults to 1 or scale metadata is lost.
        renderer.scale = max(UIScreen.main.scale, 3.0)
        return renderer.uiImage
    }
    
    func createAchievementsCardView() -> some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(spacing: 0) {
                HStack(spacing: 0) {
                    Image(icon: .loyalty(type: .elite_status))
                        .resizable()
                        .frame(width: 24, height: 24)
                        .accessibilityIdentifier("achievementCardImage")
                    Text(tier.localizedName)
                        .textStyle(.labelExtraSmall)
                        .accessibilityIdentifier("achievementCardTier")
                }
                Spacer(minLength: 0)
                Image("BonvoyLogo", bundle: .module)
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(height: 28)
            }
            .frame(maxWidth: .infinity)

            HStack(alignment: .top, spacing: 0) {
                VStack(alignment: .leading, spacing: 0) {
                    Text(Localizable.totalPoints)
                        .textStyle(.overline)
                        .padding(.top, 28)
                        .accessibilityIdentifier("achievementCardPointsLabel")
                    numberText(loyaltyEnvironment.guestInformation?.guestProfile.currentPointsTotal)
                        .textStyle(.subtitleLarge)
                        .accessibilityIdentifier("achievementCardPoints")

                    Spacer()

                    Text(Localizable.loyaltyYears)
                        .textStyle(.overline)
                        .lineLimit(2)
                        .accessibilityIdentifier("achievementCardYearsLabel")
                        .padding(.top, 28)
                    numberText(loyaltyYears)
                        .textStyle(.subtitleLarge)
                        .accessibilityIdentifier("achievementCardYears")
                }
                .frame(maxWidth: .infinity)

                VStack(alignment: .leading, spacing: 0) {
                    Text(Localizable.nightsThisYear)
                        .textStyle(.overline)
                        .padding(.top, 28)
                        .accessibilityIdentifier("achievementCardNightsLabel")
                    numberText(loyaltyEnvironment.guestInformation?.loyaltyInformation.rewardsSummary.first?.totalNights)
                        .textStyle(.subtitleLarge)
                        .accessibilityIdentifier("achievementCardNights")

                    Spacer()

                    Text(Localizable.lifetimeNights)
                        .textStyle(.overline)
                        .lineLimit(2)
                        .accessibilityIdentifier("achievementCardLifetimeNightsLabel")
                    numberText(loyaltyEnvironment.guestInformation?.loyaltyInformation.rewards.eliteLifetimeNights)
                        .textStyle(.subtitleLarge)
                        .accessibilityIdentifier("achievementCardLifetimeNights")
                }
                .frame(maxWidth: .infinity)
            }
        }
        .padding(.top, 20)
        .padding(.bottom, with: .spaceLarge)
        .padding(.horizontal, with: .demiXLarge)
        .frame(width: 328, height: 228)
        .background {
            GradientCardBackground(colors: tier.bannerGradientColor)
        }
        .clipShape(RoundedRectangle(cornerRadius: 14))
        .shadow(type: .shadow02)
        .foregroundColor(ColorPaletteToken.Standard.base20.colorValue)
    }
    
    @ViewBuilder
    func numberText(_ number: Int?) -> some View {
        if let number = number {
            Text(number, format: .number)
        } else {
            Text("-")
        }
    }
    
    var tier: LoyaltyTier {
        loyaltyEnvironment.currentTier ?? .member
    }
    
    var loyaltyYears: Int? {
        if let enrollmentDate = loyaltyEnvironment.guestInformation?.loyaltyInformation.rewards.enrollmentDate {
            return Calendar.current.dateComponents([.year], from: enrollmentDate, to: Date()).year
        } else {
            return nil
        }
    }
    
    struct ShareSheet: UIViewControllerRepresentable {
        let activityItems: [Any]
        var applicationActivities: [UIActivity]? = nil

        func makeUIViewController(context: Context) -> UIActivityViewController {
            UIActivityViewController(activityItems: activityItems, applicationActivities: nil)
        }

        func updateUIViewController(_ uiViewController: UIActivityViewController, context: Context) {
        }
    }
    
    class ImageItemSource: NSObject, UIActivityItemSource {
        let image: UIImage
        
        init(image: UIImage) {
            self.image = image
        }
        
        func activityViewControllerPlaceholderItem(_ activityViewController: UIActivityViewController) -> Any {
            return image
        }

        func activityViewController(_ activityViewController: UIActivityViewController,
                                    itemForActivityType activityType: UIActivity.ActivityType?) -> Any? {
            return image
        }
        func activityViewControllerLinkMetadata(_ activityViewController: UIActivityViewController) -> LPLinkMetadata? {
            let metadata = LPLinkMetadata()
            metadata.title = String(localized: Localizable.sharePreviewTitle)
            metadata.imageProvider = NSItemProvider(object: image)
            return metadata
        }
    }
    
    struct Localizable {
        
        static var title: LocalizedStringResource {
            .init(
                "share_sheet_title",
                defaultValue: "Share Your Achievements",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Share Sheet - Title"
            )
        }
        
        static var message: LocalizedStringResource {
            .init(
                "share_sheet_message",
                defaultValue: "Feel free to brag a little! Show off your Marriott Bonvoy travel journey with this quick-view card that highlights all your achievements to date.",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Share Sheet - Message"
            )
        }
        
        static var totalPoints: LocalizedStringResource {
            .init(
                "share_sheet_total_points",
                defaultValue: "TOTAL POINTS",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Share Sheet - Total Points"
            )
        }
        
        static var loyaltyYears: LocalizedStringResource {
            .init(
                "share_sheet_loyalty_years",
                defaultValue: "LOYALTY YEARS",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Share Sheet - Loyalty Years"
            )
        }
        
        static var nightsThisYear: LocalizedStringResource {
            .init(
                "share_sheet_nights_this_year",
                defaultValue: "NIGHTS THIS YEAR",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Share Sheet - Nights this Year"
            )
        }
        
        static var lifetimeNights: LocalizedStringResource {
            .init(
                "share_sheet_lifetime_nights",
                defaultValue: "LIFETIME NIGHTS",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Share Sheet - Lifetime Nights"
            )
        }
        
        static var share: LocalizedStringResource {
            .init(
                "share_sheet_cta",
                defaultValue: "Share",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Share Sheet - CTA"
            )
        }
        
        static var sharePreviewTitle: LocalizedStringResource {
            .init(
                "share_sheet_preview_title",
                defaultValue: "Check out my Marriott Bonvoy achievements!",
                table: "Loyalty",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Share Sheet - Preview Titlte"
            )
        }
    }
}

#Preview(traits: .loyalty) {
    VStack {
        ShareSheetView()
    }
}
