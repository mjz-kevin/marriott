package com.marriott.mrt.core.network.request;

import com.marriott.mrt.core.config.AppConstants;

/**
 * Base request builder class used for common request parameters.
 * <p/>
 * Created by Jack Hughes (thugh530) on 2/23/16.
 */
public abstract class BaseNetworkRequestBuilder<T extends BaseNetworkRequestBuilder> {
    protected String senderTag;
    protected NetworkRequest.Priority priority;
    protected Boolean isAsync;
    protected Boolean cacheResponse;
    protected long cacheExpiration = AppConstants.CACHE_EXPIRATION_NOW;
    protected long updateCacheExpiration = AppConstants.CACHE_EXPIRATION_NONE;

    public BaseNetworkRequestBuilder() {
    }

    /**
     * @param networkRequestSender
     *
     * @deprecated {@link NetworkRequestSender} is no longer used as Loader implementation is being
     * deprecated
     */
    @Deprecated
    public BaseNetworkRequestBuilder(NetworkRequestSender networkRequestSender) {
        this();
        this.senderTag = networkRequestSender != null ? networkRequestSender.getSenderTag() : null;
    }

    /**
     * [OPTIONAL] Set a priority on the request. This is only necessary if there are multiple
     * requests being queued and sent at once. The requests will be sent in order, depending on
     * their priority level. By default requests are set to {@code Priority.NORMAL}.
     *
     * @param priority
     *         the {@link com.marriott.mrt.core.network.request.NetworkRequest.Priority}
     *
     * @return
     */
    public T setPriority(NetworkRequest.Priority priority) {
        this.priority = priority;
        return getThis();
    }

    /**
     * [OPTIONAL] Set if the request should be run asynchronously, and process requests at the same
     * time. By default requests are run synchronously, blocking the next request until it
     * completes.
     * <p/>
     * Note: All network requests occur off the of the main UI thread, this setting simply affects
     * whether subsequent requests will be blocked or not.
     *
     * @param isAsync
     *         if the request should be asynchronous, otherwise it is synchronous
     *
     * @deprecated - 10.0 - async is no longer used and will always default to true to support EAPI
     * calls in the 10.0 architecture
     *
     * @return
     */
    @Deprecated
    public T setIsAsync(Boolean isAsync) {
        this.isAsync = isAsync;
        return getThis();
    }

    /**
     * [OPTIONAL] Set if the response should be cached
     *
     * @param cacheResponse
     *         true if the response should be cached, false otherwise
     *
     * @return
     */
    public T setCacheResponse(Boolean cacheResponse) {
        this.cacheResponse = cacheResponse;
        return getThis();
    }

    /**
     * [OPTIONAL] Set if a cached response should be returned if it isn't too old.
     *
     * @param cacheExpiration
     *         the maximum age a cached response will be considered valid
     *
     * @return
     */
    public T setCacheExpiration(long cacheExpiration) {
        this.cacheExpiration = cacheExpiration;
        return getThis();
    }

    /**
     * [OPTIONAL] Set if a cached response should be updated if it's too old.
     *
     * @param updateCacheExpiration
     *         the maximum age a cached response will be considered fresh. If the cached response is
     *         older than this, a network call will update it in the background.
     *
     * @return
     */
    public T setUpdateCacheExpiration(long updateCacheExpiration) {
        this.updateCacheExpiration = updateCacheExpiration;
        return getThis();
    }

    /**
     * [OPTIONAL] Change the {@link NetworkRequestSender} used by this request. Setting this to null
     * means you do not want to handle the response. The response will not be added to the response
     * queue and the handleNetworkResponse callback won't be called.
     *
     * @param networkRequestSender
     *         The {@link NetworkRequestSender} used to identify the sender of this request, or null
     *         if you do not want to handle the response.
     *
     * @return
     */
    public T setNetworkRequestSender(NetworkRequestSender networkRequestSender) {
        this.senderTag = networkRequestSender != null ? networkRequestSender.getSenderTag() : null;
        return getThis();
    }

    protected abstract T getThis();

    public abstract NetworkRequest build();
}
