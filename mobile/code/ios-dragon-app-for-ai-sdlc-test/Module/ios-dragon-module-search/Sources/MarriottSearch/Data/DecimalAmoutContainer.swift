//
//  DecimalAmoutContainer.swift
//  MarriottShop
//
//  Created by Tao on 2025/11/11.
//  

import Foundation

protocol DecimalAmoutContainer {
    var amount: Int? { get }
    var currency: String { get }
    var decimalPoint: Int? { get }
}

extension DecimalAmoutContainer {
    var decimalAmount: Double? {
        guard let amount, let decimalPoint else { return nil }
        let doubleAmount = Double(amount)
        return doubleAmount * pow(0.1, Double(decimalPoint))
    }
    
    var decimal: Decimal? {
        guard let amount, let decimalPoint else { return nil }
        return Decimal(amount) / pow(10, decimalPoint)
    }
}

extension Decimal {
    var cgFloatValue: CGFloat {
        CGFloat(NSDecimalNumber(decimal: self).doubleValue)
    }
    
    var roundedIntValue: Int {
        var amount = self
        var rounded = Decimal()
        NSDecimalRound(&rounded, &amount, 0, .down)
        return (rounded as NSDecimalNumber).intValue
    }
}
