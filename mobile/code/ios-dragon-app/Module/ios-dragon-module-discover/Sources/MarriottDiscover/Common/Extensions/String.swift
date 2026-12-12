//
//  String.swift
//  MarriottDiscover
//
//  Created by Tao on 2025/9/25.
//  

import Foundation

extension String {
    var localizedStringResource: LocalizedStringResource {
        LocalizedStringResource(stringLiteral: self)
    }
}
