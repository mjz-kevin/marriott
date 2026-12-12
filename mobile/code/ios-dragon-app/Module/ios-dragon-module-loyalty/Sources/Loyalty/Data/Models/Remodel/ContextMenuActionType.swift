//
//  ContextMenuActionType.swift
//  CommonUI
//
//  Created by iwang632 on 2025/9/17.
//

import SwiftUI

/// Defines the available actions to present in Context Menu.
///
/// Sets the title , image, & attributes for the UIAction.
typealias EmptyAction = (() -> Void)

enum ContextMenuActionType: Identifiable {
    case bookAStay(EmptyAction)
    case viewDetails(EmptyAction)
    case removeFromWishlist(EmptyAction)
    case saveToWishlist(EmptyAction)
    case shareLink(EmptyAction)
    case rename(EmptyAction)
    case delete(EmptyAction)

    var id: String {
        UUID().uuidString
    }
    /// The title to show in Context Menu.
    var title: LocalizedStringResource {
        switch self {
        case .bookAStay:
            return LocalizedStrings.bookAStay
        case .viewDetails:
            return LocalizedStrings.viewDetails
        case .removeFromWishlist:
            return LocalizedStrings.removeFromWishlist
        case .saveToWishlist:
            return LocalizedStrings.saveToWishlist
        case .shareLink:
            return LocalizedStrings.share
        case .rename:
            return LocalizedStrings.rename
        case .delete:
            return LocalizedStrings.delete
        }
    }

    /// The image to show in Context Menu.
    var image: Image {
        switch self {
        case .bookAStay:
            return Image.icon(.loyalty(type: .status))
        case .saveToWishlist:
            return Image.icon(.system(type: .heart_outline))
        case .viewDetails:
            return Image.icon(.system(type: .alert))
        case .removeFromWishlist:
            return Image.icon(.system(type: .heart_filled))
        case .shareLink:
            return Image.icon(.system(type: .share_ios))
        case .delete:
            return Image.icon(.system(type: .delete))
        case .rename:
            return Image(systemName: "pencil")
        }
    }
    
    var isRemoveFromWishlist: Bool {
        switch self {
        case .removeFromWishlist(_):
            return true
        default:
            return false
        }
    }
    
    var action: EmptyAction? {
        switch self {
        case .bookAStay(let action),
             .viewDetails(let action),
             .removeFromWishlist(let action),
             .saveToWishlist(let action),
             .rename(let action),
             .shareLink(let action),
             .delete(let action):
            return action
        }
    }
}

// MARK: - Localization
fileprivate extension ContextMenuActionType {
    struct LocalizedStrings {
        static var rename: LocalizedStringResource {
            .init(
                "general_purpose_rename",
                defaultValue: "Rename",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Context Menu Action Title: Rename"
            )
        }

        static var delete: LocalizedStringResource {
            .init(
                "general_purpose_delete",
                defaultValue: "Delete",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Context Menu Action Title: Delete"
            )
        }

        static var bookAStay: LocalizedStringResource {
            .init(
                "book_a_stay",
                defaultValue: "Book a Stay",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Context Menu Action Title: Book a Stay"
            )
        }

        static var share: LocalizedStringResource {
            .init(
                "share_sheet_share",
                defaultValue: "Share",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Context Menu Action Title: Share"
            )
        }

        static var viewDetails: LocalizedStringResource {
            .init(
                "general_purpose_view_details",
                defaultValue: "View Details",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Context Menu Action Title: View Details"
            )
        }

        static var saveToWishlist: LocalizedStringResource {
            .init(
                "save_to_wishlist_title",
                defaultValue: "Save to Wishlist",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Context Menu Action Title: Save to Wishlist"
            )
        }

        static var removeFromWishlist: LocalizedStringResource {
            .init(
                "remove_from_wishlist_title",
                defaultValue: "Remove from Wishlist",
                table: "Wishlists",
                bundle: .atURL(Bundle.module.bundleURL),
                comment: "Context Menu Action Title: Remove from Wishlist"
            )
        }
    }
}
