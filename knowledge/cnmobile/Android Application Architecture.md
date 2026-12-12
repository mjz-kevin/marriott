# Android Application Architecture

## Table of Contents

**PPT Walkthrough of this architecture and UI Component solutions:**

![[Android_10_Architecture_Overview.pptx]]
# Overview

On a high level app architecture is divided to layers. The layers are View, ViewModel, Repository, Networking and Persistence.

**Views** mainly use simple data such as Strings, Ints and Booleans which come from ViewModels. **ViewModels** fetch domain model objects from Repositories and transform the model objects to primitive types according to the business logic of the view. Views shouldn't contain business logic. **Repositories** are responsible for orchestrating fetching data from network and persistence, and the persisting of fetched data. **Network** layer is responsible for fetching data from necessary APIs and converting it to the domain model objects used used by the app. **Persistence** layer stores and loads domain objects to an on-disk database.

**Network layer** is split to a few components internally. Repositories use **Builders** to fetch data from the network. It's called a **Builder**, because it builds a domain model object from network Data Transfer Objects (DTOs), SDKs, Databases, and any other data source. As part of this, the Builder may also do data cleaning and conversions according to business logic. Builders can directly make network requests via **RetrofitEndpoints** or **GQLEndpoints**.  Note, that there are some legacy eAPI calls that exist in the code base that leverage a deprecated network stack not documented here. Over time, these calls are being migrated to GQL if GQL is supported for those calls. In the event that GQL is not supported, they will be migrated to **RetrofitEndpoints** which creates a pattern that mirrors that of **GQLEndpoints**.  RetrofitEndpoint calls are wrapped in ***executeModelProviderRequest*** functions, which simply wrap network calls (specifically those from Retrofit) so that they return Either results similar to GQLEndpoint hits. 

# Data Flow Details

## Data Flow Architecture

Data flow is pull driven. ViewModels need data, and that pulls the data from the system underneath. The View layer receives a single State object from the ViewModel exposed via `LiveData`. This State object is bound to the UI using DataBinding. The View layer also has access to a Flow (Channel) from the ViewModel to receive single-fire Events such as button presses.

ViewModels observe `ModelState` instances from Repositories. ViewModels can configure cache expiry policy when they start observing, so they are in control of data validity.  `ModelState` also supports force refreshing data, if ViewModel knows it wants the latest data from server in the future. Internally `ModelState` reads cached data from the Room database via DAOS and calls Network, SDKs, DBs, etc. if initial data load contains expired data, or if force refresh is used.

Builders are used to abstract away where raw data comes from and how it is converted into the **domain models** that the app ultimately consumes. In most cases, Builders will fetch data either from Marriott's GraphQL (GQL) backend or the RESTful Enterprise APIs (EAPIs). Regardless of the source(s), the data received by the Builder can be cleaned, modified, etc. and then converted into the app's domain models before being cached into the Room database. When the Room DB is updated, the Room Flow will emit the fetched value, which is then emitted from `ModelState` and passed to the ViewModel that's observing the `ModelState`.

![[Android_Architecture.drawio.png]]


A simplified view of this same data flow can be seen here:

![[Android Application Architecture.png]]
## Data Flow Code Examples

### ViewModel

#### **State**

The View layer consumes a single *LiveData* from the ViewModel that exposes a State object. This State object is the source of truth for what the View should render and is bound to the UI using Databinding.

**Example of a ViewModel updating the State object to indicate the UI is loading:**

updateState {  
    copy(isLoading = true)  
}  
  

**Example of how that State could be bound to the UI:**

\<androidx.constraintlayout.widget.Group  
    android:id="@+id/loading\_group"  
    android:layout\_width="wrap\_content"  
    android:layout\_height="wrap\_content"  
    android:visibility="@{viewModel.viewState.isLoading}"  
    app:constraint\_referenced\_ids="progress\_indicator, progress\_text\_view"  
    tools:visibility="gone" /\>


Internally, ViewModels use Repositories and their `ModelState` properties to access data. These Repositories are injected into the ViewModels:

class SomeViewModel @Inject constructor(  
    private val userRepository: UserRepository  
) : MarriottBaseViewModel\<SomeState, SomeEvents\>(analytics) {

}

When observed, the data is typically exposed as a *Flow* with a *LoadingState* that indicates if the data was loaded successfully, is currently loading, or if an error occurred. Here's a basic example of this:

viewModelScope.launch {  
    userRepository.userInfo.observeUser().collect { userInfoLoadingState -\>  
        when (userInfoLoadingState) {  
            is LoadingState.Success -\> {  
                // update State with UserInfoModel data  
            }  
            is LoadingState.Loading -\> {  
                // update State to show Loading  
            }  
            is LoadingState.Error -\> {  
                // update State to show Error  
            }  
        }  
    }  
}  
  

#### **Events**

The View layer also consumes a single Flow (Channel) from the ViewModel that exposes the Events that the View/ViewModel support. These Events are triggered from the ViewModel and received by the View one time.

**Example of the View telling the ViewModel about an event:**

\<com.google.android.material.button.MaterialButton  
    android:id="@+id/some\_button"  
    style="@style/Button.Primary"  
    android:layout\_width="match\_parent"  
    android:layout\_height="wrap\_content"  
    android:onClick="@{() -\> viewModel.onButtonClick()}" /\>


**Example of the ViewModel sending an Event:**

fun onButtonClick() {  
    sendEvent(SomeEvents.ButtonClicked)  
}


**Example of the View handling the Event:**

viewModel.observeEvents(lifecycleScope) {  
    when (it) {  
        is SomeEvents.ButtonClicked -\> {  
            // handle event in UI  
        }  
    }  
}

### Repository

In the **Repository**, data is typically exposed through *ModelState*, though it may also be exposed directly from the Room DAO or other sources depending on the business need. Here's an example of ModelState being created in a Repository:

val userInfo: MRTCustomerModelState\<UserInfoModel\> by lazy {  
    mrtModelStateManager.mrtCustomerModelState(  
            model = userInfoDao::userInfoFlow,  
            modelBuilder = userInfoBuilder::build,  
            persist = userInfoDao::insert,  
            cacheKey = "UserInfo"  
    )  
}

## Class/Concept Reference

This is a list of most relevant classes and concepts related to networking and persistence architecture. Also see Kotlin KDoc comments in each class for more information.

### ModelState

`ModelState` provides a consistent pattern for observing our Model data. It abstracts away our cache validation, Builder/network triggers, persisting, and force updating logic.

**Repositories** should expose `ModelState` instances for **ViewModels** and other components to use. Observing the value is done by calling the appropriate `observe()` method with desired cache policies. Repositories typically have pre-defined observe() methods with already set cache policies set up - when available, these should be used unless there's a clear reason to handle the cache differently for a specific screen/scenario.

Some important classes associated with ModelState include:

**MRTModelStateManager**  
Should be used inside of Repositories to access ModelState. This holds a weak reference to ModelState based on the *cacheKey* parameter. This ensures that if a Model/Flow already exists, it will be reused rather than a new instance being created.

**MRTModelState**  
The actual implementation of ModelState. This abstracts away all of the logic for accessing cached data, validating cached data, triggering network calls via the Builders, and persisting models. Calling the *observe()* or *observeList()* method on a ModelState will return a *Flow\<LoadingState\<Model\>\>* that can be used to observe the state of the model.

*Note:* *observeList()* provides additional cached data validation to ensure the list of models returns matches the expected size. This should always be used when trying to observe a list of models. 

**MRTCustomerModelState**  
An extension of* MRTModelState* that observes the *customerId* in *AuthManager*. This should be used for data that requires the user to be signed in or changes based on the signed in/out state.

### CachePolicy / ExpiryPolicy\<T\>

`CachePolicy` is a function from `BaseModel` to `Boolean`. `ExpiryPolicy<T>` is a generalized version of `CachePolicy`, used to verify expiry of a single value or a list of values. If the policy returns `true`, then the value or list of values is deemed to be expired or needing refresh, based on context. Creation of ModelObserver (a `Flow<LoadingState<T>>`) uses two `ExpiryPolicies`, one for `hasExpired` and one for `shouldRefresh`.

There are ready `CachePolicy` instances for never expiring, never using cached value, and for different validity time values (one minute, five minutes, fifteen minutes etc). It's best to use these named instances and create new ones if a different time value is needed.

### LoadingState\<T\>

`LoadingState`\<T\> describes the state of a model object. Different states are `Loading`, `Success` and `Failure`. The implementation is a Kotlin sealed class. `Success` state always means there's a valid model object (`BaseModel` subclass instance) available, but Loading and Failure states can also include the current/previous model object value. This state object is to be used by ViewModels, so they can map the state to UI state. They can instruct the UI to show a loading spinner while in `Loading` state, or show an error message while in `Failure` state.

### BaseModel

Base class that should be extended by all Room models in the app. These implementing classes will be annotated with `@Entity` so Room can use them. This base class provides common values that are needed by all models. These include values like the language of the model, the time the model was last updated, etc. All BaseModel subclasses should be Kotlin **data classes**. These are called our domain model objects.

### Builder

Builder is a class that builds a model object from network response(s).

There is no base class for Builders, at least not yet. Builders are classes so they can be injected with Dagger to Repositories. Builders typically have network related helpers, such as network request aggregators, as their constructor parameters. Basically a Builder is a coroutine, usually named `build`, with this pattern:

suspend fun build(existingModel: SomeModel?, someParameter: String): Either\<SomeModel, ApiError\>

Builders are responsible for converting raw data, typically in the form of Data Transfer Objects (DTOs) coming from network, to model objects (`BaseModel` subclass instances) and any business logic there.

Builders can independently, and without affecting other parts of the architcture, decide if they use EAPIs, GraphQL APIs, SDKs, Databases, some other source, or any combination of these where possible. This is the place where changes are going to be needed when migrating from EAPIs to GraphQL.

Existing model object is passed to Builders as a workaround for potential server problems. If, for some reason, backend cannot return any or all data, we can fall back to using data from existing model object in places where we don't want to allow a failure.

### Repository

Repository is the data gateway for a particular domain model, owning it and modification operations related to that data.

There is no base class for Repositories, at least not yet. Repositories take DAOs and Builders as their constructor parameters, and expose `ModelState` instances as properties. Repositories pass DAO getters and setters and builder functions to `ModelState` creation helper functions.

### RetrofitEndpoint

Used for non-GQL API calls. The RetrofitEndpoint holds onto various configurations that are required for specific URL endpoints. There are multiple RetrofitEndpoints created by Hilt and maintained in NetworkEndpointModule and then injected based on the features requirements and needs based on their name. For example DSAP\_ENDPOINT name is used to inject that specific instance of RetrofitEndpoint. RetrofitEndpoint class is used for making any non-GQL calls that are not going to be migrated to GQL ever. If GQL is supported, legacy eAPI code should be migrated to GQL. 

### GQLEndpoint

Used for GQL API calls. The GQLEndpoint holds onto various configurations required for GQL connections. It also manages the Okhttp instance and interceptors. The GQLEndpoint is created by Hilt and maintained in the NetworkEndpointModule and injected into builders where needed. 

### *DEPRECATED, Legacy. Actively being removed*

### NetworkRequestAggregator

`NetworkRequestAggregator` is used to aggregate multiple network requests to same API endpoint with multiple Includes. For example, building one model object might need includes A and B from a single EAPI endpoint, but building a different model object needs includes B and C. Making two network requests is perhaps ok, but, if these model objects are typically used together by a single view, it might make sense to combine and aggregate the network requests. This way the app only fetches response for include B once, saving bandwidth and server resources.

The way aggregation works in practice is that users of a `NetworkRequestAggregator` call `fetch()` giving includes that caller is interested in. The aggregator waits for a small amount of time, about 10 milliseconds, to see if there are more requests for the resource, either with same or different includes. After the time has passed, the aggregator gathers, uniques and sorts all includes done during that wait period, and makes the network call. FInally the same (and shared) result will be returned to all callers.

As all callers of fetch will get back the same network response, so it's their responsibility to only use fields that are valid given the set of includes it has passed. To put this in other words, it's possible to access fields that a caller hasn't requested, if some other caller has requested that field at the same time.

Builders typically use a specialized network request aggregator class (for example, `ConsumerRequestAggregator`), that wraps a `NetworkRequestAggregator` instance and exposes the `fetch` function to be used. Subclassing from `NetworkRequestAggregator` is not recommended.

In addition to aggregating multiple includes, `NetworkRequestAggregator` will group requests by `customerId`, so calls to `apiCall` have the same value.

Additionally each instance can limit the number of includes it aggregates to a single request via `maxIncludeCount`.

### *DEPRECATED, Legacy. Actively being removed*. NetworkRequest and NetworkResponse

Currently the app is built with existing `NetworkRequest` and `NetworkResponse` objects. To put it in another way, the new application architecture doesn't change the actual calls and responses made to network. There's a very simple helper function `fetchRequest` which converts that callback-based NetworkRequest interface to a suspending Kotlin coroutine.

The existing code is left as is, because it works, there's not much pressure to change it, and because we're waiting for GraphQL APIs to overtake the responsibilities of the majority of these classes. That's why it doesn't make much sense to modernize them or otherwise change them. At some point in the future the majority of these legacy files can be removed.

### BaseDao

Should be extended by all Data Access Objects (DAOs). A Dao is used to access and update Model data in the Model Room database. This class provides common helper methods for these interactions (Insert, Update, Delete, etc.).

### DaoModule

Dagger module which provides (`@Provides`) DAOs for injecting them to other parts of the app. Any newly added DAOs need to be added to this class as well so they're available for Dagger DI.

### Converters

Type converters for Room. Converters are used, for example, to convert from `List<MyCustomClass>` to `String` (JSON), which is persistable in Room. This allows storing lists of custom objects in `@Entities` aka `BaseModel` subclass instances.

# Best Practices

- Use `observeList()` for observing lists. It handles the case where list is empty and requests data from network. Note that it cannot distinguish between case where data is not in cache and that the list is really empty. Using `List<MyClass>` embedded in containing Model object is suggested if list can be empty.
- `BaseModel` subclasses should be Kotlin data classes
- Builders: make sure Model metadata is correct: use helper functions `populateDefaultModelData()` and `copyModelInfo()`.
- Ensure the *cacheKey* for each *ModelState* is accurate and takes into account any parameters that may alter what the ModelState returns.
