//
//  GroupBookingScreen.swift
//  MarriottSearch
//

import Common
import CommonUI
import SwiftUI

extension GroupBooking {
    struct Screen: View {
        @Environment(\.dismiss) private var dismiss
        @Environment(\.snackbar) private var snackbar
        @Environment(\.tracker) private var tracker
        @Environment(SearchEnvironment.self) private var searchEnvironment
        @State private var safeAreaInsets: EdgeInsets = EdgeInsets()
        @State private var viewModel: GroupBookingViewModel?

        let parameters: ReslinkParameters

        var body: some View {
            CardOverlayScrollView(
                background: {
                    heroImageView
                        .overlay(alignment: .topLeading) {
                            SquareButton(
                                icon: .system(type: .arrow_back),
                                action: {
                                    headerTracker.trackGoBack(buttonPosition: Tracking.ButtonPosition.hero)
                                    dismiss()
                                }
                            )
                            .offset(x: .spaceRole.appMargin, y: safeAreaInsets.top)
                        }
                },
                content: {
                    VStack(alignment: .leading, spacing: 0) {
                        descriptionView
                        propertySectionsView
                    }
                    .padding(.top, .space.xLarge)
                    .frame(maxWidth: .infinity, alignment: .center)
                    .background(.theme.background.content)
                    .ignoresSafeArea(edges: .bottom)
                },
                stickyHeader: {
                    StickyHeader(title: viewModel?.event?.name ?? "") {
                        headerTracker.trackGoBack(buttonPosition: Tracking.ButtonPosition.topBar)
                        dismiss()
                    }
                }
            )
            .toolbarVisibility(.hidden, for: .navigationBar)
            .background(.theme.background.content)
            .onGeometryChange(for: EdgeInsets.self, of: \.safeAreaInsets, action: { newValue in
                safeAreaInsets = newValue
            })
            .oneTimeTask {
                if viewModel == nil {
                    viewModel = GroupBookingViewModel(
                        parameters: parameters,
                        service: searchEnvironment.groupBookingService
                    )
                }
                guard let viewModel else { return }
                await viewModel.loadEvent()
                if viewModel.event != nil {
                    headerTracker.trackHeaderExposure()
                }
                if let loadError = viewModel.loadError {
                    snackbar.show(
                        message: loadError.localizedDescription,
                        icon: .system(type: .alert),
                        style: .error,
                        actions: [
                            .button(icon: .system(type: .clear), style: .theme.text.defaultReverse),
                        ]
                    )
                    DispatchQueue.main.asyncAfter(deadline: .now() + 3) {
                        dismiss()
                    }
                }
            }
            .hideBonvoyTabBar()
        }

        private var headerTracker: GroupBookingHeaderTracker {
            GroupBookingHeaderTracker(
                parameters: parameters,
                event: viewModel?.event,
                tracker: tracker
            )
        }

        @ViewBuilder
        private var heroImageView: some View {
            if let event = viewModel?.event {
                HeroView(imageURLs: event.imageURLs, tracker: headerTracker)
            } else {
                SkeletonImage()
                    .ignoresSafeArea(edges: [.horizontal, .top])
                    .frame(maxWidth: .infinity, alignment: .center)
                    .aspectRatio(375 / 270, contentMode: .fill)
            }
        }

        @ViewBuilder
        private var descriptionView: some View {
            VStack(alignment: .leading, spacing: .space.demiXLarge) {
                if let event = viewModel?.event {
                    DescriptionView(event: event, tracker: headerTracker)
                } else {
                    DescriptionSkeleton()
                }
                
                HorizontalDivider()
                    .padding(.horizontal, .space.xLarge)
            }
        }

        @ViewBuilder
        private var propertySectionsView: some View {
            if let event = viewModel?.event {
                ListView(event: event)
            } else {
                VStack(alignment: .leading, spacing: .space.demiXLarge) {
                    PropertySectionSkeleton()
                    PropertySectionSkeleton()
                }
            }
        }
    }
}
