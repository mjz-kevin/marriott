package com.marriott.mrt.v10.core.repositories

import android.util.LruCache
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.util.filterTerminalValues
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MRTModelStateManagerTest : MarriottBaseTest() {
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
    fun `MS - cancel active jobs`() {
        val scope = CoroutineScope(Dispatchers.IO)
        manager = MRTModelStateManager(authManager = authManager, applicationScope = scope)

        //using reflection set the mocked cache
        val targetProperty = MRTModelStateManager::class.java.getDeclaredField("activeStates")
        targetProperty.isAccessible = true
        targetProperty.set(manager, mockedCache)

        val data = defaultData<UserInfoModel>().addDefaultModelData()
        val stubbedMS = MRTModelState(
                model = { flowOf(data) },
                modelBuilder = { Either.Success(data) },
                persist = {}
        )

        every { mockedCache.get(cacheKey) } returns stubbedMS
        every { mockedCache.snapshot() } returns mapOf(Pair(cacheKey, stubbedMS))
        val returnedMS = manager.mrtModelState(
                model = { flowOf(data) },
                modelBuilder = { Either.Success(data) },
                persist = {},
                cacheKey = cacheKey,

                )

        verify { mockedCache.get(cacheKey) }
        verify(exactly = 0) { mockedCache.put(cacheKey, any()) }
        returnedMS isEqualTo stubbedMS

        runTest {
            val result = returnedMS.observe(cachePolicyNoExpire, cachePolicyNoExpire).filterTerminalValues().first()
            result.value()?.customerId isEqualTo ""
            scope.cancel()
        }
    }

    @Test
    fun `MS- verify that mocked cache is checked and a new Model state returned`() {
        setupManager()

        every { mockedCache.get(cacheKey) } returns null
        val data = defaultData<UserInfoModel>()
        val returnedMS = manager.mrtModelState(
                model = { flowOf(data) },
                modelBuilder = { Either.Success(data) },
                persist = {},
                cacheKey = cacheKey,

                )
        verify { mockedCache.get(cacheKey) }
        verify { mockedCache.put(cacheKey, any()) }
        returnedMS isNotEqualTo null
    }

    @Test
    fun `MS- verify that mocked cache is checked is not empty`() {
        setupManager()

        val data = defaultData<UserInfoModel>()
        val stubbedMS = MRTModelState(
                model = { flowOf(data) },
                modelBuilder = { Either.Success(data) },
                persist = {}
        )

        every { mockedCache.get(cacheKey) } returns stubbedMS
        val returnedMS = manager.mrtModelState(
                model = { flowOf(data) },
                modelBuilder = { Either.Success(data) },
                persist = {},
                cacheKey = cacheKey,

                )
        verify { mockedCache.get(cacheKey) }
        verify(exactly = 0) { mockedCache.put(cacheKey, any()) }
        returnedMS isEqualTo stubbedMS
    }

    @Test
    fun `MSL- verify that mocked cache is checked and a new Model state returned`() {
        setupManager()

        every { mockedCache.get(cacheKey) } returns null
        val data = listOf(defaultData<UserInfoModel>(), defaultData<UserInfoModel>())
        val returnedMS = manager.mrtModelStateList(
                sort = { it.reversed() },
                model = { flowOf(data) },
                modelBuilder = { Either.Success(data) },
                persist = {},
                cacheKey = cacheKey,
        )
        verify { mockedCache.get(cacheKey) }
        verify { mockedCache.put(cacheKey, any()) }
        returnedMS isNotEqualTo null
    }

    @Test
    fun `MSL- verify that mocked cache is checked is not empty`() {
        setupManager()

        val data = listOf(defaultData<UserInfoModel>(), defaultData<UserInfoModel>())
        val stubbedMS = MRTModelState(
                model = { flowOf(data) },
                modelBuilder = { Either.Success(data) },
                persist = {}
        )

        every { mockedCache.get(cacheKey) } returns stubbedMS
        val returnedMS = manager.mrtModelStateList(
                sort = { it.reversed() },
                model = { flowOf(data) },
                modelBuilder = { Either.Success(data) },
                persist = {},
                cacheKey = cacheKey,
        )

        verify { mockedCache.get(cacheKey) }
        verify(exactly = 0) { mockedCache.put(cacheKey, any()) }
        returnedMS isEqualTo stubbedMS
    }

    @Test
    fun `CMS- verify that mocked cache is checked and a new Model state returned`() {
        setupManager()

        every { mockedCache.get(cacheKey) } returns null
        val data = defaultData<UserInfoModel>()
        val returnedMS = manager.mrtCustomerModelState(
                model = { flowOf(data) },
                modelBuilder = { _, _ -> Either.Success(data) },
                persist = {},
                cacheKey = cacheKey,

                )
        verify { mockedCache.get(cacheKey) }
        verify { mockedCache.put(cacheKey, any()) }
        returnedMS isNotEqualTo null
    }

    @Test
    fun `CMS- verify that mocked cache is checked is not empty`() {
        setupManager()

        val data = defaultData<UserInfoModel>()
        val stubbedMS = MRTCustomerModelState(
                model = { flowOf(data) },
                authManager = authManager,
                modelBuilder = { _, _ -> Either.Success(data) },
                persist = {}
        )

        every { mockedCache.get(cacheKey) } returns stubbedMS
        val returnedMS = manager.mrtCustomerModelState(
                model = { flowOf(data) },
                modelBuilder = { _, _ -> Either.Success(data) },
                persist = {},
                cacheKey = cacheKey,

                )
        verify { mockedCache.get(cacheKey) }
        verify(exactly = 0) { mockedCache.put(cacheKey, any()) }
        returnedMS isEqualTo stubbedMS
    }

    @Test
    fun `CMSL- verify that mocked cache is checked and a new Model state returned`() {
        setupManager()

        every { mockedCache.get(cacheKey) } returns null
        val data = listOf(defaultData<UserInfoModel>(), defaultData<UserInfoModel>())
        val returnedMS = manager.mrtCustomerModelStateList(
                sort = { it.reversed() },
                model = { flowOf(data) },
                modelBuilder = { _, _ -> Either.Success(data) },
                persist = {},
                cacheKey = cacheKey,

                )
        verify { mockedCache.get(cacheKey) }
        verify { mockedCache.put(cacheKey, any()) }
        returnedMS isNotEqualTo null
    }

    @Test
    fun `CMSL- verify that mocked cache is checked is not empty`() {
        setupManager()

        val data = listOf(defaultData<UserInfoModel>(), defaultData<UserInfoModel>())
        val stubbedMS = MRTCustomerModelState(
                model = { flowOf(data) },
                authManager = authManager,
                modelBuilder = { _, _ -> Either.Success(data) },
                persist = {}
        )

        every { mockedCache.get(cacheKey) } returns stubbedMS
        val returnedMS = manager.mrtCustomerModelStateList(
                sort = { it.reversed() },
                model = { flowOf(data) },
                modelBuilder = { _, _ -> Either.Success(data) },
                persist = {},
                cacheKey = cacheKey,

                )
        verify { mockedCache.get(cacheKey) }
        verify(exactly = 0) { mockedCache.put(cacheKey, any()) }
        returnedMS isEqualTo stubbedMS
    }
}
