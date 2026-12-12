//
//  Deeplink.swift
//  Loyalty
//
//  Created by Ethan on 2026/6/30.
//

import Foundation

enum Deeplink {
    
    static var redeem: URL { URL(string: "marriottcn://mobile?fid=discover&tab=loy&section=redeem")! }
    static var earn: URL { URL(string: "marriottcn://mobile?fid=discover&tab=loy&section=earn")! }
}
