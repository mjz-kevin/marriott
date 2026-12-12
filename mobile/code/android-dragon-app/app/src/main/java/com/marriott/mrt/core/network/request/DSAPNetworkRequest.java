package com.marriott.mrt.core.network.request;

import androidx.annotation.Nullable;

import com.marriott.mrt.core.network.AkamaiBMPInterceptor;
import com.marriott.mrt.core.network.interceptors.DSAPRequestInterceptor;
import com.marriott.mrt.core.network.interceptors.EdgeOneInterceptor;
import com.marriott.mrt.core.util.AuthManager;
import com.marriott.mrt.core.util.AuthStatus;
import com.marriott.mrt.v10.core.dependency_injection.CustomEntryPoint;
import com.marriott.mrt.v10.core.networking.DynamicEndpointResolver;
import com.marriott.mrt.v10.core.networking.graphql_services.core.DSAPNetworkInterceptor;
import com.marriott.mrt.v10.core.networking.graphql_services.core.DSAPRefreshAuthenticator;
import com.marriott.mrt.v10.core.networking.graphql_services.core.HRTInterceptor;
import com.marriott.mrt.v10.core.networking.graphql_services.core.KillSwitchInterceptor;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import okhttp3.Authenticator;
import okhttp3.CertificatePinner;
import okhttp3.Interceptor;
import retrofit2.Converter.Factory;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * @author Steven Byle
 */
public abstract class DSAPNetworkRequest extends NetworkRequest {

    // Logging Tag
    private static final String TAG = DSAPNetworkRequest.class.getSimpleName();

    @Inject
    protected DSAPRequestInterceptor mRequestInterceptor;

    @Inject
    KillSwitchInterceptor mKillSwitchInterceptor;

    @Inject
    DSAPRefreshAuthenticator mRefreshAuthenticator;

    @Inject
    HRTInterceptor mHRTInterceptor;

    @Inject
    AkamaiBMPInterceptor mAkamaiBMPInterceptor;

    @Inject
    EdgeOneInterceptor edgeOneInterceptor;

    @Inject
    DSAPNetworkInterceptor mDsapNetworkInterceptor;

    @Inject
    GsonConverterFactory mGsonConverterFactory;

    @Inject
    DynamicEndpointResolver dynamicEndpointResolver;

    @Inject @Nullable
    CertificatePinner mCertificatePinner;

    @Inject
    AuthManager authManager;

    protected DSAPNetworkRequest(String senderTag, Priority priority, Boolean isAsync,
            Boolean cacheResponse, long cacheExpiration, long updateCacheExpiration,
            NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, updateCacheExpiration,
                networkParams);
        CustomEntryPoint.Companion.component().inject(this);
    }

    @Override
    public String getServicesBaseUrl() {
        return dynamicEndpointResolver.dsapBaseUrl();
    }

    @Override
    public List<Interceptor> getRequestInterceptors() {
        List<Interceptor> interceptors = new ArrayList<>();
        interceptors.add(mRequestInterceptor);
        interceptors.add(mKillSwitchInterceptor);
        interceptors.add(mHRTInterceptor);
        interceptors.add(mAkamaiBMPInterceptor);
        interceptors.add(edgeOneInterceptor);
        return interceptors;
    }

    @Override
    public List<Interceptor> getNetworkInterceptors() {
        List<Interceptor> networkInterceptors = new ArrayList<>();
        networkInterceptors.add(mDsapNetworkInterceptor);
        return networkInterceptors;
    }

    @Override
    public Authenticator getAuthenticator() {
        return mRefreshAuthenticator;
    }

    @Override
    public Factory getResponseConverterFactory() {
        return mGsonConverterFactory;
    }

    @Override
    public CertificatePinner getCertPinner() {
        return mCertificatePinner;
    }

    @Override
    protected void onAuthenticationRequired() {
        // If a 401 is received and the user was signed in, prompt them to sign in again.
        // We only do this if the user was signed in to avoid prompting signed out users when the
        // API is unexpectedly throwing 401s for unrelated issues.
        if (!authManager.getCustomerIdOrEmpty().isEmpty()) {
            authManager.postSignInStatus(AuthStatus.SignInRequired.INSTANCE);
        }
    }
}
