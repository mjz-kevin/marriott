package com.marriott.mrt.core.network.interceptors;

import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys;
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderValues;
import com.marriott.mrt.core.util.AuthManager;
import com.marriott.mrt.core.util.CrittercismUtils;

import java.io.IOException;

import javax.inject.Inject;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * This class is designed for only Salesforce APIs.
 */
public class SalesforceRequestInterceptor implements Interceptor {

    @Inject
    AuthManager mAuthManager;

    @Inject
    public SalesforceRequestInterceptor(AuthManager authManager) {
        mAuthManager = authManager;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        Request.Builder requestBuilder = request.newBuilder();
        // Add in static headers
        requestBuilder.addHeader(HeaderKeys.ACCEPT, HeaderValues.ACCEPT_APPLICATION_JSON);
        requestBuilder.addHeader(HeaderKeys.CONTENT_TYPE, HeaderValues.ACCEPT_APPLICATION_JSON);
        requestBuilder.addHeader(HeaderKeys.X_CHATTER_ENTITY_ENCODING, HeaderValues.X_CHATTER_ENTITY_ENCODING_FALSE);
        requestBuilder.addHeader(HeaderKeys.X_PRETTY_PRINT, HeaderValues.X_PRETTY_PRINT_1);

        // Add in dynamic headers
        requestBuilder.addHeader(HeaderKeys.ACCEPT_LANGUAGE, InterceptorUtils.getLanguageLocale());

        // only include basic and bearer tokens on encrypted requests
        if (request.isHttps()) {
            requestBuilder.addHeader(HeaderKeys.AUTHORIZATION,
                    InterceptorUtils.getSalesforceAuthorization(mAuthManager, true));
        }
        else {
            CrittercismUtils.leaveBreadCrumb(SalesforceRequestInterceptor.class, "intercept(Chain)",
                    "HTTP Request: " + request.url().toString());
        }

        return chain.proceed(requestBuilder.build());
    }
}