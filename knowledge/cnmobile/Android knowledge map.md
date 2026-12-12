# Android knowledge map

## 1. Base knowledge

### Code structure

clean up unused code

#### CacheManager

`com.marriott.mrt.core.network.cache.CacheManager` is used for EAPI calls and is supposed to cache responses on disk and in memory. However, there are 43 EAPI REST calls defined (all classes inhereting `com.marriott.mrt.core.network.request.NetworkRequest`) and all of them have the cacheExpiration time set to 0, effectivly bypassing the cache. Therefore CacheManager and all supporting classes (all classes in package `com.marriott.mrt.core.network.cache`) could be removed.

#### Unused EAPI Calls

- PropertyMediaRequest (/v2/properties/{id}/media)
- RestaurantsRequest (/v2/queries/attractions, /v2/queries/restaurants)
- PropertyContactlessRequest (/v3/properties/contactless-features/query)

#### Unused Classes

- com.marriott.mrt.v10.features.loyalty.account\_hub\_refresh.rewards\_hub.viewModel.adapter\_model.RewardsInfoDialogItem
- com.marriott.mrt.v10.core.networking.hvmb.ciam\_request.CiamRequestBodyParam
- com.marriott.mrt.v10.features.booking.sub\_features.review\_reservation.view.adapter\_items.ConsentTextLink
- com.marriott.mrt.v10.ui.common.views.MPopupMenu
- com.marriott.mrt.v10.core.networking.graphql\_services.core.PlacePassInterceptor
- com.marriott.mrt.v10.features.loyalty.sub\_features.promotions.view.adapter\_model.PromotionLandingTitleHeaderItem
- com.marriott.mrt.v10.features.loyalty.account\_hub\_refresh.rewards\_hub.viewModel.adapter\_model.RewardsInfoDialogItem
- com.marriott.lockframework.v2.util.SaflokException
- com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsItemSubType
- com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsItemType
- com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsItemTag
- com.marriott.mrt.v10.core.persistence.models.user.UserPreferencesModel
- com.marriott.mrt.v10.features.loyalty.sub\_features.my\_accounts.adapter\_model.WelcomeToTheProgramTileItem
- com.marriott.mrt.v10.features.wishlist.wishListDetails.view\_model.WishListFilterModel

code under main/marriott mrt vs. mrt/v10 - Platform team

### 3rd party lib

[App 3rd-Party Integrations/SDKs](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329497042/App+3rd-Party+Integrations+SDKs)

### Config

[Key Mobile Config and Content Files](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329444881/Key+Mobile+Config+and+Content+Files)

repo <https://git.marriott.com/mobile/mobile-config-upload-prod> 

need Bret to grant access

### Business knowledge

-- diagram  
            Page flow diagram  
            Activity/State diagram  
            Sequence/Data flow digram

Page UX/Logic

[Master Specs – Design, Product and Copy](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329483422/Master+Specs+Design+Product+and+Copy)

Shop

[Booking Fragment Flows](https://marriottcloud.atlassian.net/wiki/spaces/GTI/pages/1221100021/Booking+Fragment+Flows)

Booking

Trip

[Trips Fragment Flows](https://marriottcloud.atlassian.net/wiki/spaces/GTI/pages/1247379613/Trips+Fragment+Flows)

Loyalty

[Account Fragment Flows](https://marriottcloud.atlassian.net/wiki/spaces/GTI/pages/1226997976/Account+Fragment+Flows)

[Loyalty Infrastructure Architecture](https://marriottcloud.atlassian.net/wiki/spaces/MLHP/pages/412112761/Loyalty+Infrastructure+Architecture)

### Technique knowledge

Network architect

UXL/GQL

[UXL Contract First Squads](https://marriottcloud.atlassian.net/wiki/spaces/GQL/pages/651494157/UXL+Contract+First+Squads)

EAPI architect

[Enterprise API Architecture diagrams](https://marriottcloud.atlassian.net/wiki/spaces/API/pages/331016192/Enterprise+API+Architecture+diagrams)

Architect pattern

[Android Application Architecture](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329518097/Android+Application+Architecture)

### CI/CD

#### Harness

[https://marriott.harness.io/ng/account/v9v9EP\_lQrehegNHrzmF9Q/all/orgs/cnexperience/projects/cnmobile/overview](https://marriott.harness.io/ng/account/v9v9EP_lQrehegNHrzmF9Q/all/orgs/cnexperience/projects/cnmobile/overview) 

#### Flavor/Build variants

[Marriott Environments](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329443534/Marriott+Environments)

#### APP circle

<https://dist.appcircle.io/Home/Profile?ProfileId=c545d64d-3fc1-476d-81af-84f084afd410&AppVersionId=00000000-0000-0000-0000-000000000000&Email=peng.chen@marriott-sp.com&Type=None>

### Release process

[https://marriott.service-now.com/kb?id=kb\_article\_view&sysparm\_article=KB0459258](https://marriott.service-now.com/kb?id=kb_article_view&sysparm_article=KB0459258) 

### Monitoring

-- dashboard/alert  
            crash  
            ANR  
            performance

Embrace

Dynatrace

### Security

[Mobile App Security](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329497023/Mobile+App+Security)

appdome

POC

akamai

POC

### Related Knowledge

[PMS](https://marriottcloud.atlassian.net/wiki/spaces/IP/pages/404884120/PMS)

[CIAM - Architecture Documents](https://marriottcloud.atlassian.net/wiki/spaces/UGI/pages/260122693/CIAM+-+Architecture+Documents)

[EPIC](https://marriottcloud.atlassian.net/wiki/spaces/IM/pages/529108123/EPIC)

[Mobile key - Onity integration](https://marriottcloud.atlassian.net/wiki/spaces/MPG/pages/404722566/Mobile+key+-+Onity+integration)

[MAGLEV](https://marriottcloud.atlassian.net/wiki/spaces/EA/pages/404132685/MAGLEV)

## 2. Ongoing non-business project

### DTT


### CBDT

[🐲 CBDT Implementation](https://marriottcloud.atlassian.net/wiki/spaces/GTI/pages/1877246197/CBDT+Implementation#Personal-Data-Categories-and-Examples)

[CBDT Project Document](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/2281146186/CBDT+Project+Document)

### Compose conversion - Platform team / search document on Confluence

[Android Compose](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/669221492/Android+Compose)

[Jetpack Compose & Bonvoy](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/1131905221/Jetpack+Compose+Bonvoy)

### Mobile Uniqueness


### Property db file sync regularly

Ali, Amir and Vundyala, Praveen will create a new repo for China team and commit the latest property db files(current Android only) to that repo when global team update it. 

### Set up Channel for China APP to release

[Bonvoy App Observability & Alerts](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/1703411908/Bonvoy+App+Observability+Alerts)

[Performance & Stability Monitoring](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329613385/Performance+Stability+Monitoring)

Sharan will help it. 

### Android 16 adoption

### Adobe v7 -\> v8

### Enhanced Akamai SDK 


Onboarding

Development process
