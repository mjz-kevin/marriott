//
//  ProgrammaticRefresh.swift
//  MarriottTrips
//

import SwiftUI
import UIKit

extension View {
    func programmaticRefresh(isRefreshing: Bool) -> some View {
        background(ProgrammaticRefreshControl(isRefreshing: isRefreshing))
    }
}

private struct ProgrammaticRefreshControl: UIViewRepresentable {
    let isRefreshing: Bool

    func makeCoordinator() -> Coordinator {
        Coordinator()
    }

    func makeUIView(context: Context) -> UIView {
        UIView(frame: .zero)
    }

    func updateUIView(_ uiView: UIView, context: Context) {
        context.coordinator.update(isRefreshing: isRefreshing, from: uiView)
    }

    static func dismantleUIView(_ uiView: UIView, coordinator: Coordinator) {
        coordinator.stopRefreshing()
    }

    @MainActor
    final class Coordinator {
        private weak var refreshControl: UIRefreshControl?
        private var lookupTask: Task<Void, Never>?
        private var startedProgrammatically = false

        func update(isRefreshing: Bool, from markerView: UIView) {
            lookupTask?.cancel()

            guard isRefreshing else {
                stopRefreshing()
                return
            }

            lookupTask = Task { @MainActor [weak self, weak markerView] in
                guard let self, let markerView else { return }

                for _ in 0..<20 {
                    guard !Task.isCancelled else { return }

                    if let scrollView = markerView.refreshableScrollView,
                       let refreshControl = scrollView.refreshControl {
                        beginRefreshing(refreshControl, in: scrollView)
                        return
                    }

                    try? await Task.sleep(for: .milliseconds(50))
                }
            }
        }

        func stopRefreshing() {
            lookupTask?.cancel()
            lookupTask = nil

            guard startedProgrammatically else { return }
            refreshControl?.endRefreshing()
            startedProgrammatically = false
            refreshControl = nil
        }

        private func beginRefreshing(_ refreshControl: UIRefreshControl, in scrollView: UIScrollView) {
            self.refreshControl = refreshControl

            guard !refreshControl.isRefreshing else { return }

            let restingOffset = -scrollView.adjustedContentInset.top
            guard scrollView.contentOffset.y >= restingOffset - 1 else { return }

            startedProgrammatically = true
            refreshControl.beginRefreshing()
            refreshControl.layoutIfNeeded()

            let refreshHeight = max(refreshControl.bounds.height * 0.8, 44)
            scrollView.setContentOffset(
                CGPoint(x: scrollView.contentOffset.x, y: restingOffset - refreshHeight),
                animated: false
            )
        }
    }
}

private extension UIView {
    var refreshableScrollView: UIScrollView? {
        var ancestor: UIView? = self
        while let view = ancestor {
            if let scrollView = view as? UIScrollView, scrollView.refreshControl != nil {
                return scrollView
            }
            ancestor = view.superview
        }

        guard let window else { return nil }
        let markerFrame = convert(bounds, to: window)
        let scrollViews = window.refreshableScrollViews.filter {
            !$0.isHidden
                && $0.alpha > 0
                && $0.window != nil
                && $0.visibleIntersectionArea(with: markerFrame, in: window) > 0
        }

        return scrollViews.max { lhs, rhs in
            lhs.visibleIntersectionArea(with: markerFrame, in: window)
                < rhs.visibleIntersectionArea(with: markerFrame, in: window)
        }
    }

    var refreshableScrollViews: [UIScrollView] {
        let current = (self as? UIScrollView).flatMap { $0.refreshControl == nil ? nil : $0 }
        return (current.map { [$0] } ?? []) + subviews.flatMap(\.refreshableScrollViews)
    }
}

private extension UIScrollView {
    func visibleIntersectionArea(with rect: CGRect, in view: UIView) -> CGFloat {
        let frameInView = convert(bounds, to: view)
        let intersection = frameInView.intersection(rect)
        guard !intersection.isNull else { return 0 }
        return intersection.width * intersection.height
    }
}
