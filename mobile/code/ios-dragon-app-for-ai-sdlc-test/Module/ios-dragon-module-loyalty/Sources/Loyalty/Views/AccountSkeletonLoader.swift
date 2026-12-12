//
//  AccountSkeletonLoader.swift
//  Loyalty
//
//  Created by Sebastian Dombrowski on 4/16/25.
//

import SwiftUI
import CommonUI

struct AccountSkeletonLoader: View {
    @Environment(\.colorScheme) var colorScheme
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                accountHeaderSkeleton
                HorizontalDivider()
                    .padding(.vertical, with: .spaceDemiLarge)
                accountSummarySkeleton
                HorizontalDivider()
                walletHubSkeleton
            }
            .background(.theme.background.content)
            Spacer()
        }
        .scrollDisabled(true)
    }

    private var accountHeaderSkeleton: some View {
        HStack(alignment: .center, spacing: .space.large) {
            Circle()
                .skeletonLoader()
                .frame(width: SpaceToken.demiXLarge.size)

            VStack(alignment: .leading, spacing: SpaceToken.spaceSmall.size) {
                SkeletonText(size: .small, length: .customWidth(78))
                SkeletonText(length: .customWidth(156))
            }
            Spacer()
        }
        .frame(height: SpaceToken.demiXLarge.size)
        .padding(.horizontal, with: .spaceXLarge)
        .padding(.top, with: .spaceXLarge)
    }

    private var accountSummarySkeleton: some View {
        VStack(alignment: .leading, spacing: 0) {
            Arc(startAngle: .degrees(0), endAngle: .degrees(180), clockwise: true)
                .stroke(colorScheme == .dark ? ColorPaletteToken.Supplemental.neutral45.colorValue : ColorPaletteToken.Standard.neutral20.colorValue, lineWidth: 4)
                .frame(width: 280, height: 140)
                .frame(maxWidth: .infinity)

            SkeletonText(size: .small, length: .customWidth(110), alignment: .center)
            SkeletonText(size: .custom(height: 48), length: .full)
                .padding(.top, with: .spaceXLarge)
            SkeletonText(size: .custom(height: 48), length: .full)
                .padding(.top, with: .spaceMedium)
            SkeletonImage()
                .frame(height: SpaceToken.spaceMedium.size)
                .frame(maxWidth: .infinity)
                .padding(.top, with: .demiXLarge)
        }
        .padding(.horizontal, with: .spaceXLarge)
        .padding(.bottom, with: .demiXLarge)
    }

    private var walletHubSkeleton: some View {
        VStack(alignment: .leading, spacing: SpaceToken.demiXLarge.size) {
            HStack(alignment: .center, spacing: SpaceToken.spaceMedium.size) {
                Circle()
                    .frame(width: .spaceRole.iconDefault, height: .spaceRole.iconDefault)
                    .skeletonLoader()
                    .clipShape(Circle())

                Capsule()
                    .frame(width: 78, height: 24)
                    .skeletonLoader()
                    .clipShape(Capsule())
            }

            walletCardSkeleton

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(alignment: .top, spacing: SpaceToken.spaceLarge.size) {
                    ForEach(0..<4, id: \.self) { _ in
                        actionCardSkeleton
                    }
                }
                .padding(.vertical, 4)
                .padding(.trailing, SpaceToken.spaceXLarge.size)
            }
            .padding(.trailing, -SpaceToken.spaceXLarge.size)
        }
        .padding(with: .spaceXLarge)
    }

    private var walletCardSkeleton: some View {
        StandardCard(cardType: .type1) {
            VStack(spacing: 0) {
                HStack(alignment: .top, spacing: SpaceToken.spaceLarge.size) {
                    VStack(alignment: .leading, spacing: SpaceToken.spaceMedium.size) {
                        HStack(spacing: SpaceToken.spaceMedium.size) {
                            SkeletonText(size: .small, length: .customWidth(39))
                            SkeletonText(size: .small, length: .customWidth(156))
                        }
                        SkeletonText(size: .large, length: .customWidth(78))
                    }

                    Spacer(minLength: 0)
                    VStack {
                        Spacer()
                        SkeletonText(size: .medium, length: .customWidth(112), alignment: .trailing)
                            .clipShape(Capsule())
                    }
                }
                .padding(SpaceToken.spaceLarge.size)

                Divider()

                HStack(spacing: 0) {
                    statColumnSkeleton

                    Divider()
                        .frame(height: 54)

                    statColumnSkeleton
                        .padding(.leading, SpaceToken.spaceLarge.size)
                }
                .padding(SpaceToken.spaceLarge.size)

                Divider()

                SkeletonText(size: .small, length: .customWidth(88), alignment: .center)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, SpaceToken.spaceLarge.size)
            }
        }
    }

    private var statColumnSkeleton: some View {
        VStack(alignment: .leading, spacing: SpaceToken.spaceSmall.size) {
            Capsule()
                .frame(width: 39, height: 8)
                .skeletonLoader()
                .clipShape(Capsule())
            Capsule()
                .frame(width: 39, height: 24)
                .skeletonLoader()
                .clipShape(Capsule())
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var actionCardSkeleton: some View {
        StandardCard(cardType: .type10) {
            VStack(alignment: .leading, spacing: 0) {
                HStack {
                    Spacer()
                    Circle()
                        .skeletonLoader()
                        .frame(width: 40, height: 40)
                }

                Spacer(minLength: 0)

                VStack(alignment: .leading, spacing: SpaceToken.spaceSmall.size) {
                    SkeletonText(size: .small, length: .customWidth(60))
                    SkeletonText(size: .custom(height: 14), length: .customWidth(84))
                }
            }
            .padding(SpaceToken.spaceLarge.size)
            .frame(width: 151, height: 100, alignment: .leading)
            .background(.theme.background.bonvoyWhite)
        }
        .shadow(type: .shadow02)
    }
}

private struct Arc: Shape {
    var startAngle: Angle
    var endAngle: Angle
    var clockwise: Bool

    func path(in rect: CGRect) -> Path {
        var path = Path()
        path.addArc(center: CGPoint(x: rect.midX, y: rect.midY), radius: rect.width / 2, startAngle: .degrees(0), endAngle: .degrees(180), clockwise: true)
        return path.offsetBy(dx: 0, dy: rect.midY)
    }
}

#Preview {
    AccountSkeletonLoader()
}
