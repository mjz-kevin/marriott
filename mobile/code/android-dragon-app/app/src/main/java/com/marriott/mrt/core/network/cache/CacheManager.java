package com.marriott.mrt.core.network.cache;

/**
 * Created by jmcbride on 9/2/16.
 */

import android.content.Context;
import android.os.AsyncTask;
import android.util.LruCache;

import com.jakewharton.disklrucache.DiskLruCache;
import com.marriott.mrt.BuildConfig;
import com.marriott.mrt.core.config.AppConstants;
import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.request.NetworkRequest;
import com.marriott.mrt.core.network.response.NetworkResponse;

import org.apache.commons.lang3.StringUtils;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/**
 * Caching solution consisting of a memory and disk cache layer. Responses are immediately written
 * to memory cache to improve read and write times while being written to persistent disk cache in a
 * background thread. When reading, memory cache will be checked first and disk cache will only be
 * accessed if the desired response is not available in memory.
 *
 * @author Adapted from https://github.com/fhucho/simple-disk-cache License Apache 2.0
 */
public class CacheManager {

    private static final String TAG = CacheManager.class.getSimpleName();
    private static final int MEMORY_CACHE_SIZE = 20;
    private static final int DISK_CACHE_VALUE_COUNT = 1;

    private static final List<File> sUsedDirs = new ArrayList<>();

    private static CacheManager sCacheManager;

    private int mAppVersion;
    private LruCache<String, NetworkResponse> mMemoryLruCache;
    private DiskLruCache mDiskLruCache;

    private CacheManager(File dir, int appVersion, long maxSize) throws IOException {
        mAppVersion = appVersion;
        mMemoryLruCache = new LruCache<>(MEMORY_CACHE_SIZE);
        mDiskLruCache = DiskLruCache.open(dir, appVersion, DISK_CACHE_VALUE_COUNT, maxSize);
    }

    /**
     * Gets an instance of the existing CacheManager, or loads it from storage if it does not exist.
     * In short, this is singleton implementation
     *
     * @return
     */
    public static CacheManager getInstance(Context context) {
        if (sCacheManager == null) {
            try {
                Long cacheSize = DiskCacheUtils.calculateDiskCacheSize(context
                                .getApplicationContext().getFilesDir(),
                        DiskCacheUtils.DISK_CACHE_CONFIG_MARRIOTT_NETWORK.getMinSizeBytes(),
                        DiskCacheUtils.DISK_CACHE_CONFIG_MARRIOTT_NETWORK.getMaxSizeBytes());

                sCacheManager = new CacheManager(new File(context.getApplicationContext()
                        .getFilesDir(), AppConstants.CACHE_FILENAME), BuildConfig.VERSION_CODE,
                        cacheSize);
            }
            catch (IOException e) {
                TLogger.e(TAG, "Exception getting CacheManager Instance:\n" + e.getMessage());
            }
        }

        return sCacheManager;
    }

    public static synchronized CacheManager open(File dir, int appVersion, long maxSize) throws IOException {
        if (sUsedDirs.contains(dir)) {
            throw new IllegalStateException("Cache dir " + dir.getAbsolutePath() + " was used before.");
        }

        sUsedDirs.add(dir);

        return new CacheManager(dir, appVersion, maxSize);
    }

    /**
     * Adds the response to memory and disk cache.
     *
     * @param networkRequest
     *         the corresponding request that generates the response
     * @param networkResponse
     *         the response to cache
     */
    public synchronized void addResponseToCache(NetworkRequest networkRequest,
            NetworkResponse networkResponse) {

        if (networkRequest == null || networkResponse == null) {
            return;
        }

        // generate key from request
        String responseKey = CacheUtils.getResponseKey(networkRequest);

        // get any existing response from cache
        NetworkResponse cachedResponse = getBaseResponseFromCache(responseKey,
                networkResponse.getClass());

        // add all 'includes' and multiStatus items to response
        networkResponse = CacheUtils.mergeResponseIncludes(networkResponse, cachedResponse);

        // Add time for each requested include
        String[] requestedIncludes = CacheUtils.getIncludes(networkRequest);
        if (requestedIncludes != null) {
            for (String includeName : requestedIncludes) {
                if (StringUtils.isNotEmpty(includeName)) {
                    networkResponse.setIncludeTimeOfResponse(includeName,
                            networkResponse.getTimeOfResponse());
                }
            }
        }

        // add to memory and disk cache
        mMemoryLruCache.put(responseKey, networkResponse);
        putDisk(responseKey, networkResponse.toJson());
    }

    /**
     * Gets any response cached with the provided key. Checks memory first and then disk. This will
     * not check for any requested includes. This is useful when we are adding or updating a
     * response in cache, so we can get any existing response to add the new include elements to.
     *
     * @param responseKey
     *         the key you want to find a cached response for.
     *
     * @return The cached response or null if no response was found.
     */
    private NetworkResponse getBaseResponseFromCache(String responseKey,
            Class<? extends NetworkResponse> networkResponseType) {

        // check memory cache
        NetworkResponse cachedNetworkResponse = mMemoryLruCache.get(responseKey);
        if (cachedNetworkResponse != null) {
            return cachedNetworkResponse;
        }

        // check disk cache
        StringEntry se = getString(responseKey);
        if (se == null) {
            // no entry found on disk
            return null;
        }
        else {
            cachedNetworkResponse = GsonObject.fromJson(se.getString(), networkResponseType);
        }

        return cachedNetworkResponse;
    }

    /**
     * This method is deprecated. Please use {@code getResponseFromCache(NetworkRequest) instead.}
     *
     * @param networkRequest
     *         the request that generates the response
     * @param networkResponseType
     *         the class type of the NetworkResponse corresponding to the request
     *
     * @return a NetworkResponse object or null if a response does not exist for the request param
     */
    @Deprecated
    public NetworkResponse getResponseFromCache(NetworkRequest networkRequest,
            Class<? extends NetworkResponse> networkResponseType) {
        if (networkRequest == null) {
            return null;
        }

        String responseKey = CacheUtils.getResponseKey(networkRequest);
        String[] requestedIncludes = CacheUtils.getIncludes(networkRequest);

        // check memory cache
        NetworkResponse cachedNetworkResponse = mMemoryLruCache.get(responseKey);
        if (cachedNetworkResponse != null
            && CacheUtils.responseHasAllIncludes(cachedNetworkResponse, requestedIncludes)) {
            // memory cache has the response
            TLogger.d(TAG, "Getting response from memory cache.\n    " + responseKey);
            cachedNetworkResponse.setFromCache(true, requestedIncludes);
            return cachedNetworkResponse;
        }

        // check disk cache
        StringEntry se = getString(responseKey);
        if (se == null) {
            // no entry found on disk
            return null;
        }
        else {
            cachedNetworkResponse = GsonObject.fromJson(se.getString(), networkResponseType);
            if (cachedNetworkResponse != null
                && CacheUtils.responseHasAllIncludes(cachedNetworkResponse, requestedIncludes)) {
                // disk cache has the response
                // write to memory cache and return
                mMemoryLruCache.put(responseKey, cachedNetworkResponse);
                cachedNetworkResponse.setFromCache(true, requestedIncludes);
                TLogger.d(TAG, "Getting response from disk cache.\n    " + responseKey);
                return cachedNetworkResponse;
            }
        }

        // cached response not found anywhere
        return null;
    }

    /**
     * Gets the response data from the file cache.
     * <p>
     * This implementation will return a cached response regardless of how old it is. Utilize
     * NetworkResponse's hasResponseExpired() method to checked if the response is too old.
     * Alternatively call getUnexpiredResponseFromCache() to only get fresh responses.
     *
     * @param networkRequest
     *         the request that generates the response
     *
     * @return a NetworkResponse object or null if a response does not exist for the request param
     */
    public NetworkResponse getResponseFromCache(NetworkRequest networkRequest) {
        if (networkRequest == null) {
            return null;
        }
        return getResponseFromCache(networkRequest, networkRequest.getNetworkResponseClass());
    }

    /**
     * This method is deprecated. Please use {@code getUnexpiredResponseFromCache(NetworkRequest,
     * long) instead.}
     *
     * @param networkRequest
     *         the request that generates the response
     * @param networkResponseType
     *         the class type of the NetworkResponse corresponding to the request
     *
     * @return a NetworkResponse object or null if a response does not exist for the request param
     * or if it is expired
     */
    @Deprecated
    public NetworkResponse getUnexpiredResponseFromCache(NetworkRequest networkRequest,
            Class<? extends NetworkResponse> networkResponseType, long maxCacheExpiration) {
        NetworkResponse networkResponse = getResponseFromCache(networkRequest, networkResponseType);
        if (networkResponse != null && !networkResponse.hasResponseExpired(maxCacheExpiration)) {
            return networkResponse;
        }

        return null;
    }

    /**
     * Gets the response data from the file cache.
     * <p>
     * This implementation will only return a cached response if it is less than the max age defined
     * by maxCacheExpiration.
     *
     * @param networkRequest
     *         the request that generates the response
     *
     * @return a NetworkResponse object or null if a response does not exist for the request param
     * or if it is expired
     */
    public NetworkResponse getUnexpiredResponseFromCache(NetworkRequest networkRequest,
            long maxCacheExpiration) {
        if (maxCacheExpiration == AppConstants.CACHE_EXPIRATION_NONE) {
            return getResponseFromCache(networkRequest);
        }
        else {
            return getUnexpiredResponseFromCache(networkRequest,
                    networkRequest.getNetworkResponseClass(), maxCacheExpiration);
        }
    }

    /**
     * This method is deprecated. Please use {@code removeResponseFromCache(NetworkRequest)
     * instead.}
     *
     * @param networkRequest
     *         the corresponding request that generates the response. If the request has 'include'
     *         params, only those includes will be removed.
     * @param networkResponseType
     *         the class type of the response for the given request
     *
     * @return true if the response was deleted, false otherwise
     */
    @Deprecated
    public synchronized void removeResponseFromCache(NetworkRequest networkRequest,
            Class<? extends NetworkResponse> networkResponseType) {
        if (networkRequest == null) {
            return;
        }

        String responseKey = CacheUtils.getResponseKey(networkRequest);
        String[] requestIncludes = CacheUtils.getIncludes(networkRequest);

        if (requestIncludes == null) {
            // remove entire response
            mMemoryLruCache.remove(responseKey);
            removeDisk(responseKey);
        }
        else {
            // only remove specified includes
            // get cached response from memory or disk
            boolean fromMemory = true;
            NetworkResponse cachedResponse = mMemoryLruCache.get(responseKey);
            if (cachedResponse == null) {
                cachedResponse = getBaseResponseFromCache(responseKey, networkResponseType);
                fromMemory = false;
            }

            if (cachedResponse != null) {
                cachedResponse = CacheUtils.removeResponseIncludes(cachedResponse,
                        networkResponseType, requestIncludes);

                if (cachedResponse != null) {
                    for (String requestInclude : requestIncludes) {
                        if (StringUtils.isNotEmpty(requestInclude)) {
                            cachedResponse.setIncludeTimeOfResponse(requestInclude, null);
                        }
                    }

                    // includes removed - update cache
                    if (fromMemory) {
                        // response was in memory, so update it there too
                        mMemoryLruCache.put(responseKey, cachedResponse);
                    }
                    putDisk(responseKey, cachedResponse.toJson());
                }
            }
        }
    }

    /**
     * Removes the response data from the file cache
     *
     * @param networkRequest
     *         the corresponding request that generates the response. If the request has 'include'
     *         params, only those includes will be removed.
     *
     * @return true if the response was deleted, false otherwise
     */
    public synchronized void removeResponseFromCache(NetworkRequest networkRequest) {
        removeResponseFromCache(networkRequest, networkRequest.getNetworkResponseClass());
    }

    /**
     * Clear all of the cache. User should be sure there are no outstanding operations.
     *
     * @throws IOException
     */
    public synchronized void clear() throws IOException {
        // clear memory cache
        mMemoryLruCache.evictAll();

        // clear disk cache
        File dir = mDiskLruCache.getDirectory();
        long maxSize = mDiskLruCache.getMaxSize();
        mDiskLruCache.delete();
        mDiskLruCache = DiskLruCache.open(dir, mAppVersion, DISK_CACHE_VALUE_COUNT, maxSize);
    }

    /**
     * Get the cached {@link StringEntry} for the given key. This method looks for a matching
     * key/value pair to get the {@link StringEntry} value.
     *
     * @param responseKey
     *         the key you want to find a cached response for.
     *
     * @return the cached {@link StringEntry} that holds the JSON String representation of the
     * cached response for the given key or null if there is no matching key in the cache.
     */
    public StringEntry getString(String responseKey) {
        DiskLruCache.Snapshot snapshot;
        try {
            snapshot = mDiskLruCache.get(toInternalKey(responseKey));
        }
        catch (IOException e) {
            TLogger.e(TAG, "Exception getting Snapshot in CacheManager:\n" + e.getMessage());
            return null;
        }

        if (snapshot == null) {
            return null;
        }

        try {
            return new StringEntry(snapshot.getString(InputStreamEntry.VALUE_IDX));
        }
        catch (IOException e) {
            TLogger.e(TAG, "Exception creating StringEntry in CacheManager:\n" + e.getMessage());
            return null;
        }
        finally {
            snapshot.close();
        }
    }

    /**
     * Check if the cache contains a response for the given {@link NetworkRequest}.
     *
     * @param networkRequest
     *         the {@link NetworkRequest} to check for a response for.
     *
     * @return true if the cache contains a response for the given {@link NetworkRequest}.
     */
    public boolean contains(NetworkRequest networkRequest) {
        return getResponseFromCache(networkRequest) != null;
    }

    private void putDisk(String responseKey, String value) {
        // use AsyncTask to write to the disk in a background thread
        // AsyncTask manages a thread pool for us
        new AsyncTask<String, Void, Void>() {
            @Override
            protected Void doInBackground(String... params) {
                if (params != null && params.length >= 2) {
                    String responseKey = params[0];
                    String value = params[1];

                    OutputStream cos = null;
                    try {
                        cos = openStream(responseKey);
                        cos.write(value.getBytes());
                    }
                    catch (Exception e) {
                        TLogger.e(TAG, "Exception putting value in CacheManager", e);
                    }
                    finally {
                        if (cos != null) {
                            try {
                                cos.close();
                            }
                            catch (Exception e) {
                                TLogger.e(TAG, "Exception closing open stream", e);
                            }
                        }
                    }
                }
                return null;
            }
        }.execute(responseKey, value);
    }

    private void removeDisk(String responseKey) {
        // use AsyncTask to write to the disk in a background thread
        // AsyncTask manages a thread pool for us
        new AsyncTask<String, Void, Void>() {
            @Override
            protected Void doInBackground(String... params) {
                if (params != null && params.length >= 1) {
                    String responseKey = params[0];

                    try {
                        mDiskLruCache.remove(toInternalKey(responseKey));
                    }
                    catch (IOException e) {
                        TLogger.e(TAG, "Exception removing response from CacheManager", e);
                    }
                }
                return null;
            }
        }.execute(responseKey);
    }

    private OutputStream openStream(String responseKey)
            throws IOException {
        DiskLruCache.Editor editor = mDiskLruCache.edit(toInternalKey(responseKey));
        try {
            return new CacheOutputStream(new BufferedOutputStream(editor.newOutputStream(InputStreamEntry.VALUE_IDX)), editor);
        }
        catch (IOException e) {
            editor.abort();
            throw e;
        }
    }

    private String toInternalKey(String responseKey) {
        return sha256(responseKey);
    }

    private String sha256(String responseKey) {
        try {
            MessageDigest m = MessageDigest.getInstance("SHA256");
            m.update(responseKey.getBytes("UTF-8"));
            byte[] digest = m.digest();
            BigInteger bigInt = new BigInteger(1, digest);
            return bigInt.toString(16);
        }
        catch (NoSuchAlgorithmException e) {
            throw new AssertionError();
        }
        catch (UnsupportedEncodingException e) {
            throw new AssertionError();
        }
    }
}
