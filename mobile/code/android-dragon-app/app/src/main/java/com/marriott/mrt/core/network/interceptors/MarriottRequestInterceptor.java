package com.marriott.mrt.core.network.interceptors;

import java.io.IOException;

import javax.inject.Inject;

import okhttp3.Interceptor;
import okhttp3.Response;

/**
 * Created by abarb345 on 9/1/16.
 */
public class MarriottRequestInterceptor implements Interceptor {

    @Inject
    public MarriottRequestInterceptor() {
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        return chain.proceed(chain.request());
    }
}

