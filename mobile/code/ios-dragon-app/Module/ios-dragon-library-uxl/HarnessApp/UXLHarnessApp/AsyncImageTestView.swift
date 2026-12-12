//
//  AsyncImageTestView.swift
//  UXLHarnessApp
//
//  Created by James Kennedy on 1/6/25.
//

import SwiftUI

struct TestView: View {
    
    var body: some View {
        AsyncImage(url: URL(string: "https://images.pexels.com/photos/29935806/pexels-photo-29935806/free-photo-of-charming-cottage-in-sunlit-forest.jpeg?auto=compress&cs=tinysrgb&w=1260&h=750&dpr=2")) { phase in
            switch phase {
            case .success(let image):
                image
            case .failure(let error):
                VStack {
                    Text("Error")
                    Text(error.localizedDescription)
                }
            default:
                EmptyView()
            }
        }
    }
}

#Preview {
    TestView()
}
