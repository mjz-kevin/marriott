//
//  GroupBookingDescriptionView.swift
//  MarriottSearch
//
//  Created by layne on 2026/9/17.
//  
//
    

import Common
import CommonUI
import SwiftUI

extension GroupBooking.Screen {
    struct DescriptionView: View {
        let event: GroupsReslinkEvent
        let tracker: GroupBookingHeaderTracker
        @State private var isDescriptionExpanded = false
        @State private var descriptionWidth: CGFloat = 0
        @State private var webURL: URL?
        private let collapsedLineLimit = 3
        private var name: String {
            event.name
        }
        private var description: String {
            event.description.withoutHTMLTags
        }
        private var firstLink: GroupsReslinkEvent.CustomLink? {
            event.customLinks.first
        }
        private var secondLink: GroupsReslinkEvent.CustomLink? {
            if event.customLinks.count > 1 {
                event.customLinks[1]
            } else {
                nil
            }
        }
        
        private var titleView: some View {
            VStack(alignment: .leading, spacing: .space.medium) {
                if !event.name.isEmpty {
                    Text(event.name)
                        .textStyle(.subtitleXLarge)
                        .foregroundStyle(.theme.text.default)
                }
                
                Text(EventDateFormatter.display(start: event.startDate, end: event.endDate))
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
            }
        }
        
        @ViewBuilder
        private var descriptionView: some View {
            if !description.isEmpty {
                VStack(alignment: .leading, spacing: .space.medium) {
                    Text(description)
                        .textStyle(.bodySmall)
                        .foregroundStyle(.theme.text.default)
                        .lineLimit(isDescriptionExpanded ? nil : collapsedLineLimit)
                        .fixedSize(horizontal: false, vertical: true)
                        .onGeometryChange(for: CGFloat.self, of: \.size.width) { newValue in
                            descriptionWidth = newValue
                        }
                    
                    if shouldShowSeeMore {
                        Button {
                            let wasExpanded = isDescriptionExpanded
                            withAnimation(.easeInOut(duration: 0.2)) {
                                isDescriptionExpanded.toggle()
                            }
                            if GroupBooking.Tracking.shouldTrackDescriptionExpand(wasExpanded: wasExpanded) {
                                tracker.trackDescriptionExpand()
                            }
                        } label: {
                            Text(
                                isDescriptionExpanded
                                ? .groupBookingCollapse
                                : .groupBookingViewMore
                            )
                            .textStyle(.bodySmallUnderline)
                            .foregroundStyle(.theme.text.default)
                            .underline()
                        }
                    }
                }
            }
        }
        
        @ViewBuilder
        private var customLinksView: some View {
            if let firstLink {
                HStack(alignment: .top) {
                    customLink(firstLink, position: 1)
                    Spacer()
                    if let secondLink {
                        customLink(secondLink, position: 2)
                    }
                }
            }
        }
        
        private var shouldShowSeeMore: Bool {
            descriptionLineCount > collapsedLineLimit
        }
        
        private var descriptionLineCount: Int {
            guard !description.isEmpty, descriptionWidth > 0 else { return 0 }

            let typography = TextStyleModifier.Style.bodySmall.values
            let attributed = NSAttributedString(
                string: description,
                attributes: [
                    .font: typography.font,
                    .kern: typography.kerning,
                    .paragraphStyle: typography.makeParagraphStyle()
                ]
            )
            let boundingRect = attributed.boundingRect(
                with: CGSize(width: descriptionWidth, height: .greatestFiniteMagnitude),
                options: [.usesLineFragmentOrigin, .usesFontLeading],
                context: nil
            )
            let lineHeight = typography.lineHeight
            guard lineHeight > 0 else { return 0 }
            return Int(ceil((boundingRect.height - 0.01) / lineHeight))
        }

        var body: some View {
            VStack(alignment: .leading, spacing: .space.large) {
                titleView
                descriptionView
                customLinksView
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, .spaceRole.appMargin)
            .sheet(item: $webURL) { url in
                WrappedWebView(url: url, needDismiss: false)
            }
        }
        
        private func customLink(_ link: GroupsReslinkEvent.CustomLink, position: Int) -> some View {
            TertiaryButton(
                .init(stringLiteral: link.name),
                type: .rightIcon(icon: .system(type: .external_arrow))
            ) {
                tracker.trackCustomLinkClick(linkPosition: position)
                openLink(url: link.url)
            }
        }
        
        private func openLink(url: URL) {
            if url.isWebURL {
                webURL = url
            }
        }
    }
}

enum EventDateFormatter {
    private static let calendarDayTimeZone: TimeZone = .gmt8

    private static let yearMonthDayWeekday = MarriottDateFormatProfile.custom(
        .custom("yyyy年M月d日 EEE")
    )
    private static let monthDayWeekday = MarriottDateFormatProfile.custom(
        .custom("M月d日 EEE")
    )

    static func display(start: Date, end: Date?) -> String {
        let startLocal = LocalDate(from: start, timeZone: calendarDayTimeZone)
        let startValue = marriottDate(for: startLocal)

        guard let end else {
            return format(startValue, yearMonthDayWeekday)
        }

        let endLocal = LocalDate(from: end, timeZone: calendarDayTimeZone)
        let endValue = marriottDate(for: endLocal)

        if startLocal == endLocal {
            return format(startValue, yearMonthDayWeekday)
        }

        if startLocal.year != endLocal.year {
            let startText = format(startValue, .chineseYearMonthDay)
            let endText = format(endValue, .chineseYearMonthDay)
            return "\(startText) - \(endText)"
        }

        let startText = format(startValue, yearMonthDayWeekday)
        let endText = format(endValue, monthDayWeekday)
        return "\(startText) - \(endText)"
    }

    private static func marriottDate(for day: LocalDate) -> MarriottDate {
        .calendarDay(year: day.year, month: day.month, day: day.day)
    }

    private static func format(_ value: MarriottDate, _ profile: MarriottDateFormatProfile) -> String {
        (try? value.formatted(profile, timeZone: calendarDayTimeZone)) ?? ""
    }
}

private extension String {
    var withoutHTMLTags: String {
        self.replacingOccurrences(of: "<[^>]*>", with: "", options: .regularExpression)
    }
}

#Preview {
    let event = GroupsReslinkEvent(
        id: "preview",
        name: "示例团体活动",
        description: "活动说明预览",
        startDate: Date(),
        endDate: nil,
        imageURLs: [],
        customLinks: [],
        isActive: true,
        properties: []
    )
    GroupBooking.Screen.DescriptionView(
        event: event,
        tracker: GroupBookingHeaderTracker(
            parameters: ReslinkParameters(eventId: "preview", reslinkType: .group),
            event: event,
            send: { _, _ in }
        )
    )
}

