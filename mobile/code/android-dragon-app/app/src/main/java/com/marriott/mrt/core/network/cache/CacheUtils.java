package com.marriott.mrt.core.network.cache;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.MultiStatus;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequest;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.v10.core.locale.LocaleManager;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Created by amykich on 6/20/17.
 */

public class CacheUtils {

    private static final String TAG = CacheUtils.class.getSimpleName();
    private static final String NAME_INCLUDE = "include";
    private static final String NAME_STATUS = "multiStatus";
    private static final String NAME_NULL_VALUE = "null";

    /**
     * Generate a unique key for the given {@link NetworkRequest}
     *
     * @param networkRequest
     *         the {@link NetworkRequest} to generate a key for
     *
     * @return a unique key generated from the given request. This key consists of the base URL of
     * the request, the class name of the request, and any network params excluding includes.
     */
    public static String getResponseKey(NetworkRequest networkRequest) {
        if (networkRequest == null) {
            return null;
        }

        String responseKey = null;

        try {
            NetworkParams networkParams = networkRequest.getNetworkParams();
            String networkParamsString = null;
            if (networkParams != null) {
                // remove includes from request's NetworkParams String
                networkParamsString = networkParams.toJson();
                JSONObject jsonObject = new JSONObject(networkParamsString);
                if (jsonObject.has(NAME_INCLUDE)) {
                    jsonObject.remove(NAME_INCLUDE);
                    networkParamsString = jsonObject.toString();
                }
            }

            responseKey = networkRequest.getServicesBaseUrl()
                          + "|" + networkRequest.getClass()
                          + "|" + networkParamsString
                          + "|" + LocaleManager.getINSTANCE().getApplicationLocale().getLanguage()
                          + "|" + networkRequest.getLocalVersion();
        }
        catch (Exception e) {
            TLogger.e(TAG, "Exception removing includes from request for key", e);
        }

        return responseKey;
    }

    /**
     * Get a String array of all of the 'include' parameters specified in the given {@link
     * NetworkRequest} or null if none are found.
     *
     * @param networkRequest
     *         the {@link NetworkRequest} to parse for 'include' parameters.
     *
     * @return a String array of all 'include' parameters specified in the given {@link
     * NetworkRequest} or null if none are found.
     */
    public static String[] getIncludes(NetworkRequest networkRequest) {
        if (networkRequest != null && networkRequest.getNetworkParams() != null) {
            try {
                JSONObject networkParamsJSONObject = new JSONObject(networkRequest
                        .getNetworkParams().toJson());
                if (networkParamsJSONObject.has(NAME_INCLUDE)) {
                    return networkParamsJSONObject
                            .getString(NAME_INCLUDE).split(",");
                }
            }
            catch (JSONException e) {
                TLogger.e(TAG, "Issue parsing JSON when getting includes from request.", e);
            }
        }

        return null;
    }

    /**
     * Check if the provided {@link NetworkResponse} has all of the includes specified.
     *
     * @param networkResponse
     *         the {@link NetworkResponse} to check for includes
     * @param requestedIncludes
     *         the includes to check for
     *
     * @return true if the provided {@link NetworkResponse} has all of the specified includes
     */
    static boolean responseHasAllIncludes(NetworkResponse networkResponse, String[] requestedIncludes) {

        if (requestedIncludes != null) {
            for (String requestedInclude : requestedIncludes) {
                if (!networkResponse.hasInclude(requestedInclude)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Merge includes from two {@link NetworkResponse} objects together. This will merge all
     * includes from networkResponse into cachedResponse and return the updated cachedResponse
     * containing all of the includes. If a conflict occurs, the fresh include from networkResponse
     * will overwrite the conflicting include in cachedResponse. If a conflict occurs between an
     * include and a multiStatus list element, only the freshest of the two will be kept in cache.
     *
     * @param networkResponse
     *         the new {@link NetworkResponse}
     * @param cachedResponse
     *         the cached {@link NetworkResponse}
     *
     * @return The resulting merged {@link NetworkResponse} containing all includes
     */
    static NetworkResponse mergeResponseIncludes(NetworkResponse networkResponse,
            NetworkResponse cachedResponse) {

        if (networkResponse != null && cachedResponse != null) {
            String responseJsonString = networkResponse.toJson();
            String cachedJsonString = cachedResponse.toJson();

            try {
                JSONObject responseJSONObject = new JSONObject(responseJsonString);
                JSONObject cachedJSONObject = new JSONObject(cachedJsonString);

                // remove any includes and multiStatus items that conflict
                removeConflictingMultiStatusIncludes(responseJSONObject, cachedJSONObject);

                // merge multiStatus elements from response and cache
                mergeMultiStatusLists(responseJSONObject, cachedJSONObject);

                // add elements from the cache that weren't in the response to the merged JSON object
                Iterator it = cachedJSONObject.keys();
                String key;
                Object value;
                while (it.hasNext()) {
                    key = (String) it.next();
                    if (responseJSONObject.has(key)) {
                        value = responseJSONObject.opt(key);
                        if (value == null || StringUtils.equals(NAME_NULL_VALUE, value.toString())) {
                            // element missing from response - put whatever value is in cached response
                            responseJSONObject.put(key, cachedJSONObject.opt(key));
                        }
                    }
                    else {
                        // element missing from response - put whatever value is in cached response
                        responseJSONObject.put(key, cachedJSONObject.opt(key));
                    }
                }

                // set networkResponse to be the merged combination of the new response and the
                // cached response
                networkResponse = GsonObject.fromJson(responseJSONObject.toString(),
                        networkResponse.getClass());
                networkResponse.setIncludesTimeOfResponseMap(cachedResponse.getIncludesTimeOfResponseMap());
            }
            catch (JSONException e) {
                TLogger.e(TAG, "Issue parsing JSON when merging response includes.", e);
            }
        }

        return networkResponse;
    }

    /**
     * Remove the specified include elements from the provided {@link NetworkResponse}. This will
     * also remove includes that are returned in a multiStatus list.
     *
     * @param networkResponse
     *         the response to remove includes from
     * @param responseClassType
     *         the class type of the response
     * @param includes
     *         the includes to remove from the {@link NetworkResponse}
     *
     * @return the updated {@link NetworkResponse} or null if no includes were removed.
     */
    static NetworkResponse removeResponseIncludes(NetworkResponse networkResponse,
            Class<? extends NetworkResponse> responseClassType, String[] includes) {
        if (networkResponse == null) {
            // can't remove includes from null response
            return null;
        }

        try {
            JSONObject responseJSONObject = new JSONObject(networkResponse.toJson());
            JSONArray multiStatusJSONArray;
            JSONObject multiStatusObject;
            Object multiStatusId;
            boolean modifiedCachedResponse = false;

            for (String requestInclude : includes) {
                if (requestInclude == null) {
                    // protection against bad data
                    continue;
                }

                if (responseJSONObject.has(requestInclude)) {
                    responseJSONObject.remove(requestInclude);
                    modifiedCachedResponse = true;
                }
                else {
                    // check multiStatus
                    multiStatusJSONArray = responseJSONObject.optJSONArray(NAME_STATUS);

                    if (multiStatusJSONArray != null) {
                        // found multiStatus element - check for include id
                        for (int y = 0; y < multiStatusJSONArray.length(); y++) {
                            multiStatusObject = multiStatusJSONArray.optJSONObject(y);
                            if (multiStatusObject != null) {
                                multiStatusId = multiStatusObject.opt(MultiStatus.KEY_ID);
                                if (multiStatusId != null && StringUtils.equals(
                                        requestInclude, multiStatusId.toString())) {
                                    // found include in multiStatus element
                                    multiStatusJSONArray.remove(y);
                                    responseJSONObject.put(NAME_STATUS,
                                            multiStatusJSONArray);
                                    modifiedCachedResponse = true;
                                    break;
                                }
                            }
                        }
                    }
                }
            }

            if (modifiedCachedResponse) {
                // one or more of the includes specified was removed from the response
                return GsonObject.getGson().fromJson(responseJSONObject.toString(), responseClassType);
            }

        }
        catch (JSONException e) {
            TLogger.e(TAG, "Issue parsing JSON when getting response from cache.", e);
        }

        // no includes removed
        return null;
    }

    /**
     * Removes any include and multiStatus items that conflict, keeping the freshest item. For
     * example, if the response has an 'include' element that is also in the cached multiStatus
     * list, it will be removed from the cached multiStatus list.
     *
     * @param responseJSONObject
     *         {@link JSONObject} making up the new {@link NetworkResponse}.
     * @param cachedJSONObject
     *         {@link JSONObject} making up the cached {@link NetworkResponse}.
     */
    private static void removeConflictingMultiStatusIncludes(JSONObject responseJSONObject,
            JSONObject cachedJSONObject) throws JSONException {

        // remove any cached includes that are in the response multiStatus items
        JSONArray multiStatusJSONArray = responseJSONObject.optJSONArray(
                NAME_STATUS);
        JSONObject multiStatusObject;
        Object multiStatusId;
        if (multiStatusJSONArray != null) {
            // response has multiStatus
            for (int x = 0; x < multiStatusJSONArray.length(); x++) {
                multiStatusObject = multiStatusJSONArray.optJSONObject(x);
                if (multiStatusObject != null) {
                    multiStatusId = multiStatusObject.opt(MultiStatus.KEY_ID);
                    if (multiStatusId != null
                        && cachedJSONObject.has(multiStatusId.toString())) {
                        // remove cached include that is in response multiStatus
                        cachedJSONObject.remove(multiStatusId.toString());
                    }
                }
            }
        }

        // remove any cached multiStatus items that are in the response includes
        multiStatusJSONArray = cachedJSONObject.optJSONArray(
                NAME_STATUS);

        if (multiStatusJSONArray != null) {
            // cache has multiStatus
            boolean removedMultiStatusItem = false;
            Object value;
            List<Integer> removeIndexList = new ArrayList<>();
            for (int y = 0; y < multiStatusJSONArray.length(); y++) {
                multiStatusObject = multiStatusJSONArray.optJSONObject(y);
                if (multiStatusObject != null) {
                    multiStatusId = multiStatusObject.opt(MultiStatus.KEY_ID);
                    if (multiStatusId != null) {
                        value = responseJSONObject.opt(multiStatusId.toString());
                        if (value != null && !StringUtils.equals(NAME_NULL_VALUE, value.toString())) {
                            // remove cached multiStatus item that is in response includes
                            removeIndexList.add(y);
                            removedMultiStatusItem = true;
                        }
                    }
                }
            }
            for (Integer removeIndex : removeIndexList) {
                // remove identified multiStatus items
                multiStatusJSONArray.remove(removeIndex);
            }
            if (removedMultiStatusItem) {
                cachedJSONObject.put(NAME_STATUS, multiStatusJSONArray);
            }
        }
    }

    /**
     * Merge the {@link MultiStatus} lists from the new {@link NetworkResponse} and the cached
     * {@link NetworkResponse}. If a conflict occurs, the item from the new API response will
     * overwrite the cached version.
     *
     * @param responseJSONObject
     *         {@link JSONObject} making up the new {@link NetworkResponse}.
     * @param cachedJSONObject
     *         {@link JSONObject} making up the cached {@link NetworkResponse}.
     *
     * @throws JSONException
     */
    private static void mergeMultiStatusLists(JSONObject responseJSONObject,
            JSONObject cachedJSONObject) throws JSONException {
        // merge multiStatus elements from response and cache
        JSONArray multiStatusJSONArray = responseJSONObject.optJSONArray(
                NAME_STATUS);
        if (multiStatusJSONArray == null) {
            // no multiStatus in response - just use cached multiStatus
            multiStatusJSONArray = cachedJSONObject.optJSONArray(
                    NAME_STATUS);
        }
        else {
            // merge cached multiStatus into response multiStatus
            JSONArray cachedMultiStatusJSONArray = cachedJSONObject.optJSONArray(
                    NAME_STATUS);

            if (cachedMultiStatusJSONArray != null) {
                boolean addToMultiStatus;
                JSONObject cachedMultiStatusObject;
                Object cachedMultiStatusId;
                JSONObject multiStatusObject;
                Object multiStatusId;
                JSONArray responseMultiStatusJSONArray = new JSONArray(
                        multiStatusJSONArray.toString());

                for (int x = 0; x < cachedMultiStatusJSONArray.length(); x++) {
                    addToMultiStatus = true;
                    // get cached multiStatusId
                    cachedMultiStatusObject = cachedMultiStatusJSONArray.optJSONObject(x);

                    if (cachedMultiStatusObject != null) {
                        cachedMultiStatusId = cachedMultiStatusObject.opt(MultiStatus.KEY_ID);

                        if (cachedMultiStatusId != null) {
                            for (int y = 0; y < responseMultiStatusJSONArray.length(); y++) {
                                // get response multiStatusId
                                multiStatusObject = responseMultiStatusJSONArray.optJSONObject(y);

                                // compare cached and and response multiStatusId's
                                if (multiStatusObject != null) {
                                    multiStatusId = multiStatusObject.opt(MultiStatus.KEY_ID);
                                    if (multiStatusId != null && StringUtils.equals(
                                            cachedMultiStatusId.toString(),
                                            multiStatusId.toString())) {
                                        // found matching include id's in response and cache
                                        addToMultiStatus = false;
                                        break;
                                    }
                                }
                            }
                        }
                        else {
                            // protect against bad data
                            addToMultiStatus = false;
                        }
                    }
                    else {
                        // protect against bad data
                        addToMultiStatus = false;
                    }

                    // check set flag and add
                    if (addToMultiStatus) {
                        multiStatusJSONArray.put(cachedMultiStatusObject);
                    }
                }
            }
        }

        responseJSONObject.put(NAME_STATUS, multiStatusJSONArray);
    }
}
