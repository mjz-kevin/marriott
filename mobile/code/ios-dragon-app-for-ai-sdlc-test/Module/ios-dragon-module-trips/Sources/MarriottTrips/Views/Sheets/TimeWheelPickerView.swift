//
//  TimeWheelPickerView.swift
//  MarriottTrips
//
//  Created by Leo Yang on 5/7/25.
//

import CommonUI
import SwiftUI

struct TimeWheelPickerView: View {
    @Binding var selectedTime: Date?
    let header: LocalizedStringResource
    let text: LocalizedStringResource
    
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorTheme) private var theme
    /// current selection in the picker, waiting for confirmation/saving
    @State private var activeSelection: Date
    
    /**
        - Parameter selectedTime: equals to the time displayed in the picker(`activeSelection`) once clicking the primary save button.
        - Parameter defaultTime: the initial value of time displayed in the picker
        - Parameter header: header of the view
        - Parameter text: body of the view
        */
    init(
        selectedTime: Binding<Date?>,
        defaultTime: Date = .now,
        header: LocalizedStringResource,
        text: LocalizedStringResource
    ) {
        self._selectedTime = selectedTime
        self.header = header
        self.text = text
        if let selectedTime = selectedTime.wrappedValue {
            activeSelection = selectedTime
        } else {
            activeSelection = defaultTime
        }
    }
    
    var body: some View {
        VStack(alignment: .center, spacing: 0) {
            Rectangle()
                .frame(width: 42, height: 4)
                .foregroundColor(theme.iconColor.iconAlt.colorValue)
                .cornerRadius(2.5)
                .padding()
            
            ZStack(alignment: .trailing) {
                Text(header)
                    .textStyle(.subtitleMedium)
                    .frame(maxWidth: .infinity)
                    .foregroundColor(theme.textColor.defaultText.colorValue)
                    .accessibilityIdentifier("tooltipSubtitle")
                
                Icon.system(type: .clear).image
                    .resizable()
                    .frame(width: 24, height: 24)
                    .foregroundColor(theme.iconColor.iconDefault.colorValue)
                    .onTapGesture {
                        dismiss()
                    }
                    .accessibilityIdentifier("dismissButton")
            }
            .frame(maxWidth: .infinity)
            .padding(.horizontal, .spaceRole.appMargin)
            .padding(.bottom, .space.large)
            
            HorizontalDivider()
            
            VStack(alignment: .leading, spacing: .space.small) {
                Text(text)
                    .textStyle(.bodySmall)
                    .foregroundStyle(.theme.text.alternate)
                    .frame(maxWidth: .infinity)
                
                DatePicker("", selection: $activeSelection, displayedComponents: .hourAndMinute)
                    .datePickerStyle(.wheel)
                    .labelsHidden()
            }
            .padding(.horizontal, .spaceRole.appMargin)
            
            HorizontalDivider()
            
            PrimaryButton(LocalizedStringResource.GuestServices.save) {
                selectedTime = activeSelection
                dismiss()
            }
            .padding(.vertical, .spaceRole.cardMarginDefault)
            .padding(.horizontal, .spaceRole.appMargin)
        }
        .presentationCornerRadius(24)
    }
}

#Preview {
    @Previewable @State var isPresented: Bool = false
    @Previewable @State var selectedTime: Date? = nil
    @Previewable @State var sheetType: PreviewSheetType = .noDefaultTime
    let header: LocalizedStringResource = LocalizedStringResource.GuestServices.wakeUpTime
    let text: LocalizedStringResource = LocalizedStringResource.GuestServices.wakeUpCallDescription
    NavigationStack {
        ZStack {
            Color.black.opacity(0.1)
            VStack {
                Picker(selection: $sheetType, label: Text("Sheet Type")) {
                    Text("No Default Time")
                        .tag(PreviewSheetType.noDefaultTime)
                    Text("Default Time Set to 3:00 PM").tag(PreviewSheetType.withDefaultTime)
                }
                HStack {
                    Text("Selected Time: ")
                    if let selectedTime = selectedTime {
                        Text(selectedTime, style: .time)
                    } else {
                        Text("nil")
                    }
                    Button {
                        selectedTime = nil
                    } label: {
                        Text("Clear")
                    }
                }
                Button {
                    isPresented = true
                } label: {
                    Text("Show")
                }
            }
            .sheetAdaptable(isPresented: $isPresented) {
                switch sheetType {
                case .withDefaultTime:
                    TimeWheelPickerView(
                        selectedTime: $selectedTime,
                        defaultTime: Calendar.current.date(bySettingHour: 15, minute: 0, second: 0, of: Date())!,
                        header: header,
                        text: text
                    )
                case .noDefaultTime:
                    TimeWheelPickerView(
                        selectedTime: $selectedTime,
                        header: header,
                        text: text
                    )
                }
            }
        }
        .previewFontLoading()
    }
}

fileprivate enum PreviewSheetType {
    case withDefaultTime
    case noDefaultTime
}
