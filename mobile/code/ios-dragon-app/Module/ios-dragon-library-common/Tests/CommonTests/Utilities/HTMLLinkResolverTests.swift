//
//  HTMLLinkResolverTests.swift
//  CommonTests
//

import Foundation
import Testing
@testable import Common

@Suite("HTMLLinkResolver Tests")
struct HTMLLinkResolverTests {

    @Test("absoluteHref prepends base URL for root-relative paths")
    func rootRelativePath() {
        let href = HTMLLinkResolver.absoluteHref("/loyalty/earn/hotels.mi")
        #expect(href == "https://www.marriott.com.cn/loyalty/earn/hotels.mi")
    }

    @Test("absoluteHref preserves path and fragment")
    func pathWithFragment() {
        let href = HTMLLinkResolver.absoluteHref("/loyalty/terms/default.mi#qualifyingratespolicy")
        #expect(href == "https://www.marriott.com.cn/loyalty/terms/default.mi#qualifyingratespolicy")
    }

    @Test("absoluteHref leaves absolute http and https URLs unchanged")
    func absoluteURLsUnchanged() {
        let global = "https://www.marriott.com/marriott-brands/mgm-collection/locations.mi"
        let cn = "http://www.marriottbonvoy.com.cn/Earn2Ways"
        #expect(HTMLLinkResolver.absoluteHref(global) == global)
        #expect(HTMLLinkResolver.absoluteHref(cn) == cn)
    }

    @Test("resolvingRelativeLinks rewrites anchor hrefs in HTML")
    func rewritesHTMLAnchors() {
        let html = """
        <p>查看<a href="/loyalty/earn/hotels.mi">万豪旅享家</a>和\
        <a href="https://www.marriott.com/global.mi">Global</a>以及\
        <a href="/loyalty/terms/default.mi#earn">细则</a>。</p>
        """
        let resolved = html.resolvingRelativeLinks()

        #expect(resolved.contains("href=\"https://www.marriott.com.cn/loyalty/earn/hotels.mi\""))
        #expect(resolved.contains("href=\"https://www.marriott.com/global.mi\""))
        #expect(resolved.contains("href=\"https://www.marriott.com.cn/loyalty/terms/default.mi#earn\""))
    }
}
