//
//  DiningDetailsInfoView.swift
//  MarriottBooking
//
//  Created by John Suarez on 6/27/25.
//

import CommonData
import CommonUI
import SwiftUI

extension SearchHotelDetail {
    public struct DiningDetailInfoView: View {
        @Environment(\.colorTheme) private var colorTheme
        @Environment(\.hotelBrand) private var brand
        @Environment(\.openURL) var openURL

        var restaurant: Property.Restaurant
        var primaryCtaLabel: String?

        public init(restaurant: Property.Restaurant, primaryCtaLabel: String? = nil) {
            self.restaurant = restaurant
            self.primaryCtaLabel = primaryCtaLabel
        }

        public var body: some View {
            VStack(alignment: .leading) {
                // Name
                Text(restaurant.name)
                    .textStyle(.subtitleExtraLarge)
                    .padding(.bottom, .space.medium)

                // Amenity Bullets
                HStack(alignment: .top) {
                    if let cuisineTxt = restaurant.cuisineDescription {
                        Text(cuisineTxt)
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                            .padding(.trailing, .space.small)
                        Text("•")
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                            .padding(.trailing, .space.small)
                    }
                    if let attireTxt = restaurant.attireDescription {
                        Text(attireTxt)
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                            .padding(.trailing, .space.small)
                        Text("•")
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                            .padding(.trailing, .space.small)
                    }
                    if !restaurant.onProperty,
                       let distance = restaurant.distance
                    {
                        let distanceKm = distance / 1000
                        Text("\(distanceKm) km")
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                    } else {
                        Text(.HotelDetail.atThisHotel)
                            .textStyle(.labelExtraSmall)
                            .foregroundStyle(.theme.text.alternate)
                    }
                }
                .padding(.bottom, .space.large)

                // Description
                Text(restaurant.desc)
                    .textStyle(.bodySmall)
                    .padding(.bottom, .space.demiXLarge)

                // Operating Hours
                OperatingHoursView(
                    operatingHours: restaurant.operatingHours
                )
                .padding(.bottom, with: .spaceDemiLarge)

                if let firstContactNumber = restaurant.contactInformation?.numbers.first, primaryCtaLabel != "Call Restaurant" {
                    Divider()
                        .padding(.bottom, .space.large)
                    ListLink(
                        LocalizedStringResource(stringLiteral: "Call Restaurant"),
                        leadingIcon: .system(type: .phone)
                    ) {
                        let phone = firstContactNumber.phoneNumber
                        var cleanPhone = phone.replacingOccurrences(of: " ", with: "")
                        cleanPhone = cleanPhone.replacingOccurrences(of: ";", with: "")
                        cleanPhone = cleanPhone.replacingOccurrences(of: "ext=", with: ";")
                        let phoneUrlString = "tel://\(cleanPhone)"
                                        
                        if let phoneUrl = URL(string: phoneUrlString), UIApplication.shared.canOpenURL(phoneUrl){
                            UIApplication.shared.open(phoneUrl)
                        }
                        else {
                            print("Unable to open: \(phoneUrlString)")
                            return
                        }
                    }
                    .padding(.bottom, .space.large)
                }

                if let webUrl = restaurant.url, !webUrl.isEmpty, primaryCtaLabel != "Visit Website" {
                    Divider()
                        .padding(.bottom, .space.large)
                    ListLink(
                        LocalizedStringResource(stringLiteral: "Visit Website"),
                        leadingIcon: .hospitality(type: .globe)
                    ) {
                        if let url = URL(string: webUrl) {
                            openURL(url)
                        }
                    }
                    .padding(.bottom, .space.large)
                }
            }
            .background(.theme.background.content)
            .frame(maxWidth: .infinity)
            .padding(.horizontal, .space.xLarge)
        }
    }
}

extension SearchHotelDetail.DiningDetailInfoView {
    public struct OperatingHoursView: View {

        var opHours: [(String, [String])] = []

        var formatter = DateFormatter()

        var displayFormatter = DateFormatter()

        public init(operatingHours: Property.Restaurant.OperatingHours) {
            formatter.dateFormat = "h:mma"
            formatter.locale = Locale(identifier: "en_US_POSIX")
            displayFormatter.dateFormat = "h:mm a"
            displayFormatter.locale = Locale(identifier: "en_US_POSIX")

            var currentHours: [String] = []
            var startDay: String?
            var endDay: String?
            if !operatingHours.monday.isEmpty {
                startDay = "Mon"
                var monHours = operatingHours.monday
                monHours.sort {
                    guard let lhs = formatter.date(from: $0.open),
                       let rhs = formatter.date(from: $1.open) else {
                        return false
                    }
                    return lhs < rhs
                }
                currentHours = monHours.map {
                    opHourDisplayFormat(hourSegment: $0)
                }
            }
            if !operatingHours.tuesday.isEmpty {
                var tuesHours = operatingHours.tuesday
                tuesHours.sort {
                    guard let lhs = formatter.date(from: $0.open),
                       let rhs = formatter.date(from: $1.open) else {
                        return false
                    }
                    return lhs < rhs
                }

                let tuesDispHours = tuesHours.map {
                    opHourDisplayFormat(hourSegment: $0)
                }
                if tuesDispHours != currentHours {
                    if let startDay {
                        opHours.append((startDay, currentHours))
                    }
                    startDay = "Tue"
                    currentHours = tuesDispHours
                } else {
                    endDay = "Tue"
                }
            }
            if !operatingHours.wednesday.isEmpty {
                var wedHours = operatingHours.wednesday
                wedHours.sort {
                    guard let lhs = formatter.date(from: $0.open),
                       let rhs = formatter.date(from: $1.open) else {
                        return false
                    }
                    return lhs < rhs
                }
                
                let wedDispHours = wedHours.map {
                    opHourDisplayFormat(hourSegment: $0)
                }
                if wedDispHours != currentHours {
                    if let startDay {
                        if let endDay {
                            opHours.append(
                                ("\(startDay) - \(endDay)", currentHours)
                            )
                        } else {
                            opHours.append((startDay, currentHours))
                        }
                    }
                    startDay = "Wed"
                    currentHours = wedDispHours
                } else {
                    endDay = "Wed"
                }
            }
            if !operatingHours.thursday.isEmpty {
                var thursHours = operatingHours.thursday
                thursHours.sort {
                    guard let lhs = formatter.date(from: $0.open),
                       let rhs = formatter.date(from: $1.open) else {
                        return false
                    }
                    return lhs < rhs
                }
                let thuDispHours = thursHours.map {
                    opHourDisplayFormat(hourSegment: $0)
                }
                if thuDispHours != currentHours {
                    if let startDay {
                        if let endDay {
                            opHours.append(
                                ("\(startDay) - \(endDay)", currentHours)
                            )
                        } else {
                            opHours.append((startDay, currentHours))
                        }
                    }
                    startDay = "Thu"
                    currentHours = thuDispHours
                } else {
                    endDay = "Thu"
                }
            }
            if !operatingHours.friday.isEmpty {
                var friHours = operatingHours.friday
                friHours.sort {
                    guard let lhs = formatter.date(from: $0.open),
                       let rhs = formatter.date(from: $1.open) else {
                        return false
                    }
                    return lhs < rhs
                }
                let friDispHours = friHours.map {
                    opHourDisplayFormat(hourSegment: $0)
                }
                if friDispHours != currentHours {
                    if let startDay {
                        if let endDay {
                            opHours.append(
                                ("\(startDay) - \(endDay)", currentHours)
                            )
                        } else {
                            opHours.append((startDay, currentHours))
                        }
                    }
                    startDay = "Fri"
                    currentHours = friDispHours
                } else {
                    endDay = "Fri"
                }
            }
            if !operatingHours.saturday.isEmpty {
                var satHours = operatingHours.saturday
                satHours.sort {
                    guard let lhs = formatter.date(from: $0.open),
                       let rhs = formatter.date(from: $1.open) else {
                        return false
                    }
                    return lhs < rhs
                }
                let satDispHours = satHours.map {
                    opHourDisplayFormat(hourSegment: $0)
                }
                if satDispHours != currentHours {
                    if let startDay {
                        if let endDay {
                            opHours.append(
                                ("\(startDay) - \(endDay)", currentHours)
                            )
                        } else {
                            opHours.append((startDay, currentHours))
                        }
                    }
                    startDay = "Sat"
                    currentHours = satDispHours
                } else {
                    endDay = "Sat"
                }
            }
            if !operatingHours.sunday.isEmpty {
                var sunHours = operatingHours.sunday
                sunHours.sort {
                    guard let lhs = formatter.date(from: $0.open),
                       let rhs = formatter.date(from: $1.open) else {
                        return false
                    }
                    return lhs < rhs
                }
                let sunDispHours = sunHours.map {
                    opHourDisplayFormat(hourSegment: $0)
                }
                if sunDispHours != currentHours {
                    if let startDay {
                        if let endDay {
                            opHours.append(
                                ("\(startDay) - \(endDay)", currentHours)
                            )
                        } else {
                            opHours.append((startDay, currentHours))
                        }
                    }
                    startDay = "Sun"
                    if let startDay {
                        opHours.append((startDay, sunDispHours))
                    }
                } else {
                    endDay = "Sun"
                    if let startDay, let endDay {
                        opHours.append(("\(startDay) - \(endDay)", currentHours))
                    }
                }
            }
        }

        private func opHourDisplayFormat(
            hourSegment: CommonData.Property.Restaurant.OperatingHours.Segment
        ) -> String {
            if let openTime = formatter.date(from: hourSegment.open) {
                if let closeTime = formatter.date(from: hourSegment.close) {
                    return
                        "\(displayFormatter.string(from: openTime)) - \(displayFormatter.string(from: closeTime))"
                }
            }
            return ""
        }

        public var body: some View {
            if (!opHours.isEmpty) {
                HStack(alignment: .top, spacing: .space.medium) {
                    Image(icon: .hospitality(type: .clock))
                        .resizable()
                        .frame(width: .space.demiLarge, height: .space.demiLarge)
                        .padding(.trailing, .space.large)
                    VStack(alignment: .leading, spacing: .space.medium) {
                        ForEach(opHours, id: \.self.0) { opHour in
                            HStack(alignment: .top) {
                                Text(opHour.0)
                                    .textStyle(.bodyExtraSmall)
                                    .padding(.trailing, .space.medium)
                                    .frame(maxWidth: 150, alignment: .leading)
                                Spacer()
                                VStack {
                                    ForEach(opHour.1, id: \.self) { hourSegment in
                                        Text(hourSegment)
                                            .textStyle(.bodyExtraSmall)
                                            .frame(
                                                maxWidth: .infinity,
                                                alignment: .trailing
                                            )
                                    }
                                }
                                
                            }
                        }
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
    }
}
