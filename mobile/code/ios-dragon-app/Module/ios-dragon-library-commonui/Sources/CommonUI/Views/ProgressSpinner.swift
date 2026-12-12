//
//  ProgressSpinner.swift
//  Common
//
//  Created by Bain Kennedy on 11/1/24.
//

import SwiftUI

struct ProgressSpinner: View {
    
    var body: some View {
        ProgressView()
            .progressViewStyle(.circular)
    }
}


//struct ProgressSpinnerStyle: ProgressViewStyle {
//    
//}

#Preview {
    ProgressSpinner()
}
