//
//  NoSelectionTextField.swift
//  Common
//
//  Created by Bain Kennedy on 12/17/24.
//
import UIKit

class NoSelectionTextField: UITextField {
    override func canPerformAction(_ action: Selector, withSender sender: Any?) -> Bool {
        // Disable all actions (copy, paste, select, etc.)
        return false
    }

    func selectionRects(for range: UITextRange) -> [Any] {
        // Prevent selection handles from appearing
        return []
    }

    override func caretRect(for position: UITextPosition) -> CGRect {
        // Hide the caret (cursor)
        return .zero
    }
}
