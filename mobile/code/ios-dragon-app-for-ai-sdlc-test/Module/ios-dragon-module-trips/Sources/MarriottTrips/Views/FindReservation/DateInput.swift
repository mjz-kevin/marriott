//
//  SwiftUIView.swift
//  MarriottTrips
//
//  Created by Alan Downs on 2/24/25.
//

import SwiftUI
import CommonUI

public struct DateInput: View {
    @Environment(\.colorTheme) var colorTheme
    
    var placeholder: LocalizedStringResource
    var errorMessage: String?
    
    @State private var focused: Bool = false
    @Binding private var selectedDate: Date?
    @State private var formattedDate: String = ""
    
    private static var dateFormatter: DateFormatter {
        let formatter = DateFormatter()
        formatter.dateFormat = "MMM dd, yyyy"
        return formatter
    }
    
    private var placeholderStringInTextField: String {
        selectedDate != nil ? "" : String(localized: placeholder)
    }
    
    var borderColor: Color {
        if errorMessage != nil {
            return colorTheme.borderColor.messageBorderError.colorValue
        } else {
            return focused ? colorTheme.backgroundColor.actionBackground.colorValue : colorTheme.borderColor.borderAlternate.colorValue
        }
    }
    
    public init(_ placeholder: LocalizedStringResource, date: Binding<Date?>, errorMessage: String? = nil) {
        self.placeholder = placeholder
        self._selectedDate = date
        self.errorMessage = errorMessage
    }
    
    public var body: some View {
        VStack(spacing: 0) {
            VStack {
                textField
                    .padding(.trailing, focused ? 24 : 0)
                    .overlay(alignment: .trailing) {
                        textFieldActionButton
                    }
            }
            .padding(.bottom, 5)
            .border(width: 2, edges: [.bottom], color: borderColor)
            .frame(height: 60)
            .overlay(alignment: .topLeading) {
                if selectedDate != nil {
                    Text(placeholder)
                        .textStyle(.overline)
                        .textCase(.uppercase)
                        .foregroundStyle(colorTheme.textColor.alternateText.colorValue)
                        .transition(.asymmetric(insertion: .move(edge: .bottom).combined(with: .opacity).animation(.linear(duration: 0.1)), removal: .opacity.combined(with: .move(edge: .bottom)).animation(.linear(duration: 0.2))))
                }
            }
            .tint(borderColor)
            
            if let errorMessage {
                HStack(alignment: .top) {
                    Image(icon: .system(type: .information))
                        .resizable()
                        .frame(width: 16, height: 16)
                        .accessibilityIdentifier("dateErrorIcon")
                    Text(errorMessage)
                        .accessibilityIdentifier("dateErrorMessage")
                    Spacer()
                }
                .foregroundStyle(colorTheme.textColor.errorText.colorValue)
                .textStyle(.bodySmall)
                .offset(y: -5)
            }
        }
    }
    
    var textField: some View {
        TextField(placeholderStringInTextField, text: $formattedDate)
            .accessibilityIdentifier("datePickerTextField")
            .disabled(true)
            .textStyle(.formInputLarge)
            .padding(.vertical, with: .spaceMedium)
            .tint(colorTheme.iconColor.iconBasic.colorValue)
            .overlay(alignment: .trailing) {
                DatePicker("asdf",
                           selection: .init(get: {
                                    selectedDate ?? Date.now
                                }, set: { newDate in
                                    selectedDate = newDate
                                    formattedDate = DateInput.dateFormatter.string(from: newDate)
                                }
                           ),
                           displayedComponents: [.date]
                )
                .blendMode(.destinationOver)
                .accessibilityIdentifier("reservationDatePicker")
            }
    }
    
    var textFieldActionButton: some View {
        Icon.system(type: .arrow_down)
            .image
            .resizable()
            .frame(width: 24, height: 24)
            .padding([.vertical, .leading])
            .tint(colorTheme.iconColor.iconDefault.colorValue)
            .accessibilityIdentifier("datePickerButton")
    }
}

#Preview {
    @Previewable @State var date: Date? = nil
        
    VStack {
        DateInput("Check in date", date: $date, errorMessage: nil)
            .previewFontLoading()
            .environment(DataStore.mockStore())
    }
    .safeAreaPadding(.horizontal)
}


extension View {
    func border(width: CGFloat, edges: [Edge], color: Color) -> some View {
        overlay(EdgeBorder(width: width, edges: edges).foregroundColor(color))
    }
}

struct EdgeBorder: Shape {
    var width: CGFloat
    var edges: [Edge]

    func path(in rect: CGRect) -> Path {
        edges.map { edge -> Path in
            switch edge {
            case .top: return Path(.init(x: rect.minX, y: rect.minY, width: rect.width, height: width))
            case .bottom: return Path(.init(x: rect.minX, y: rect.maxY - width, width: rect.width, height: width))
            case .leading: return Path(.init(x: rect.minX, y: rect.minY, width: width, height: rect.height))
            case .trailing: return Path(.init(x: rect.maxX - width, y: rect.minY, width: width, height: rect.height))
            }
        }.reduce(into: Path()) { $0.addPath($1) }
    }
}
