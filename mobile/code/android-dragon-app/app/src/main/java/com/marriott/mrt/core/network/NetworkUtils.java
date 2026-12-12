package com.marriott.mrt.core.network;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.NetworkRequest;
import com.marriott.mrt.core.network.request.RequestQueue;

/**
 * Utility class for commonly used network functions.
 *
 * @author Steven Byle
 */
public class NetworkUtils {

    private static final String TAG = NetworkUtils.class.getSimpleName();

    private static NetworkTaskExecutor mNetworkService = NetworkTaskExecutor.getInstance();

    /**
     * Method to create a unique tag for an instance of a class, based on system nano time. This is
     * typically used to bind a sender tag to a network request object.
     *
     * @param c
     *         the class to generate the tag for
     *
     * @return the unique tag for the class instance
     */
    public static String generateUniqueTag(Class c) {
        return (c.getSimpleName() + "_" + System.nanoTime());
    }

    /**
     * Add a network request to the request queue.
     *
     * @param networkRequest
     *         request to be queued
     *
     * @return if the request was successfully added to the queue
     */
    public static synchronized boolean queueNetworkRequest(NetworkRequest networkRequest) {
        return RequestQueue.queueRequest(networkRequest);
    }

    /**
     * @param context
     *         context to start the service from
     *
     * @deprecated use {@link #execute()} instead.
     */
    @Deprecated
    public static synchronized void startNetworkService(Context context) {
        execute();
    }

    /**
     * New method added to run the service using thread pool. This method can now be used in
     * presenters as it doesn't use any android specific API .
     */
    public static synchronized void execute() {
        try {
            mNetworkService.execute();
        }
        catch (Exception e) {
            TLogger.e(TAG, "Exception starting service.", e);
        }
    }

    /**
     * Add a network request to the requese queue and execute the queue
     *
     * @param networkRequest
     *         request to be queued and executed
     */
    public static synchronized void execute(NetworkRequest networkRequest) {
        queueNetworkRequest(networkRequest);
        execute();
    }
}
