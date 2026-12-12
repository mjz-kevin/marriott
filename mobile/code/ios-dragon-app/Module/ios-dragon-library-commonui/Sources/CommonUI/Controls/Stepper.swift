//
//  Stepper.swift
//  CommonUI
//
//  figma-name: Stepper
//  figma-type: atom
//  figma-link: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=9726-12564&node-type=text&m=dev
//  Created by Bain Kennedy on 10/24/24.
//

import SwiftUI

/// A Special Stepper
public struct BonvoyStepper<Value: Strideable & Comparable>: View {
    @Binding var value: Value
    
    var range: ClosedRange<Value>?
    var step: Value.Stride = 1
    
        
    public var body: some View {
        HStack {
            Button {
                decrement()
            } label: {
                Image(systemName: "minus.circle")
                    .resizable()
                    .aspectRatio(CGSize(width: 1, height: 1), contentMode: .fit)
            }
            .disabled(isAtLowerBound)
            Spacer()
            Text(formatted(value))
                .textStyle(.subtitleExtraLarge)
            Spacer()
            Button {
                increment()
            } label: {
                Image(systemName: "plus.circle")
                    .resizable()
                    .aspectRatio(CGSize(width: 1, height: 1), contentMode: .fit)
            }
            .disabled(isAtUpperBound)
        }
        .font(.title2.weight(.light))
        .buttonStyle(.plain)
        .frame(width: 109, height: 32)
    }
    
    private func formatted(_ value: Value) -> String {
        switch value {
        case let number as any BinaryFloatingPoint:
            return String(format: "%.2f", Double(number))
        case let number as any BinaryInteger:
            return "\(number)"
        case let date as Date:
            return date.formatted(date: .abbreviated, time: .shortened)
        default:
            return String(describing: value)
        }
    }
    
    func decrement() {
        print("Current Value: \(value)")
        let newValue = value.advanced(by: -step)
        print("New Value: \(newValue)")
        withAnimation {
            if let range {
                print("LowerBound: \(range.lowerBound)")
                if newValue >= range.lowerBound {
                    value = newValue
                }
            } else {
                value = newValue
            }
        }
    }
    
    func increment() {
        print("Current Value: \(value)")
        let newValue = value.advanced(by: step)
        print("New Value: \(newValue)")
        
        withAnimation {
            if let range {
                if newValue <= range.upperBound {
                    value = newValue
                }
            } else {
                value = newValue
            }
        }
    }
    
    var isAtLowerBound: Bool {
        if let range {
            return value <= range.lowerBound
        } else {
            return false
        }
    }
    
    var isAtUpperBound: Bool {
        if let range {
            return value >= range.upperBound
        } else {
            return false
        }
    }
    
}

#Preview {
    @Previewable @State var stepperValue: Int = 1
    @Previewable @State var rangedStepperValue: Int = 2
    @Previewable @State var rangedStepperValueWithStep: Int = 3
    
    VStack {
        HStack {
            Text("No Range")
            Spacer()
            BonvoyStepper(value: $stepperValue)
        }
        HStack {
            Text("Range 2-10")
            Spacer()
            BonvoyStepper(value: $rangedStepperValue, range: 2...10)
        }
        
        HStack {
            Text("Range 3-9 step by 3")
            Spacer()
            BonvoyStepper(value: $rangedStepperValueWithStep, range: 3...9, step: 3)
        }
    }
    .padding()
}
