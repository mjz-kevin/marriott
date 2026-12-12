package com.marriott.mrt.core.network.interceptors;

import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys;
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderValues;
import com.marriott.mrt.core.util.AuthManager;
import com.marriott.mrt.core.util.CrittercismUtils;
import com.marriott.mrt.v10.core.networking.v3.interceptors.DSAPBaseInterceptor;
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository;

import java.io.IOException;

import javax.inject.Inject;

import okhttp3.Request;
import okhttp3.Response;

/**
 * Request interceptor that attaches global headers for all {@link com.marriott.mrt.core.network.request.DSAPNetworkRequest}
 * sent with NetworkService.
 *
 * @author Steven Byle
 */
public class DSAPV1RequestInterceptor extends DSAPBaseInterceptor {

    private AuthManager mAuthManager;

    @Inject
    public DSAPV1RequestInterceptor(AuthManager authManager,
                                    DebugRepository debugRepository) {
        super(debugRepository);
        mAuthManager = authManager;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();
        Request.Builder requestBuilder = original.newBuilder();

        requestBuilder.addHeader(HeaderKeys.ACCEPT_LANGUAGE, InterceptorUtils.getLanguageLocale());
        requestBuilder.addHeader(HeaderKeys.USER_AGENT, InterceptorUtils.getAppUserAgent());
        requestBuilder.addHeader(HeaderKeys.X_PRIVACY_IGNORE, Boolean.toString(true));
        // only include basic and bearer tokens on encrypted requests
        if (original.isHttps()) {
            requestBuilder.addHeader(HeaderKeys.AUTHORIZATION,
                    InterceptorUtils.getAuthorization(mAuthManager,
                            HeaderValues.AUTHORIZATION_BASIC_DSAP_V1, true));
        } else {
            CrittercismUtils.leaveBreadCrumb(DSAPV1RequestInterceptor.class, "intercept(Chain)",
                    "HTTP Request: " + original.url().toString());
        }

        appendDSAPClusterCodeToRequest(original, requestBuilder);

        return chain.proceed(requestBuilder.build());
    }
}
