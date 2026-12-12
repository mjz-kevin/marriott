//
//  BrandImage.swift
//  CommonUI
//
//  Created by Nobel on 2025/9/9.
//

import SwiftUI

public struct BrandLogoImage: View {
    public enum Layout {
        case threeByTwo
        case fourByTwo
        
        var ratio: CGFloat {
            idealWidth / idealHeight
        }
        
        var idealWidth: CGFloat {
            switch self {
            case .threeByTwo: 300
            case .fourByTwo: 400
            }
        }
        
        var idealHeight: CGFloat {
            switch self {
            case .threeByTwo: 200
            case .fourByTwo: 200
            }
        }
    }
    
    public enum RenderingMode {
        case original
        case template(AnyShapeStyle)
    }
    
    let brandCode: String
    let propertyCode: String?
    let layout: Layout
    let alignment: Alignment
    let renderingMode: RenderingMode
    
    public init(
        brandCode: String,
        propertyCode: String? = nil,
        layout: Layout = .threeByTwo,
        alignment: Alignment = .center,
        renderingMode: RenderingMode = .original
    ) {
        self.brandCode = brandCode
        self.propertyCode = propertyCode
        self.layout = layout
        self.alignment = alignment
        self.renderingMode = renderingMode
    }
    
    public init(
        _ brandLogo: BrandLogo,
        layout: Layout = .threeByTwo,
        alignment: Alignment = .center,
        renderingMode: RenderingMode = .original
    ) {
        self.brandCode = brandLogo.rawValue
        self.propertyCode = nil
        self.layout = layout
        self.alignment = alignment
        self.renderingMode = renderingMode
    }
    
    public init(
        _ propertyLogo: PropertyLogo,
        layout: Layout = .threeByTwo,
        alignment: Alignment = .center,
        renderingMode: RenderingMode = .original
    ) {
        self.brandCode = ""
        self.propertyCode = propertyLogo.rawValue
        self.layout = layout
        self.alignment = alignment
        self.renderingMode = renderingMode
    }
    
    @State private var containerSize: CGSize = .zero
    
    public var body: some View {
        Color.clear
            .aspectRatio(layout.ratio, contentMode: .fit)
            .onGeometryChange(for: CGSize.self) { geometry in
                geometry.size
            } action: { size in
                containerSize = size
            }
            .overlay(alignment: alignment) {
                Group {
                    if let propertyCode,
                       let propertyLogo = PropertyLogo(code: propertyCode)
                    {
                        let logoSize = propertyLogo.size(for: layout)
                        image(of: propertyLogo.logo, with: logoSize)
                    } else if let brandLogo = BrandLogo(code: brandCode) {
                        let logoSize = brandLogo.size(for: layout)
                        image(of: brandLogo.logo, with: logoSize)
                    }
                }
            }
    }
    
    @ViewBuilder
    func image(of logo: Logo, with size: CGSize) -> some View {
        let image = LogoImage(logo: logo).image
        let scaleX = containerSize.width / layout.idealWidth
        let scaleY = containerSize.height / layout.idealHeight
        
        Group {
            switch renderingMode {
            case .original:
                image
                    .renderingMode(.original)
            case .template(let color):
                image
                    .renderingMode(.template)
                    .foregroundStyle(color)
            }
        }
        .frame(
            width: size.width * scaleX,
            height: size.height * scaleY
        )
    }
}

extension BrandLogo {
    func size(for layout: BrandLogoImage.Layout) -> CGSize {
        switch layout {
        case .threeByTwo:
            brandLogoSizeForThreeByTwoThreeByTwo
        case .fourByTwo:
            brandLogoSizeForThreeByTwoFourByTwo
        }
    }
    
    // https://www.figma.com/design/krMl3o9ok1UYZ7ff2vtWhU/GC-System?node-id=2421-40068&t=Tldmr0NaR9NA0hUg-1
    var brandLogoSizeForThreeByTwoThreeByTwo: CGSize {
        switch self {
        case .acHotels:
            CGSize(width: 171, height: 163.6187)
        case .aloft:
            CGSize(width: 248, height: 120.27468)
        case .apartmentsByMarriott:
            CGSize(width: 256, height: 133.97333)
        case .autographCollection:
            CGSize(width: 300, height: 128.57143)
        case .bvlgari:
            CGSize(width: 300, height: 83)
        case .cityExpress:
            CGSize(width: 300, height: 92.95775)
        case .courtyard:
            CGSize(width: 300, height: 46.23288)
        case .deltaHotels:
            CGSize(width: 144, height: 180)
        case .designHotels:
            CGSize(width: 300, height: 32)
        case .edition:
            CGSize(width: 290, height: 54.30279)
        case .element:
            CGSize(width: 223, height: 179.71176)
        case .fairfield:
            CGSize(width: 290, height: 83.82813)
        case .fourPoints:
            CGSize(width: 235, height: 115.10204)
        case .fourPointsFlex:
            CGSize(width: 300, height: 100)
        case .gaylordHotels:
            CGSize(width: 211.83432, height: 200)
        case .homesAndVillas:
            CGSize(width: 300, height: 130.5)
        case .jwMarriott:
            CGSize(width: 300, height: 120.70313)
        case .leMeridien:
            CGSize(width: 300, height: 44.94382)
        case .marriott:
            CGSize(width: 205, height: 153.75)
        case .marriottExecutiveApartments:
            CGSize(width: 277, height: 136.09131)
        case .marriottVacationClub:
            CGSize(width: 214.58414, height: 180)
        case .mgmCollection:
            CGSize(width: 284, height: 87.09333)
        case .moxyHotels:
            CGSize(width: 300, height: 103.937)
        case .outdoorCollection:
            CGSize(width: 300, height: 157)
        case .proteaHotels:
            CGSize(width: 300, height: 132.85715)
        case .renaissanceHotels:
            CGSize(width: 288, height: 151.64082)
        case .residenceInn:
            CGSize(width: 300, height: 55.03597)
        case .seriesByMarriott:
            CGSize(width: 280.00027, height: 152)
        case .sheraton:
            CGSize(width: 300, height: 139.24051)
        case .sheratonVacationClub:
            CGSize(width: 300, height: 159)
        case .sonder:
            CGSize(width: 196, height: 163)
        case .springhillSuites:
            CGSize(width: 285, height: 110)
        case .studiores:
            CGSize(width: 300, height: 66.45789)
        case .stRegis:
            CGSize(width: 300, height: 200)
        case .theLuxuryCollection:
            CGSize(width: 268, height: 149.70313)
        case .theRitzCarlton:
            CGSize(width: 300, height: 120)
        case .towneplaceSuites:
            CGSize(width: 298, height: 101.83453)
        case .tributePortfolio:
            CGSize(width: 300, height: 63.39622)
        case .wHotels:
            CGSize(width: 300, height: 42)
        case .westin:
            CGSize(width: 300, height: 63.79581)
        case .westinVacationClub:
            CGSize(width: 300, height: 102)
        case .citizenM:
            CGSize(width: 157, height: 162)
        }
    }
    
    var brandLogoSizeForThreeByTwoFourByTwo: CGSize {
        switch self {
        case .acHotels:
            CGSize(width: 209.02257, height: 200)
        case .aloft:
            CGSize(width: 322.39999, height: 156.35707)
        case .apartmentsByMarriott:
            CGSize(width: 332.80008, height: 174.16537)
        case .autographCollection:
            CGSize(width: 390.00015, height: 167.14293)
        case .bvlgari:
            CGSize(width: 400, height: 110.66666)
        case .cityExpress:
            CGSize(width: 384, height: 118.98592)
        case .courtyard:
            CGSize(width: 400, height: 65.30612)
        case .deltaHotels:
            CGSize(width: 144, height: 180)
        case .designHotels:
            CGSize(width: 400, height: 42.66667)
        case .edition:
            CGSize(width: 376.99982, height: 70.59359)
        case .element:
            CGSize(width: 248.17519, height: 200)
        case .fairfield:
            CGSize(width: 377.00003, height: 108.97657)
        case .fourPoints:
            CGSize(width: 297.5, height: 145.71428)
        case .fourPointsFlex:
            CGSize(width: 400, height: 133.33313)
        case .gaylordHotels:
            CGSize(width: 211.83432, height: 200)
        case .homesAndVillas:
            CGSize(width: 390.00003, height: 169.65001)
        case .jwMarriott:
            CGSize(width: 390.00003, height: 156.91408)
        case .leMeridien:
            CGSize(width: 390, height: 58.42696)
        case .marriott:
            CGSize(width: 245, height: 183.75)
        case .marriottExecutiveApartments:
            CGSize(width: 344.10001, height: 169.05785)
        case .marriottVacationClub:
            CGSize(width: 238.42682, height: 200)
        case .mgmCollection:
            CGSize(width: 352, height: 107.94666)
        case .moxyHotels:
            CGSize(width: 382, height: 132.34645)
        case .outdoorCollection:
            CGSize(width: 400, height: 74)
        case .proteaHotels:
            CGSize(width: 400, height: 177.14285)
        case .renaissanceHotels:
            CGSize(width: 345.59998, height: 181.96898)
        case .residenceInn:
            CGSize(width: 400, height: 73.38129)
        case .seriesByMarriott:
            CGSize(width: 280.00027, height: 152)
        case .sheraton:
            CGSize(width: 359.99997, height: 167.08861)
        case .sheratonVacationClub:
            CGSize(width: 377.35849, height: 200)
        case .sonder:
            CGSize(width: 228.46626, height: 190)
        case .springhillSuites:
            CGSize(width: 366, height: 141.26317)
        case .studiores:
            CGSize(width: 400, height: 88.61053)
        case .stRegis:
            CGSize(width: 280, height: 190)
        case .theLuxuryCollection:
            CGSize(width: 340.13986, height: 190)
        case .theRitzCarlton:
            CGSize(width: 376, height: 150.39999)
        case .towneplaceSuites:
            CGSize(width: 384, height: 131.22302)
        case .tributePortfolio:
            CGSize(width: 400, height: 84.5283)
        case .wHotels:
            CGSize(width: 400, height: 56)
        case .westin:
            CGSize(width: 352.00003, height: 74.85375)
        case .westinVacationClub:
            CGSize(width: 389, height: 132.25999)
        case .citizenM:
            CGSize(width: 157, height: 162)
        }
    }
}

extension PropertyLogo {
    func size(for layout: BrandLogoImage.Layout) -> CGSize {
        switch layout {
        case .threeByTwo:
            propertyLogoSizeForThreeByTwoThreeByTwo
        case .fourByTwo:
            propertyLogoSizeForThreeByTwoFourByTwo
        }
    }
    
    var propertyLogoSizeForThreeByTwoThreeByTwo: CGSize {
        switch self {
        case .theRitzCarltonHotelArtsBarcelona:
            CGSize(width: 300, height: 153)
        case .theRitzCarltonResidencesWaikikiBeach:
            CGSize(width: 300, height: 180)
        case .theRitzCarltonPenhaLongaResort:
            CGSize(width: 247, height: 186)
        case .theRitzCarltonAlBustanPalace:
            CGSize(width: 275, height: 196)
        case .theRitzCarltonMontreal:
            CGSize(width: 243, height: 181)
        case .theRitzCarltonSharqVillageAndSpa:
            CGSize(width: 125, height: 200)
        case .ritzCarltonReserveResidencesAtDoradoBeach, .ritzCarltonReserveDoradoBeach:
            CGSize(width: 300, height: 67)
        case .ritzCarltonReserveHigashiyama:
            CGSize(width: 300, height: 71)
        case .ritzCarltonReserveMandapa:
            CGSize(width: 300, height: 85)
        case .ritzCarltonReserveNekajui:
            CGSize(width: 300, height: 87)
        case .ritzCarltonReserveNujuma:
            CGSize(width: 300, height: 117)
        case .ritzCarltonReservePhulayBay:
            CGSize(width: 300, height: 88)
        case .ritzCarltonReserveRissaiValley:
            CGSize(width: 300, height: 66)
        case .ritzCarltonReserveZadun:
            CGSize(width: 300, height: 97)
        }
    }
    
    var propertyLogoSizeForThreeByTwoFourByTwo: CGSize {
        switch self {
        case .theRitzCarltonHotelArtsBarcelona:
            CGSize(width: 392, height: 200)
        case .theRitzCarltonResidencesWaikikiBeach:
            CGSize(width: 334, height: 200)
        case .theRitzCarltonPenhaLongaResort:
            CGSize(width: 266, height: 200)
        case .theRitzCarltonAlBustanPalace:
            CGSize(width: 282, height: 200)
        case .theRitzCarltonMontreal:
            CGSize(width: 269, height: 200)
        case .theRitzCarltonSharqVillageAndSpa:
            CGSize(width: 125, height: 200)
        case .ritzCarltonReserveResidencesAtDoradoBeach, .ritzCarltonReserveDoradoBeach:
            CGSize(width: 400, height: 89.33334)
        case .ritzCarltonReserveHigashiyama:
            CGSize(width: 400, height: 94)
        case .ritzCarltonReserveMandapa:
            CGSize(width: 400, height: 113.33329)
        case .ritzCarltonReserveNekajui:
            CGSize(width: 400, height: 116)
        case .ritzCarltonReserveNujuma:
            CGSize(width: 400, height: 157)
        case .ritzCarltonReservePhulayBay:
            CGSize(width: 400, height: 116.94352)
        case .ritzCarltonReserveRissaiValley:
            CGSize(width: 400, height: 88)
        case .ritzCarltonReserveZadun:
            CGSize(width: 400, height: 128.90366)
        }
    }
}

#Preview {
    @Previewable @State var isTemplate = false
    @Previewable @State var color: Color = .gray
    
    ScrollView {
        VStack(spacing: .space.medium) {
            Text("Brand Logo")
                .textStyle(.subtitleExtraLarge)
                .foregroundStyle(.theme.text.default)
                .padding()
            
            ForEach(BrandLogo.allCases, id: \.rawValue) { brandLogo in
                StandardCard {
                    BrandLogoImage(brandCode: brandLogo.rawValue, layout: .threeByTwo, renderingMode: isTemplate ? .template(AnyShapeStyle(color)) : .original)
                        .frame(height: 100)
                        .padding()
                }
                .frame(maxWidth: .infinity)
                .scrollTransition { content, phase in
                    content
                        .scaleEffect(phase.isIdentity ? 1 : 0.5)
                        .blur(radius: phase.isIdentity ? 0 : 10)
                }
            }
            
            Text("Property Logo")
                .textStyle(.bodyLarge)
                .foregroundStyle(.theme.text.default)
                .padding()
                .padding(.top)
            
            ForEach(PropertyLogo.allCases, id: \.rawValue) { propertyLogo in
                StandardCard {
                    BrandLogoImage(brandCode: "RZ", propertyCode: propertyLogo.rawValue, layout: .fourByTwo, renderingMode: isTemplate ? .template(AnyShapeStyle(color)) : .original)
                        .frame(height: 100)
                        .padding()
                }
                .frame(maxWidth: .infinity)
                .scrollTransition { content, phase in
                    content
                        .scaleEffect(phase.isIdentity ? 1 : 0.5)
                        .blur(radius: phase.isIdentity ? 0 : 10)
                }
            }
        }
    }
    .scrollClipDisabled()
    .background(.theme.background.base)
    .safeAreaInset(edge: .bottom) {
        Toggle(isOn: $isTemplate) {
            if isTemplate {
                ColorPicker("Template", selection: $color)
            } else {
                Text("Original")
            }
        }
        .padding()
        .appMargin()
    }
}
