package com.marriott.mrt.core.network;

import androidx.annotation.NonNull;

import org.apache.commons.lang3.StringUtils;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import retrofit2.Retrofit;

/**
 * By default, Retrofit callbacks through the {@link retrofit2.Callback} interface occur on the main
 * thread. By providing our own {@link Executor}, we can specify which thread Retrofit should use.
 * This allows us to do any processing of the response off of the main thread before we notify the
 * UI. This {@link Executor} is used by the {@link Retrofit} adapters that are created and cached in
 * {@link NetworkService}.
 * <p>
 * Created by amykich on 2/6/18.
 */
public class NetworkCallBackExecutor implements Executor {

    //JPG MDGX-21673 - Additional thread to send the callback response in the appropriate thread, in case
    //we're using a shared retrofit instance between calls originating from different threads.
    private static final int THREAD_COUNT = 2;
    private Executor mWorkerThreadExecutor = Executors.newFixedThreadPool(THREAD_COUNT);

    @Override
    public void execute(@NonNull Runnable runnable) {
        if (StringUtils.equals(Thread.currentThread().getName(), NetworkTaskExecutor.class.getName())) {
            // synchronous request
            // execute callback on current NetworkService thread
            // blocks other requests until this one is done processing
            runnable.run();
        } else {
            // asynchronous request
            // execute callback on worker thread
            // prevents Retrofit sending the callback to the main thread
            mWorkerThreadExecutor.execute(runnable);
        }
    }
}
