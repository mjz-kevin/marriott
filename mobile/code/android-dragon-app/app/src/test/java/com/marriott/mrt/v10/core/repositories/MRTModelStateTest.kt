package com.marriott.mrt.v10.core.repositories

import android.util.LruCache
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MRTModelStateTest : MarriottBaseTest() {
    private val mockedCache = mockk<LruCache<String, MRTModelState<*>>>(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private lateinit var manager: MRTModelStateManager
    private val cacheKey = "cacheKey"

    private fun setupManager() {
        manager = MRTModelStateManager(authManager = authManager, applicationScope = testScope)

        //using reflection set the mocked cache
        val targetProperty = MRTModelStateManager::class.java.getDeclaredField("activeStates")
        targetProperty.isAccessible = true
        targetProperty.set(manager, mockedCache)
    }

    @Test
    fun `MS - Model used, model builder not called, persist not called`() {
        setupManager()
        val dataCustId = "data"
        val networkCustId = "network"
        every { mockedCache.get(cacheKey) } returns null
        val modelData = DataDefaults.defaultData<UserInfoModel>().copy(customerId = dataCustId).addDefaultModelData()
        val networkData = DataDefaults.defaultData<UserInfoModel>().copy(
                customerId = networkCustId
        ).addDefaultModelData()
        val returnedMS = manager.mrtModelState(
                model = { flowOf(modelData) },
                modelBuilder = { Either.Success(networkData) },
                persist = {},
                cacheKey = cacheKey
        )

        runTest {
            //observe with cache policy of no expire. This should return the first model data but not the builder
            val result = returnedMS.observe(cachePolicyNoExpire, cachePolicyNoExpire)
                    .filterTerminalValues().first()

            assert(result is LoadingState.Success)
            returnedMS.forceUpdate()
            result.value()?.customerId isEqualTo dataCustId
        }

    }

    @Test
    fun `MS - Model old, model builder called successfully, persist called`() {
        setupManager()
        val dataCustId = "data"
        val networkCustId = "network"
        every { mockedCache.get(cacheKey) } returns null
        val modelData = DataDefaults.defaultData<UserInfoModel>().copy(customerId = dataCustId).addDefaultModelData()
        val networkData = DataDefaults.defaultData<UserInfoModel>().copy(
                customerId = networkCustId
        ).addDefaultModelData()
        val mutableState = MutableStateFlow<UserInfoModel?>(null)
        mutableState.value = modelData
        val returnedMS = manager.mrtModelState(
                model = { mutableState },
                modelBuilder = { Either.Success(networkData) },
                persist = {
                    mutableState.value = it
                },
                cacheKey = cacheKey
        )

        runTest {
            //observe with cache policy of no expire. This should return the first model data but not the builder
            val result = returnedMS.observeNoCache()
                    .filterTerminalValues().first()
            assert(result is LoadingState.Success)
            result.value()?.customerId isEqualTo networkCustId
            returnedMS.currentValue isEqualTo result
        }
    }

    @Test
    fun `MS - Model fresh, force update, model builder called successfully, persist called`() {
        setupManager()
        val dataCustId = "data"
        val networkCustId = "network"
        every { mockedCache.get(cacheKey) } returns null
        val modelData = DataDefaults.defaultData<UserInfoModel>().copy(customerId = dataCustId).addDefaultModelData()
        val networkData = DataDefaults.defaultData<UserInfoModel>().copy(
                customerId = networkCustId
        ).addDefaultModelData()
        val mutableState = MutableStateFlow<UserInfoModel?>(null)
        mutableState.value = modelData
        val returnedMS = manager.mrtModelState(
                model = { mutableState },
                modelBuilder = { Either.Success(networkData) },
                persist = {
                    mutableState.value = it
                },
                cacheKey = cacheKey
        )

        runTest {
            //observe with cache policy of no expire. This should return the first model data but not the builder
            val result = returnedMS.observe(cachePolicyNoExpire, cachePolicyNoExpire)
                    .filterTerminalValues().first()
            assert(result is LoadingState.Success)
            result.value()?.customerId isEqualTo dataCustId
            returnedMS.currentValue isEqualTo result
            launch {
                var firstResult = true
                returnedMS.observe(cachePolicyNoExpire, cachePolicyNoExpire)
                        .filterSuccessfulValues().collect {
                            if (firstResult) {
                                it.customerId isEqualTo dataCustId
                                firstResult = false
                                returnedMS.forceUpdate()
                            } else {
                                it.customerId isEqualTo networkCustId
                                returnedMS.currentValue.value()?.customerId isEqualTo networkCustId
                                cancel()
                            }
                        }
            }
        }
    }

    @Test
    fun `MS - Model old, model builder called and fails, persist not called`() {
        setupManager()
        val dataCustId = "data"
        every { mockedCache.get(cacheKey) } returns null
        val modelData = DataDefaults.defaultData<UserInfoModel>().copy(customerId = dataCustId).addDefaultModelData()
        val mutableState = MutableStateFlow<UserInfoModel?>(null)
        mutableState.value = modelData
        val returnedMS = manager.mrtModelState(
                model = { mutableState },
                modelBuilder = { Either.Failure(ApiError("some error")) },
                persist = {
                    mutableState.value = it
                },
                cacheKey = cacheKey
        )

        runTest {
            //observe with cache policy of no expire. This should return the first model data but not the builder
            val result = returnedMS.observe(cachePolicyNoCache, cachePolicyNoCache)
                    .filterTerminalValues().first()

            assert(result is LoadingState.Error)
            //confirm we have the existing model in the error model when filtering off
            result.value(filterExpired = false)?.customerId isEqualTo dataCustId
            //confirm we DO NOT have the existing model in the error model when filtering on
            result.value(filterExpired = true)?.customerId isEqualTo null
        }
    }

    @Test
    fun `CMS - Model old user signed out`() {
        setupManager()
        val dataCustId = "data"
        val networkCustId = "network"
        every { mockedCache.get(cacheKey) } returns null
        every { authManager.customerIdFlow } returns flowOf("")
        val modelData = DataDefaults.defaultData<UserInfoModel>().copy(customerId = dataCustId).addDefaultModelData()
        val networkData = DataDefaults.defaultData<UserInfoModel>().copy(
                customerId = networkCustId
        ).addDefaultModelData()
        val mutableState = MutableStateFlow<UserInfoModel?>(null)
        mutableState.value = modelData
        val returnedMS = manager.mrtCustomerModelState(
                model = { mutableState },
                modelBuilder = { _, _ -> Either.Success(networkData) },
                persist = {
                    mutableState.value = it
                },
                cacheKey = cacheKey
        )

        runTest {
            //observe with cache policy of no expire. This should return the first model data but not the builder
            val result = returnedMS.observe(cachePolicyNoCache, cachePolicyNoCache)
                    .filterTerminalValues().first()

            assert(result is LoadingState.Error)
            //confirm we have the existing model in the error model when filtering off
            result.value(filterExpired = false)?.customerId isEqualTo null
            //confirm we DO NOT have the existing model in the error model when filtering on
            result.value(filterExpired = true)?.customerId isEqualTo null
        }
    }

    @Test
    fun `CMS - Model old, model builder called successfully, persist called user signed in`() {
        setupManager()
        val dataCustId = "data"
        val networkCustId = "network"
        every { authManager.customerIdFlow } returns flowOf("loggedin")
        every { mockedCache.get(cacheKey) } returns null
        val modelData = DataDefaults.defaultData<UserInfoModel>().copy(customerId = dataCustId).addDefaultModelData()
        val networkData = DataDefaults.defaultData<UserInfoModel>().copy(
                customerId = networkCustId
        ).addDefaultModelData()
        val mutableState = MutableStateFlow<UserInfoModel?>(null)
        mutableState.value = modelData
        val returnedMS = manager.mrtCustomerModelState(
                model = { mutableState },
                modelBuilder = { _, _ -> Either.Success(networkData) },
                persist = {
                    mutableState.value = it
                },
                cacheKey = cacheKey
        )

        runTest {
            //observe with cache policy of no expire. This should return the first model data but not the builder
            val result = returnedMS.observe(cachePolicyNoCache, cachePolicyNoCache)
                    .filterTerminalValues().first()

            assert(result is LoadingState.Success)
            result.value()?.customerId isEqualTo networkCustId
        }
    }

    @Test
    fun `MSL - Model old, model builder called, persist called list re-ordered to reverse`() {
        setupManager()
        val dataCustId = "data"
        val networkCustId = "network"
        every { mockedCache.get(cacheKey) } returns null
        val modelData = DataDefaults.defaultData<UserInfoModel>().copy(customerId = dataCustId).addDefaultModelData()
        val networkData = DataDefaults.defaultData<UserInfoModel>().copy(
                customerId = networkCustId
        ).addDefaultModelData()
        val mutableState = MutableStateFlow(listOf(modelData))
        val returnedMS = manager.mrtModelStateList(
                sort = { it.reversed() },
                model = { mutableState },
                modelBuilder = {
                    Either.Success(listOf(networkData, modelData))
                },
                persist = {
                    mutableState.value = it
                },
                cacheKey = cacheKey
        )

        runTest {
            //observe with cache policy of no expire. This should return the first model data but not the builder
            val result = returnedMS.observeList(
                cachePolicyNoExpire,
                cachePolicyNoExpire,
                2
            ).filterTerminalValues().first()

            assert(result is LoadingState.Success)
            //should reverse the model data response and as a result network cust id should be first
            result.value()?.first()?.customerId isEqualTo networkCustId
        }

    }

    @Test
    fun `MSL - Model used, model builder not called, persist not called list re-ordered to reverse`() {
        setupManager()
        val dataCustId = "data"
        val networkCustId = "network"
        every { mockedCache.get(cacheKey) } returns null
        val modelData = DataDefaults.defaultData<UserInfoModel>().copy(customerId = dataCustId).addDefaultModelData()
        val networkData = DataDefaults.defaultData<UserInfoModel>().copy(
                customerId = networkCustId
        ).addDefaultModelData()
        val returnedMS = manager.mrtModelStateList(
                sort = { it.reversed() },
                model = { flowOf(listOf(modelData, networkData)) },
                modelBuilder = { Either.Success(listOf(networkData, modelData)) },
                persist = {},
                cacheKey = cacheKey
        )

        runTest {
            val expiryPolicy: ExpiryPolicy<List<BaseModel>> =
                    { models ->
                        expiryCheckCachePolicy(models, CACHE_EXP_NONE)
                    }
            //observe with cache policy of no expire. This should return the first model data but not the builder
            val result = returnedMS.observe(expiryPolicy, expiryPolicy)
                    .filterTerminalValues().first()

            assert(result is LoadingState.Success)
            //should reverse the model data response and as a result network cust id should be first
            result.value()?.first()?.customerId isEqualTo networkCustId
        }

    }

    @Test
    fun `MSL - Model used, model builder not called, persist not called list re-ordered to reverse expected size 2 getting 2`() {
        setupManager()
        val dataCustId = "data"
        val networkCustId = "network"
        every { mockedCache.get(cacheKey) } returns null
        val modelData = DataDefaults.defaultData<UserInfoModel>().copy(customerId = dataCustId).addDefaultModelData()
        val networkData = DataDefaults.defaultData<UserInfoModel>().copy(
                customerId = networkCustId
        ).addDefaultModelData()
        val returnedMS = manager.mrtModelStateList(
                sort = { it.reversed() },
                model = { flowOf(listOf(modelData, networkData)) },
                modelBuilder = { Either.Success(listOf(networkData, modelData)) },
                persist = {},
                cacheKey = cacheKey
        )

        runTest {
            val expiryPolicy: ExpiryPolicy<List<BaseModel>> =
                    { models ->
                        expiryCheckCachePolicy(models, CACHE_EXP_NONE)
                    }
            //observe with cache policy of no expire. This should return the first model data but not the builder
            val result = returnedMS.observeList(cachePolicyNoExpire, cachePolicyNoExpire, 2)
                    .filterTerminalValues().first()

            assert(result is LoadingState.Success)
            //should reverse the model data response and as a result network cust id should be first
            result.value()?.first()?.customerId isEqualTo networkCustId
        }
    }

    @Test
    fun `MSL - Model used, model builder not called, persist not called list re-ordered to reverse null expected size`() {
        setupManager()
        val dataCustId = "data"
        val networkCustId = "network"
        every { mockedCache.get(cacheKey) } returns null
        val modelData = DataDefaults.defaultData<UserInfoModel>().copy(customerId = dataCustId).addDefaultModelData()
        val networkData = DataDefaults.defaultData<UserInfoModel>().copy(
                customerId = networkCustId
        ).addDefaultModelData()
        val returnedMS = manager.mrtModelStateList(
                sort = { it.reversed() },
                model = { flowOf(listOf(networkData)) },
                modelBuilder = { Either.Success(listOf(networkData, modelData)) },
                persist = {},
                cacheKey = cacheKey
        )

        runTest {
            //observe with cache policy of no expire. This should return the first model data but not the builder
            val result = returnedMS.observeList(cachePolicyNoExpire, cachePolicyNoExpire, null)
                    .filterTerminalValues().first()

            assert(result is LoadingState.Success)
            //should reverse the model data response and as a result network cust id should be first
            result.value()?.first()?.customerId isEqualTo networkCustId
        }
    }

    @Test
    fun `CMSL - Model used, model builder not called, persist not called list re-ordered to reverse`() {
        setupManager()
        val dataCustId = "data"
        val networkCustId = "network"
        every { authManager.customerIdFlow } returns flowOf("loggedin")
        every { mockedCache.get(cacheKey) } returns null
        val modelData = DataDefaults.defaultData<UserInfoModel>().copy(customerId = dataCustId).addDefaultModelData()
        val networkData = DataDefaults.defaultData<UserInfoModel>().copy(
                customerId = networkCustId
        ).addDefaultModelData()
        val returnedMS = manager.mrtCustomerModelStateList(
                sort = { it.reversed() },
                model = { flowOf(listOf(modelData, networkData)) },
                modelBuilder = { _, _ -> Either.Success(listOf(networkData, modelData)) },
                persist = {},
                cacheKey = cacheKey
        )

        runTest {
            val expiryPolicy: ExpiryPolicy<List<BaseModel>> =
                    { models ->
                        expiryCheckCachePolicy(models, CACHE_EXP_NONE)
                    }
            //observe with cache policy of no expire. This should return the first model data but not the builder
            val result = returnedMS.observe(expiryPolicy, expiryPolicy)
                    .filterTerminalValues().first()

            assert(result is LoadingState.Success)
            //should reverse the model data response and as a result network cust id should be first
            result.value()?.first()?.customerId isEqualTo networkCustId
        }

    }
}
