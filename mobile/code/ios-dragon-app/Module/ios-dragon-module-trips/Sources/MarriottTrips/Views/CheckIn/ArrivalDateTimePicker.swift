//
//  ArrivalDateTimePicker.swift
//  MarriottTrips
//
//

import SwiftUI
import UIKit

struct ArrivalDateTimePicker: UIViewRepresentable {
    @Environment(\.locale) private var locale
    @Binding var selection: Date

    let policy: ArrivalTimePolicy
    let timeZone: TimeZone

    func makeCoordinator() -> Coordinator {
        Coordinator(selection: $selection, policy: policy, timeZone: timeZone)
    }

    func makeUIView(context: Context) -> UIDatePicker {
        let picker = UIDatePicker()
        picker.datePickerMode = .dateAndTime
        picker.preferredDatePickerStyle = .wheels
        picker.minuteInterval = ArrivalTimePolicy.minuteInterval
        picker.timeZone = timeZone
        picker.locale = localeUsingTwentyFourHourTime
        context.coordinator.configure(picker)

        picker.addTarget(
            context.coordinator,
            action: #selector(Coordinator.selectionChanged(_:)),
            for: .valueChanged
        )
        picker.addTarget(
            context.coordinator,
            action: #selector(Coordinator.editingDidEnd(_:)),
            for: .editingDidEnd
        )
        return picker
    }

    func updateUIView(_ picker: UIDatePicker, context: Context) {
        context.coordinator.selection = $selection
        context.coordinator.policy = policy
        context.coordinator.timeZone = timeZone
        picker.timeZone = timeZone
        picker.locale = localeUsingTwentyFourHourTime
        context.coordinator.configure(picker)
    }

    private var localeUsingTwentyFourHourTime: Locale {
        var components = Locale.Components(locale: locale)
        components.hourCycle = .zeroToTwentyThree
        return Locale(components: components)
    }

    final class Coordinator: NSObject {
        var selection: Binding<Date>
        var policy: ArrivalTimePolicy
        var timeZone: TimeZone

        init(selection: Binding<Date>, policy: ArrivalTimePolicy, timeZone: TimeZone) {
            self.selection = selection
            self.policy = policy
            self.timeZone = timeZone
        }

        func configure(_ picker: UIDatePicker) {
            picker.minimumDate = policy.minimumDate
            picker.maximumDate = policy.maximumDate
            syncPicker(picker)
        }

        func syncPicker(_ picker: UIDatePicker) {
            let validSelection = policy.normalizedSelection(from: selection.wrappedValue)

            if picker.date != validSelection {
                picker.setDate(validSelection, animated: false)
            }
        }

        @objc func selectionChanged(_ sender: UIDatePicker) {
            applySelection(from: sender, animated: true)
        }

        @objc func editingDidEnd(_ sender: UIDatePicker) {
            applySelection(from: sender, animated: true)
        }

        private func applySelection(from picker: UIDatePicker, animated: Bool) {
            let validSelection = policy.normalizedSelection(from: picker.date)

            if picker.date != validSelection {
                picker.setDate(validSelection, animated: animated)
            }

            if selection.wrappedValue != validSelection {
                selection.wrappedValue = validSelection
            }
        }
    }
}
