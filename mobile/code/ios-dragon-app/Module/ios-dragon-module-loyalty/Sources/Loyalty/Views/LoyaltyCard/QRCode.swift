//
//  QRCode.swift
//  Loyalty
//
//  Created by Bain Kennedy on 11/5/24.
//

import SwiftUI
import CoreImage.CIFilterBuiltins

struct QRCode: View {
    var data: String
    
    let context: CIContext = .init()
    let filter: CIFilter = .qrCodeGenerator()
    
    var body: some View {
        Image(uiImage: generateQRCode(from: data))
            .interpolation(.none)
            .resizable()
            .scaledToFit()
            .accessibilityIdentifier("qrCode")
        
            
    }
    
    func generateQRCode(from string: String) -> UIImage {
        let qrData = Data(string.utf8)
        
        filter.setValue(qrData, forKey: "inputMessage")

        if let outputImage = filter.outputImage {
            if let cgImage = context.createCGImage(outputImage, from: outputImage.extent) {
                return UIImage(cgImage: cgImage)
            }
        }

        return UIImage(systemName: "xmark.circle") ?? UIImage()
    }
}

#Preview {
    let qrCodeData = """
        Lorem ipsum odor amet, consectetuer adipiscing elit. Molestie rutrum arcu massa mollis scelerisque interdum. Fringilla cursus faucibus ullamcorper himenaeos senectus natoque. Faucibus consequat odio ipsum condimentum, arcu cursus parturient pellentesque in. Ad phasellus pellentesque orci sociosqu aenean ligula. Ipsum taciti pulvinar inceptos feugiat conubia fringilla viverra venenatis malesuada. Nisl tempus luctus fusce auctor; ac diam mattis. Ridiculus amet leo vehicula class mollis eget. Laoreet condimentum semper dictum aptent aliquam auctor sociosqu?       
        
        """
    
    
    ZStack {
        Color.red
        QRCode(data: qrCodeData)
            .padding(50)
    }
    .frame(maxWidth: .infinity, maxHeight: .infinity)
    .ignoresSafeArea()
}
