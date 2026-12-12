_Note: all the following fields are optional unless specified with required_

# Collections
* `LoyaltyPages`
* `MarketingPages`
* `MoreChoicesPages`
* `LegalPages`
* `JsonPages`

# Common Meta fields for each collection
* `title` - text
* `description` - textarea
* `backgroundImage` - upload

# LoyaltyPages collection
* `sections` - List of [ `PageNavigationBarBlock` ]
* `carousel` - `CarouselField`

# MarketingPages collection
* `sections` - List of [ `MarketingSectionBlock` ]
* `bottomSheet` - `BottomSheetField`

# MoreChoicesPages collection
* `sections` - List of [ `OptionCardBlock` ]

# LegalPages collection
* `content` - richText (localized)
* `backgroundImage` - upload

# JsonPages collection
* `content` - json (localized)

# Shared Container Blocks

## PageNavigationBarBlock
* `items` - List of [ `CampaignPageNavigationItemBlock`, `MarketingPageNavigationItemBlock` ]

# Shared Single Blocks

## Audio Player Block
* `title` - text
* `subtitle` - text
* `audio` - upload (required, relation to `Media`)
* `duration` - number (seconds)

## Audio Player List Block
* `title` - text
* `description` - textarea
* `audios` - required list of [`Audio Player`]

## Tag Block
| **BlockType** | **Fields** | **Example** |
| --- | --- | --- |
| `RegularTagBlock` | * `icon` - upload<br>* `text` - text |  |
| `PointsPerNightTagBlock` | * `icon` - upload<br>* `pointsPerNight` - number |  |
| `AuctionQualifierTagBlock` | * `icon` - upload<br>* `entryPoints` - number |  |

## Header Block
| **BlockType** | **Fields** | **Example** |
| --- | --- | --- |
| `HeroBannerBlock` | * `tags` - `TagsField`<br>* `image` - upload<br>* `countdown`<br>&nbsp;&nbsp;* `endDateTime` - date<br>* `content`<br>&nbsp;&nbsp;* `title` - text<br>&nbsp;&nbsp;* `body` - text<br>* `cta` - `CtaField`<br>* `target` - `UrlField` |  |

# Section Block
| **BlockType** | **Fields** | **Example** |
| --- | --- | --- |
| `MarketingSectionBlock` | * `icon` - upload<br>* `title` - text<br>* `description` - text<br>* `subSections` - List of<br>&nbsp;&nbsp;* `title` - text<br>&nbsp;&nbsp;* `cta` - `CtaField`<br>&nbsp;&nbsp;* `cardList` - `CardListField`<br>&nbsp;&nbsp;* `trackings` - `TrackingField`<br>* `trackings` - `TrackingField` |  |

## Card Block
| **Block Type** | **Fields** | **Example** |
| --- | --- | --- |
| `CampaignCardBlock` | * `icon` - upload<br>* `title` - text<br>* `subtitle` - text<br>* `image` - upload<br>* `imageLayout` - select of [`center`, `background`]<br>* `ctas` - List of `CtaField`<br>* `description` - text<br>* `descriptionLayout` - select of [ `inner`, `outer`] |  |
| `PromotionCardBlock` | * `tags` - `TagsField`<br>* `image` - upload<br>* `overline` - text<br>* `title` - text<br>* `body` - text<br>* `ctas` - List of `CtaField`<br>* `target` - `UrlField`<br>* `loyaltyStripInd` - checkbox<br> * `loyaltyStripText` - text |  |
| `HotelCardBlock` | * `hotelCodes` - List of<br>&nbsp;&nbsp;* `code` - text |  |
| `MiniCardBlock` | * `style` - select of [ `white`, `coral`, `green`, `blue`, `yellow` ]<br>* `icon` - upload<br>* `title` - text<br>* `body` - text<br>* `target`<br>&nbsp;&nbsp;* `type` - select of [ `openDeeplink`, `openBottomSheet` ]<br>&nbsp;&nbsp;* `value` - text |  |
| `VerticalCardBlock` | * `tags` - `TagsField`<br>* `image` - upload<br>* `overline` - text<br>* `title` - text<br>* `target` - `UrlField` |  |
| `CircularCardBlock` | * `icon` - upload<br>* `image` - upload<br>* `overline` - text<br>* `title` - text<br>* `target` - `UrlField` |  |
| `CobrandCardBlock` | * `title` - text<br>* `body` - text<br>* `cta` - `CtaField`<br>* `image` - upload |  |
| `OptionCardBlock` | * `title` - text<br>* `icon` - upload<br>* `target` - `UrlField` |  |

## Item Block
| **Block Type** | **Fields** | **Example** |
| --- | --- | --- |
| `CampaignPageNavigationItemBlock` | * `name` - text<br>* `targetId` - text<br>* `url` - `UrlField` - ( as the scope of MVP, 会员日 page will be provided to the APP through url)<br>* `page` - relationship to `Campaign` collection |  |
| `MarketingPageNavigationItemBlock` | * `name` - text<br>* `targetId` - text<br>* `page` - relationship to `Marketing` collection |  |

## Tracking Block
| **Block Type** | **Fields** | **Example** |
| --- | --- | --- |
| `MerchandiseTrackingBlock` | * `lane` - text<br>* `type` - text<br>* `msg` - text |  |
| `PageTrackingBlock` | * `pageName` - text |  |

# Shared Group Fields
| **Group Name** | **Fields** | **Example** |
| --- | --- | --- |
| `CtaField` | * `text` - text<br>* `target` - `UrlField` |  |
| `CarouselField` | * `items` - List of [ `HeroBannerBlock` ] with segment targeting<br>* `trackings` - `TrackingField` | Used as a top-level field on LoyaltyPages |
| `TrackingField` | * `trackings` - List of [any block in `Tracking Block` ] | It will be available in every block other than the tracking blocks |
| `CardListField` | * `cardList` - List of [ any type of block in Card Block ] with segment targeting | Reusable card list used inside `MarketingSectionBlock` sub-sections |
| `BottomSheetField` | * `title` - text<br>* `items` - List of<br>&nbsp;&nbsp;* `icon` - upload<br>&nbsp;&nbsp;* `title` - text<br>&nbsp;&nbsp;* `redeemIdentifier` - text<br>&nbsp;&nbsp;* `body` - json<br>&nbsp;&nbsp;* `cta` - `CtaField`<br>* `termsAndCondition` -<br>&nbsp;&nbsp;* `title` - text<br>&nbsp;&nbsp;* `target` - `UrlField`<br>* `trackings` - `TrackingField` |  |
| `TagsField` | * `tags` - List of [ any block type in Tag Block ] | Polymorphic tag indicators |

## Customized Single Field
| **Field Name** | **Type** | **Customization** |
| --- | --- | --- |
| `UrlField` | * `url` - text | Customized validation on URL |
