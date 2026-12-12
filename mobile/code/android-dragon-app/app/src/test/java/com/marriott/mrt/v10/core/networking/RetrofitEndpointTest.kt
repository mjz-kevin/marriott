package com.marriott.mrt.v10.core.networking

import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.network.GsonObject
import com.marriott.mrt.v10.core.networking.bright_cove.BCService
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import org.junit.Test
import retrofit2.converter.gson.GsonConverterFactory

class RetrofitEndpointTest {
    private val gson = GsonObject.getGson(false, false)
    private val okHttpClientBuilder: OkHttpClient.Builder = OkHttpClient.Builder()

    private val endpoint = RetrofitEndpoint {
        endpoint = "https://test.com"
        converterFactory = GsonConverterFactory.create(gson)
        okHttpClient = okHttpClientBuilder.build()
    }

    @Test
    fun `test retrofit adapter created only once`() = runTest {
        val adapter = endpoint.retrofitAdapter()
        assert(endpoint.retrofitAdapter() === adapter)
    }

    @Test
    fun `test service creation`() = runTest {
        val service = endpoint.service<BCService>()
        assert(service is BCService)
    }
}
