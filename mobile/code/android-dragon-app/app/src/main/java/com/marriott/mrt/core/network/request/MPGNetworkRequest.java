package com.marriott.mrt.core.network.request;

import com.marriott.mrt.core.config.AppConfig;
import com.marriott.mrt.core.network.interceptors.MPGRequestInterceptor;
import com.marriott.mrt.v10.core.dependency_injection.CustomEntryPoint;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;

import okhttp3.Authenticator;
import okhttp3.Interceptor;
import retrofit2.Converter;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Created by jgarduno on 11/7/17.
 */
public abstract class MPGNetworkRequest extends NetworkRequest {

    // Logging Tag
    private static final String TAG = MPGNetworkRequest.class.getSimpleName();

    @Inject
    MPGRequestInterceptor mRequestInterceptor;

    @Inject
    GsonConverterFactory mGsonConverterFactory;

    protected MPGNetworkRequest(String senderTag, Priority priority, Boolean isAsync,
                                Boolean cacheResponse, long cacheExpiration, long updateCacheExpiration,
                                NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, updateCacheExpiration, networkParams);
        CustomEntryPoint.Companion.component().inject(this);
    }

    @Override
    public String getServicesBaseUrl() {
        return AppConfig.MPG_API_BASE_URL;
    }

    @Override
    public List<Interceptor> getRequestInterceptors() {
        List<Interceptor> interceptors = new ArrayList<>();
        interceptors.add(mRequestInterceptor);
        return interceptors;
    }

    @Override
    public List<Interceptor> getNetworkInterceptors() {
        return Collections.emptyList();
    }

    @Override
    public Authenticator getAuthenticator() {
        return null;
    }

    @Override
    public Converter.Factory getResponseConverterFactory() {
        return mGsonConverterFactory;
    }
}
