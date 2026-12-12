//
//  HTMLLinkResolver.swift
//  Common
//

import Foundation

public enum HTMLLinkResolver {
    /// Default web host for root-relative paths; matches `MobileNativeAppLinks` / CN web content.
    public static let defaultBaseURL = URL(string: "https://www.marriott.com.cn")!

    /// Resolves a single `href` value to an absolute URL string when needed.
    public static func absoluteHref(_ href: String, baseURL: URL = defaultBaseURL) -> String {
        let trimmed = href.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return href }

        // This case like 'https://foo.com?aa=bb' or 'https://foo.com?aa=http://coo.com'
        // like 'mailto:bbb@ccc.com' or 'tel:13302132134'
        if let url = URL(string: trimmed),
            let _ = url.scheme {
            return trimmed
        }

        if trimmed.hasPrefix("//") {
            return "https:\(trimmed)"
        }

        if trimmed.hasPrefix("/") {
            var base = baseURL.absoluteString
            if base.hasSuffix("/") {
                base.removeLast()
            }
            return base + trimmed
        }

        return URL(string: trimmed, relativeTo: baseURL)?.absoluteString ?? trimmed
    }

    /// Rewrites root-relative and other non-absolute `href` values in HTML anchor tags.
    public static func resolvingRelativeLinks(in html: String, baseURL: URL = defaultBaseURL) -> String {
        let pattern = #"href=(["'])([^"']+)\1"#
        guard let regex = try? NSRegularExpression(pattern: pattern, options: [.caseInsensitive]) else {
            return html
        }

        let fullRange = NSRange(html.startIndex..., in: html)
        let matches = regex.matches(in: html, options: [], range: fullRange).reversed()

        var result = html
        for match in matches {
            guard
                let replaceRange = Range(match.range, in: result),
                let quoteRange = Range(match.range(at: 1), in: result),
                let hrefRange = Range(match.range(at: 2), in: result)
            else { continue }

            let quote = String(result[quoteRange])
            let rawHref = String(result[hrefRange])
            let resolved = absoluteHref(rawHref, baseURL: baseURL)
            result.replaceSubrange(replaceRange, with: "href=\(quote)\(resolved)\(quote)")
        }
        return result
    }
}

public extension String {
    /// Rewrites root-relative `href` values in HTML anchor tags against the CN web base URL.
    func resolvingRelativeLinks(baseURL: URL = HTMLLinkResolver.defaultBaseURL) -> String {
        HTMLLinkResolver.resolvingRelativeLinks(in: self, baseURL: baseURL)
    }
}
