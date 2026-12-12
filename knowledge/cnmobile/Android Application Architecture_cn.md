# Android 应用架构

## 目录

**关于此架构和 UI 组件解决方案的 PPT 讲解：**

![[Android_10_Architecture_Overview_cn.pptx]]
# 概述

从高层来看，应用架构分为多个层级：View、ViewModel、Repository、网络层和持久化层。

**View** 主要使用来自 ViewModel 的 String、Int 和 Boolean 等简单数据。**ViewModel** 从 Repository 获取领域模型对象，并根据 View 的业务逻辑将模型对象转换为基本类型。View 不应包含业务逻辑。**Repository** 负责协调从网络和持久化存储中获取数据，并持久化所获取的数据。**网络层**负责从所需 API 获取数据，并将其转换为应用所使用的领域模型对象。**持久化层**负责将领域对象存入磁盘数据库以及从中加载这些对象。

**网络层**在内部拆分为若干组件。Repository 使用 **Builder** 从网络获取数据。之所以称为 **Builder**，是因为它会根据网络数据传输对象（DTO）、SDK、数据库及其他任何数据源构建领域模型对象。在此过程中，Builder 还可以按照业务逻辑执行数据清洗和转换。Builder 可以通过 **RetrofitEndpoint** 或 **GQLEndpoint** 直接发起网络请求。请注意，代码库中仍有一些旧版 eAPI 调用使用了本文未记录、现已弃用的网络技术栈。随着时间推移，如果 GQL 支持这些调用，就会将其迁移到 GQL；如果 GQL 不支持，则会迁移到 **RetrofitEndpoint**，形成与 **GQLEndpoint** 对应的模式。RetrofitEndpoint 调用封装在 ***executeModelProviderRequest*** 函数中；该函数只是对网络调用（尤其是 Retrofit 调用）进行封装，使其返回与 GQLEndpoint 调用相似的 Either 结果。

# 数据流详情

## 数据流架构

数据流由拉取操作驱动。ViewModel 需要数据时，会从下层系统逐级拉取数据。View 层从 ViewModel 接收一个通过 `LiveData` 暴露的 State 对象。该 State 对象使用 Data Binding 绑定到 UI。View 层还可以访问 ViewModel 提供的 Flow（Channel），用于接收按钮点击等仅触发一次的 Event。

ViewModel 观察 Repository 中的 `ModelState` 实例。ViewModel 可以在开始观察时配置缓存过期策略，因此由它控制数据有效性。如果 ViewModel 确定将来需要服务器上的最新数据，`ModelState` 也支持强制刷新。`ModelState` 在内部通过 DAO 从 Room 数据库读取缓存数据；如果初次加载的数据已经过期，或者使用了强制刷新，它就会调用网络、SDK、数据库等数据源。

Builder 用于抽象原始数据来自何处，以及如何将其转换为应用最终使用的**领域模型**。大多数情况下，Builder 会从 Marriott 的 GraphQL（GQL）后端或 RESTful 企业 API（EAPI）获取数据。无论数据来自何处，Builder 都可以对收到的数据进行清洗、修改等处理，然后将其转换为应用的领域模型，再缓存到 Room 数据库中。Room 数据库更新后，Room Flow 会发出获取到的值；随后 `ModelState` 发出该值，并将其传递给正在观察 `ModelState` 的 ViewModel。

![[Android_Architecture.drawio_cn.png]]


以下是同一数据流的简化视图：

![[Android Application Architecture_cn.png]]
## 数据流代码示例

### ViewModel

#### **State**

View 层使用 ViewModel 暴露的一份 *LiveData*，其中包含一个 State 对象。该 State 对象是 View 渲染内容的唯一事实来源，并使用 Data Binding 绑定到 UI。

**ViewModel 更新 State 对象以指示 UI 正在加载的示例：**

updateState {  
    copy(isLoading = true)  
}  
  

**将该 State 绑定到 UI 的示例：**

\<androidx.constraintlayout.widget.Group  
    android:id="@+id/loading\_group"  
    android:layout\_width="wrap\_content"  
    android:layout\_height="wrap\_content"  
    android:visibility="@{viewModel.viewState.isLoading}"  
    app:constraint\_referenced\_ids="progress\_indicator, progress\_text\_view"  
    tools:visibility="gone" /\>


在内部，ViewModel 通过 Repository 及其 `ModelState` 属性访问数据。这些 Repository 会注入 ViewModel：

class SomeViewModel @Inject constructor(  
    private val userRepository: UserRepository  
) : MarriottBaseViewModel\<SomeState, SomeEvents\>(analytics) {

}

被观察时，数据通常以带有 *LoadingState* 的 *Flow* 形式暴露；*LoadingState* 指示数据是否已成功加载、当前是否正在加载，或是否发生错误。以下是一个基本示例：

viewModelScope.launch {  
    userRepository.userInfo.observeUser().collect { userInfoLoadingState -\>  
        when (userInfoLoadingState) {  
            is LoadingState.Success -\> {  
                // 使用 UserInfoModel 数据更新 State  
            }  
            is LoadingState.Loading -\> {  
                // 更新 State 以显示正在加载  
            }  
            is LoadingState.Error -\> {  
                // 更新 State 以显示错误  
            }  
        }  
    }  
}  
  

#### **Event**

View 层还会使用 ViewModel 提供的单个 Flow（Channel），其中暴露 View/ViewModel 所支持的 Event。这些 Event 由 ViewModel 触发，并由 View 接收一次。

**View 将某个 Event 通知 ViewModel 的示例：**

\<com.google.android.material.button.MaterialButton  
    android:id="@+id/some\_button"  
    style="@style/Button.Primary"  
    android:layout\_width="match\_parent"  
    android:layout\_height="wrap\_content"  
    android:onClick="@{() -\> viewModel.onButtonClick()}" /\>


**ViewModel 发送 Event 的示例：**

fun onButtonClick() {  
    sendEvent(SomeEvents.ButtonClicked)  
}


**View 处理 Event 的示例：**

viewModel.observeEvents(lifecycleScope) {  
    when (it) {  
        is SomeEvents.ButtonClicked -\> {  
            // 在 UI 中处理 Event  
        }  
    }  
}

### Repository

在 **Repository** 中，数据通常通过 *ModelState* 暴露；根据业务需求，也可以直接从 Room DAO 或其他数据源暴露。以下是在 Repository 中创建 ModelState 的示例：

val userInfo: MRTCustomerModelState\<UserInfoModel\> by lazy {  
    mrtModelStateManager.mrtCustomerModelState(  
            model = userInfoDao::userInfoFlow,  
            modelBuilder = userInfoBuilder::build,  
            persist = userInfoDao::insert,  
            cacheKey = "UserInfo"  
    )  
}

## 类/概念参考

下面列出了与网络和持久化架构最相关的类和概念。更多信息另请参阅各个类中的 Kotlin KDoc 注释。

### ModelState

`ModelState` 为观察模型数据提供统一模式。它对缓存验证、Builder/网络触发、持久化及强制更新逻辑进行了抽象。

**Repository** 应暴露 `ModelState` 实例，供 **ViewModel** 和其他组件使用。观察其值时，应调用相应的 `observe()` 方法并传入所需的缓存策略。Repository 通常已预先定义设置好缓存策略的 observe() 方法；如果存在这些方法，就应优先使用，除非某个特定页面或场景确实需要采用不同的缓存处理方式。

与 ModelState 相关的一些重要类包括：

**MRTModelStateManager**  
应在 Repository 内部使用，用于访问 ModelState。它根据 *cacheKey* 参数持有 ModelState 的弱引用。这样可以确保已有 Model/Flow 时复用现有实例，而不是创建新实例。

**MRTModelState**  
ModelState 的实际实现。它抽象了访问缓存数据、验证缓存数据、通过 Builder 触发网络调用以及持久化模型的全部逻辑。在 ModelState 上调用 *observe()* 或 *observeList()* 方法会返回一个 *Flow\<LoadingState\<Model\>\>*，可用于观察模型状态。

*注意：**observeList()*** 提供额外的缓存数据验证，确保返回的模型列表符合预期大小。尝试观察模型列表时，应始终使用此方法。

**MRTCustomerModelState**  
*MRTModelState* 的扩展，用于观察 *AuthManager* 中的 *customerId*。对于要求用户登录，或者会根据登录/退出状态而变化的数据，应使用此类。

### CachePolicy / ExpiryPolicy\<T\>

`CachePolicy` 是一个从 `BaseModel` 到 `Boolean` 的函数。`ExpiryPolicy<T>` 是 `CachePolicy` 的通用版本，用于验证单个值或值列表是否过期。如果策略返回 `true`，则根据上下文，将该值或值列表视为已经过期或需要刷新。创建 ModelObserver（即 `Flow<LoadingState<T>>`）时会使用两个 `ExpiryPolicy`，分别对应 `hasExpired` 和 `shouldRefresh`。

系统已经提供多种现成的 `CachePolicy` 实例，包括永不过期、永不使用缓存值，以及一分钟、五分钟、十五分钟等不同有效期。最好使用这些命名实例；如果需要其他时长，再创建新实例。

### LoadingState\<T\>

`LoadingState`\<T\> 描述模型对象的状态。不同状态包括 `Loading`、`Success` 和 `Failure`。其实现是一个 Kotlin sealed class。`Success` 状态始终表示存在有效的模型对象（即 `BaseModel` 子类实例）；`Loading` 和 `Failure` 状态也可以包含当前或先前的模型对象值。此状态对象供 ViewModel 使用，以便将其映射到 UI 状态。处于 `Loading` 状态时，可以指示 UI 显示加载指示器；处于 `Failure` 状态时，可以显示错误消息。

### BaseModel

应用中所有 Room 模型都应扩展此基类。这些实现类会使用 `@Entity` 注解，以供 Room 使用。该基类提供所有模型都需要的通用值，包括模型所用语言、模型上次更新时间等。所有 BaseModel 子类都应是 Kotlin **data class**。我们将其称为领域模型对象。

### Builder

Builder 是根据网络响应构建模型对象的类。

至少目前 Builder 没有基类。Builder 采用类的形式，因此可通过 Dagger 注入 Repository。Builder 通常将网络相关辅助组件（例如网络请求聚合器）作为构造函数参数。基本来说，Builder 是一个协程，通常命名为 `build`，采用以下模式：

suspend fun build(existingModel: SomeModel?, someParameter: String): Either\<SomeModel, ApiError\>

Builder 负责将原始数据（通常是来自网络的数据传输对象 DTO）转换为模型对象（即 `BaseModel` 子类实例），并处理其中涉及的业务逻辑。

Builder 可以独立决定使用 EAPI、GraphQL API、SDK、数据库、其他数据源或它们的任意组合，而不会影响架构的其他部分。从 EAPI 迁移到 GraphQL 时，需要改动的正是这里。

现有模型对象会传给 Builder，作为应对潜在服务器问题的备用方案。如果后端因某种原因无法返回部分或全部数据，那么在不希望允许操作失败的地方，可以回退使用现有模型对象中的数据。

### Repository

Repository 是特定领域模型的数据网关，负责管理该模型以及与这些数据相关的修改操作。

至少目前 Repository 没有基类。Repository 将 DAO 和 Builder 作为构造函数参数，并以属性形式暴露 `ModelState` 实例。Repository 会将 DAO 的 getter、setter 以及 Builder 函数传给 `ModelState` 创建辅助函数。

### RetrofitEndpoint

用于非 GQL API 调用。RetrofitEndpoint 保存特定 URL 端点所需的各种配置。Hilt 会创建多个 RetrofitEndpoint，由 NetworkEndpointModule 维护，再根据功能需求按名称注入。例如，名称 DSAP\_ENDPOINT 用于注入对应的 RetrofitEndpoint 实例。RetrofitEndpoint 类用于发起任何不会迁移到 GQL 的非 GQL 调用。如果 GQL 支持相应调用，则应将旧版 eAPI 代码迁移到 GQL。

### GQLEndpoint

用于 GQL API 调用。GQLEndpoint 保存 GQL 连接所需的各种配置，同时管理 OkHttp 实例和拦截器。GQLEndpoint 由 Hilt 创建、由 NetworkEndpointModule 维护，并按需注入 Builder。

### *已弃用的旧版实现，正在积极移除*

### NetworkRequestAggregator

`NetworkRequestAggregator` 用于聚合面向同一 API 端点、带有多个 Include 的网络请求。例如，构建一个模型对象可能需要同一 EAPI 端点的 Include A 和 B，而构建另一个模型对象则需要 Include B 和 C。发起两个网络请求也许可以接受，但如果这些模型对象通常由同一个 View 一起使用，那么合并并聚合网络请求可能更合理。这样应用只需获取一次 Include B 的响应，从而节省带宽和服务器资源。

聚合的实际工作方式如下：`NetworkRequestAggregator` 的使用方调用 `fetch()`，传入调用方关注的 Include。聚合器等待一小段时间（约 10 毫秒），以确认是否还有针对该资源、带有相同或不同 Include 的其他请求。等待时间结束后，聚合器收集这一等待期内的所有 Include，执行去重和排序，然后发起网络调用。最后，同一个共享结果会返回给所有调用方。

由于所有 `fetch` 调用方都会收到相同的网络响应，因此调用方有责任只使用根据其所传 Include 集合确定为有效的字段。换言之，如果另一个调用方同时请求了某个字段，即使当前调用方并未请求，也有可能访问到该字段。

Builder 通常使用专用的网络请求聚合器类（例如 `ConsumerRequestAggregator`）。该类封装一个 `NetworkRequestAggregator` 实例，并暴露可供使用的 `fetch` 函数。不建议通过继承 `NetworkRequestAggregator` 来实现。

除了聚合多个 Include 之外，`NetworkRequestAggregator` 还会按 `customerId` 对请求分组，确保对 `apiCall` 的调用使用相同的值。

此外，每个实例都可以通过 `maxIncludeCount` 限制聚合到单个请求中的 Include 数量。

### *已弃用、正在积极移除的旧版实现：NetworkRequest 和 NetworkResponse*

目前应用仍使用现有的 `NetworkRequest` 和 `NetworkResponse` 对象构建。换言之，新的应用架构不会改变实际发出的网络调用和收到的网络响应。有一个非常简单的辅助函数 `fetchRequest`，用于将基于回调的 NetworkRequest 接口转换为可挂起的 Kotlin 协程。

现有代码保持不变，因为它能够正常工作，没有太大改造压力，而且我们正在等待 GraphQL API 接管这些类中的大部分职责。因此，对它们进行现代化改造或其他修改意义不大。未来某个时候，可以移除这些旧版文件中的大部分。

### BaseDao

所有数据访问对象（DAO）都应扩展此类。DAO 用于访问和更新 Model Room 数据库中的模型数据。该类为这些交互提供通用辅助方法（Insert、Update、Delete 等）。

### DaoModule

这是一个 Dagger 模块，用于提供（`@Provides`）DAO，以便将它们注入应用的其他部分。任何新增的 DAO 也需要加入此类，才能用于 Dagger 依赖注入。

### Converter

Room 的类型转换器。例如，Converter 用于将 `List<MyCustomClass>` 转换成可持久化到 Room 中的 `String`（JSON）。这样就能在 `@Entity`（即 `BaseModel` 子类实例）中存储自定义对象列表。

# 最佳实践

- 使用 `observeList()` 观察列表。它会处理列表为空的情况并向网络请求数据。请注意，它无法区分“缓存中没有数据”和“列表本来就是空的”这两种情况。如果列表允许为空，建议在包含它的 Model 对象中嵌入 `List<MyClass>`。
- `BaseModel` 子类应为 Kotlin data class。
- Builder：确保 Model 元数据正确；使用辅助函数 `populateDefaultModelData()` 和 `copyModelInfo()`。
- 确保每个 *ModelState* 的 *cacheKey* 准确无误，并考虑所有可能改变 ModelState 返回内容的参数。
