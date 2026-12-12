package com.marriott.mrt.core.network.response;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.config.AppConstants;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.cache.CacheManager;
import com.marriott.mrt.core.network.request.NetworkRequest;
import com.marriott.mrt.core.util.CollectionUtils;
import com.marriott.mrt.core.util.StringConstants;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Base class to hold response data from network calls made by {@link NetworkRequest} objects. All
 * response objects should extend from this class.
 *
 * @author Steven Byle
 */
public class NetworkResponse extends GsonObject implements Parcelable {

    public static final String MESSAGE_TYPE_USER = "user";
    public static final String MESSAGE_TYPE_APP_ERROR = "app_error";

    // Populated while parsing if the response failed
    @SerializedName("messages")
    private List<Message> messages = new ArrayList<>();

    // Added to the response after parsing
    @SerializedName("httpStatusCode")
    private Integer httpStatusCode;

    // Added to the response after parsing
    @SerializedName("eTag")
    private String eTag;

    // Added to the response after parsing
    @SerializedName("lastModified")
    private String lastModified;

    // Added to the response after parsing
    @SerializedName("X-Requested-By")
    private String XRequestedBy;

    // Added to the response after parsing before caching
    @SerializedName("timeOfResponse")
    private Long timeOfResponse;

    @SerializedName("requestTag")
    private String requestTag = StringConstants.EMPTY_STRING;

    // Added to the response after parsing - set to true if returned by CacheManager
    @SerializedName("fromCache")
    private boolean fromCache;

    // Added to the response after parsing - indicates the time of response for each 'include' element
    @SerializedName("includesTimeOfResponseMap")
    private HashMap<String, Long> includesTimeOfResponseMap = new HashMap<>(0);

    // Added to the response after fetching from CacheManager - indicates what 'include' elements were requested
    @SerializedName("requestedIncludesMap")
    private String[] requestedIncludes = new String[0];

    @SerializedName("message")
    private String message;

    @SerializedName("errors")
    private Object errors;

    @SerializedName("url")
    private String url;

    @SerializedName("responseComplete")
    private boolean responseComplete = true;

    @SerializedName("additionalResponseData")
    private Object additionalResponseData;

    public NetworkResponse() {
    }

    protected NetworkResponse(Parcel in) {
        in.readList(messages, Message.class.getClassLoader());
        httpStatusCode = (Integer) in.readValue(Integer.class.getClassLoader());
        eTag = in.readString();
        lastModified = in.readString();
        XRequestedBy = in.readString();
        timeOfResponse = (Long) in.readValue(Long.class.getClassLoader());
        requestTag = in.readString();
        includesTimeOfResponseMap = (HashMap<String, Long>) CollectionUtils.mapFromBundleLong(
                in.readBundle(Bundle.class.getClassLoader()));
        requestedIncludes = in.createStringArray();
        message = in.readString();
        errors = in.readValue(Object.class.getClassLoader());
        url = in.readString();
        responseComplete = in.readByte() == 1;
    }

    @CallSuper
    @Override
    public int describeContents() {
        return 0;
    }

    @CallSuper
    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeList(messages);
        parcel.writeValue(httpStatusCode);
        parcel.writeString(eTag);
        parcel.writeString(lastModified);
        parcel.writeString(XRequestedBy);
        parcel.writeValue(timeOfResponse);
        parcel.writeString(requestTag);
        if (includesTimeOfResponseMap == null) {
            includesTimeOfResponseMap = new HashMap<>(0);
        }
        parcel.writeBundle(CollectionUtils.mapToBundleLong(includesTimeOfResponseMap));
        parcel.writeStringArray(requestedIncludes);
        parcel.writeString(message);
        parcel.writeValue(errors);
        parcel.writeString(url);
        parcel.writeByte((byte) (responseComplete ? 1 : 0));
    }

    public static final Creator<NetworkResponse> CREATOR = new Creator<NetworkResponse>() {
        @Override
        public NetworkResponse createFromParcel(Parcel in) {
            return new NetworkResponse(in);
        }

        @Override
        public NetworkResponse[] newArray(int size) {
            return new NetworkResponse[size];
        }
    };

    /**
     * This method is deprecated.
     * <p>
     * It was previously used as a way to get an array of all include elements in a response so that
     * the time of response of each could be checked for expiration. This implementation has now
     * been changed to now use the "includesTimeOfResponseMap" variable that is populated before the
     * response is written into cache. This is more efficient, requires less boilerplate code, and
     * solves some caching issues. Once the new solution is stable we can remove this method and all
     * override versions.
     * <p>
     * If the {@link NetworkResponse} implementation contains any {@link IncludeResponse} objects,
     * override this method to return all of them. This is required for {@link CacheManager} to
     * support individual caching of the {@link IncludeResponse} objects.
     *
     * @return
     */
    @Deprecated
    public IncludeResponse[] getIncludeResponses() {
        return null;
    }

    @NonNull
    public List<Message> getFailureMessages() {
        return messages;
    }

    /**
     * @return the httpStatusCode
     */
    public Integer getHttpStatusCode() {
        return httpStatusCode;
    }

    /**
     * @return the If-Match ETag for this response if there is one
     */
    @Nullable
    public String getETag() {
        return eTag;
    }

    /**
     * @return the Last-Modified header value for this response if there is one
     */
    public String getLastModified() {
        return lastModified;
    }

    public String getXRequestedBy() {
        return XRequestedBy;
    }

    public Long getTimeOfResponse() {
        return timeOfResponse;
    }

    public boolean isFromCache() {
        return fromCache;
    }

    public boolean hasInclude(String includeName) {
        if (includeName == null) {
            return true;
        }

        if (includesTimeOfResponseMap != null && includesTimeOfResponseMap.containsKey(includeName)) {
            return true;
        }

        return false;
    }

    public HashMap<String, Long> getIncludesTimeOfResponseMap() {
        return includesTimeOfResponseMap;
    }

    /**
     * @param httpStatusCode
     *         the httpStatusCode to set
     */
    public void setHttpStatusCode(Integer httpStatusCode) {
        this.httpStatusCode = httpStatusCode;
    }

    /**
     * @param eTag
     *         the If-Match ETag for this response if there is one
     */
    public void setETag(String eTag) {
        this.eTag = eTag;
    }

    /**
     * @param lastModified
     *         the Last-Modified header for this response if there is one
     */
    public void setLastModified(String lastModified) {
        this.lastModified = lastModified;
    }

    public void setXRequestedBy(String xRequestedBy) {
        this.XRequestedBy = xRequestedBy;
    }

    /**
     *
     */
    public void setTimeOfResponse() {
        this.timeOfResponse = System.currentTimeMillis();
    }

    public void setRequestURL(String url) {
        this.url = url;
    }

    public void setResponseComplete(boolean responseComplete) {
        this.responseComplete = responseComplete;
    }

    /**
     * Retrieve the {@link Object} with data to be processed as part of this {@link NetworkResponse}
     *
     */
    public Object getAdditionalResponseData() {
        return additionalResponseData;
    }

    /**
     * Set an {@link Object} with data to be processed as part of this {@link NetworkResponse}
     *
     * @param additionalResponseData
     */
    public void setAdditionalResponseData(Object additionalResponseData) {
        this.additionalResponseData = additionalResponseData;
    }

    /**
     * @return if the status code was successful
     */
    public boolean isHttpStatusCodeSuccess() {
        return HttpResponseStatus.isHttpStatusCodeSuccess(httpStatusCode);
    }

    /**
     * @return the response expiration time
     */
    public boolean hasResponseExpired(long maxTime) {
        if (maxTime != AppConstants.CACHE_EXPIRATION_NONE
            && (timeOfResponse == null || timeOfResponse + maxTime < System.currentTimeMillis())) {
            // the NetworkResponse timeOfResponse is updated each time a response is received
            // if this is too old, we know any requested 'includes' will also be too old
            return true;
        }

        if (requestedIncludes != null && includesTimeOfResponseMap != null) {
            for (String requestedInclude : requestedIncludes) {
                Long includeTimeOfResponse = includesTimeOfResponseMap.get(requestedInclude);
                if (includeTimeOfResponse == null
                    || (maxTime != AppConstants.CACHE_EXPIRATION_NONE &&
                        includeTimeOfResponse + maxTime < System.currentTimeMillis())) {
                    // one of the requested includes is missing or is too old
                    return true;
                }
            }
        }

        return false;
    }

    public void setFromCache(boolean fromCache, String[] requestedIncludes) {
        this.fromCache = fromCache;
        this.requestedIncludes = requestedIncludes;
    }

    public void setIncludeTimeOfResponse(String includeName, Long timeOfResponse) {
        if (includesTimeOfResponseMap == null) {
            includesTimeOfResponseMap = new HashMap<>();
        }

        if (timeOfResponse == null) {
            includesTimeOfResponseMap.remove(includeName);
        }
        else {
            includesTimeOfResponseMap.put(includeName, timeOfResponse);
        }
    }

    public void setIncludesTimeOfResponseMap(HashMap<String, Long> includesTimeOfResponseMap) {
        this.includesTimeOfResponseMap = includesTimeOfResponseMap;
    }

    @Nullable
    public String getRequestTag() {
        return requestTag;
    }

    public void setRequestTag(String requestTag) {
        this.requestTag = requestTag;
    }

    @Nullable
    public String getMessage() {
        return message;
    }

    public Object getErrors() {
        return errors;
    }

    @Nullable
    public String getUserFailureMessage() {
        if (getFailureMessages() != null
            && !getFailureMessages().isEmpty()) {
            // don't have any results - display error screen
            List<Message> messages = getFailureMessages();
            for (Message messageObj : messages) {
                if (messageObj != null && StringUtils.equalsIgnoreCase(messageObj.getType(), NetworkResponse.MESSAGE_TYPE_USER)) {
                    return messageObj.getMessage();
                }
            }
        }
        return null;
    }

    @Nullable
    public Message getUserFailureMessageObject() {
        if (getFailureMessages() != null
            && !getFailureMessages().isEmpty()) {
            List<Message> messages = getFailureMessages();
            for (Message messageObj : messages) {
                if (messageObj != null && StringUtils.equalsIgnoreCase(messageObj.getType(), NetworkResponse.MESSAGE_TYPE_USER)) {
                    return messageObj;
                }
            }
        }
        return null;
    }

    @Nullable
    public String getAppErrorMessage() {
        if (getFailureMessages() != null
            && !getFailureMessages().isEmpty()) {
            // don't have any results - display error screen
            List<Message> messages = getFailureMessages();
            for (Message messageObj : messages) {
                if (messageObj != null && StringUtils.equalsIgnoreCase(messageObj.getType(), MESSAGE_TYPE_APP_ERROR)) {
                    return messageObj.getMessage();
                }
            }
        }
        return null;
    }

    public String getRequestUrl() {
        return url;
    }

    public boolean isResponseComplete() {
        return responseComplete;
    }
}
