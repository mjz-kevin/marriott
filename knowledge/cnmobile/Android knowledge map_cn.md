# Android 知识地图

## 1. 基础知识

### 代码结构

清理未使用的代码

#### CacheManager

`com.marriott.mrt.core.network.cache.CacheManager` 用于 EAPI 调用，设计用途是在磁盘和内存中缓存响应。然而，目前定义了 43 个 EAPI REST 调用（即所有继承 `com.marriott.mrt.core.network.request.NetworkRequest` 的类），它们的 cacheExpiration 时间均设置为 0，实际上绕过了缓存。因此，可以移除 CacheManager 及其所有支持类（即 `com.marriott.mrt.core.network.cache` 包中的所有类）。

#### 未使用的 EAPI 调用

- PropertyMediaRequest (/v2/properties/{id}/media)
- RestaurantsRequest (/v2/queries/attractions, /v2/queries/restaurants)
- PropertyContactlessRequest (/v3/properties/contactless-features/query)

#### 未使用的类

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

main/marriott mrt 与 mrt/v10 下的代码——Platform 团队

### 第三方库

[App 第三方集成/SDK](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329497042/App+3rd-Party+Integrations+SDKs)

### 配置

[关键移动端配置和内容文件](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329444881/Key+Mobile+Config+and+Content+Files)

代码仓库 <https://git.marriott.com/mobile/mobile-config-upload-prod> 

需要 Bret 授予访问权限

### 业务知识

-- 图表  
            页面流程图  
            Activity/状态图  
            时序图/数据流图

页面 UX/逻辑

[总体规范——设计、产品和文案](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329483422/Master+Specs+Design+Product+and+Copy)

搜索与预订（Shop）

[预订 Fragment 流程](https://marriottcloud.atlassian.net/wiki/spaces/GTI/pages/1221100021/Booking+Fragment+Flows)

预订（Booking）

行程（Trip）

[行程 Fragment 流程](https://marriottcloud.atlassian.net/wiki/spaces/GTI/pages/1247379613/Trips+Fragment+Flows)

会员忠诚度（Loyalty）

[账户 Fragment 流程](https://marriottcloud.atlassian.net/wiki/spaces/GTI/pages/1226997976/Account+Fragment+Flows)

[会员忠诚度基础设施架构](https://marriottcloud.atlassian.net/wiki/spaces/MLHP/pages/412112761/Loyalty+Infrastructure+Architecture)

### 技术知识

网络架构

UXL/GQL

[UXL 契约优先团队](https://marriottcloud.atlassian.net/wiki/spaces/GQL/pages/651494157/UXL+Contract+First+Squads)

EAPI 架构

[企业 API 架构图](https://marriottcloud.atlassian.net/wiki/spaces/API/pages/331016192/Enterprise+API+Architecture+diagrams)

架构模式

[Android 应用架构](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329518097/Android+Application+Architecture)

### CI/CD

#### Harness

[https://marriott.harness.io/ng/account/v9v9EP\_lQrehegNHrzmF9Q/all/orgs/cnexperience/projects/cnmobile/overview](https://marriott.harness.io/ng/account/v9v9EP_lQrehegNHrzmF9Q/all/orgs/cnexperience/projects/cnmobile/overview) 

#### Flavor/构建变体

[Marriott 环境](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329443534/Marriott+Environments)

#### Appcircle

<https://dist.appcircle.io/Home/Profile?ProfileId=c545d64d-3fc1-476d-81af-84f084afd410&AppVersionId=00000000-0000-0000-0000-000000000000&Email=peng.chen@marriott-sp.com&Type=None>

### 发布流程

[https://marriott.service-now.com/kb?id=kb\_article\_view&sysparm\_article=KB0459258](https://marriott.service-now.com/kb?id=kb_article_view&sysparm_article=KB0459258) 

### 监控

-- 仪表板/告警  
            崩溃  
            ANR  
            性能

Embrace

Dynatrace

### 安全

[移动 App 安全](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329497023/Mobile+App+Security)

Appdome

POC

Akamai

POC

### 相关知识

[PMS](https://marriottcloud.atlassian.net/wiki/spaces/IP/pages/404884120/PMS)

[CIAM——架构文档](https://marriottcloud.atlassian.net/wiki/spaces/UGI/pages/260122693/CIAM+-+Architecture+Documents)

[EPIC](https://marriottcloud.atlassian.net/wiki/spaces/IM/pages/529108123/EPIC)

[移动房卡——Onity 集成](https://marriottcloud.atlassian.net/wiki/spaces/MPG/pages/404722566/Mobile+key+-+Onity+integration)

[MAGLEV](https://marriottcloud.atlassian.net/wiki/spaces/EA/pages/404132685/MAGLEV)

## 2. 进行中的非业务项目

### DTT


### CBDT

[🐲 CBDT 实施](https://marriottcloud.atlassian.net/wiki/spaces/GTI/pages/1877246197/CBDT+Implementation#Personal-Data-Categories-and-Examples)

[CBDT 项目文档](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/2281146186/CBDT+Project+Document)

### Compose 改造——Platform 团队/在 Confluence 上搜索文档

[Android Compose](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/669221492/Android+Compose)

[Jetpack Compose 与 Bonvoy](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/1131905221/Jetpack+Compose+Bonvoy)

### 移动端唯一性


### 定期同步酒店数据库文件

当全球团队更新酒店数据库文件时，Ali、Amir 和 Vundyala、Praveen 将为中国团队创建一个新代码仓库，并将最新的酒店数据库文件（目前仅 Android）提交到该仓库。 

### 为中国 App 建立发布渠道

[Bonvoy App 可观测性与告警](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/1703411908/Bonvoy+App+Observability+Alerts)

[性能与稳定性监控](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329613385/Performance+Stability+Monitoring)

Sharan 将协助处理此事。 

### 适配 Android 16

### Adobe v7 -\> v8

### 增强版 Akamai SDK 


入职培训

开发流程
