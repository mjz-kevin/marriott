package com.marriott.mrt.core.network.v3;

import com.marriott.mrt.core.network.AkamaiBMPInterceptor;
import com.marriott.mrt.core.network.interceptors.EdgeOneInterceptor;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.v10.core.dependency_injection.CustomEntryPoint;
import com.marriott.mrt.v10.core.networking.graphql_services.core.DSAPNetworkInterceptor;
import com.marriott.mrt.v10.core.networking.graphql_services.core.HRTInterceptor;
import com.marriott.mrt.v10.core.networking.graphql_services.core.KillSwitchInterceptor;
import com.marriott.mrt.v10.core.networking.v3.interceptors.DSAPV3RequestInterceptor;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import okhttp3.Interceptor;

/**
 * Created by vjoy121 on 08/28/19.
 */

public abstract class DSAPV3NetworkRequest extends DSAPNetworkRequest {

    @Inject
    DSAPV3RequestInterceptor mDSAPV3RequestInterceptor;

    @Inject
    KillSwitchInterceptor mKillSwitchInterceptor;

    @Inject
    HRTInterceptor mHRTInterceptor;

    @Inject
    AkamaiBMPInterceptor mAkamaiBMPInterceptor;

    @Inject
    EdgeOneInterceptor edgeOneInterceptor;

    @Inject
    DSAPNetworkInterceptor mDsapNetworkInterceptor;

    protected DSAPV3NetworkRequest(String senderTag, Priority priority, Boolean isAsync,
                                   Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
                                   NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
        CustomEntryPoint.Companion.component().inject(this);
    }

    @Override
    public List<Interceptor> getRequestInterceptors() {
        List<Interceptor> interceptors = new ArrayList<>();
        interceptors.add(mDSAPV3RequestInterceptor);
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
    public String getRetrofitKey() {
        String retrofitKey = super.getRetrofitKey();
        return retrofitKey + "_V3";
    }
}
