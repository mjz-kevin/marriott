package com.marriott.mrt.core.network.response;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.CallSuper;

import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.cache.CacheManager;
import com.marriott.mrt.core.network.request.NetworkRequest;

/**
 * Base class to hold response data for 'include' elements of network calls made by {@link
 * NetworkRequest} objects. All 'include' response objects should extend from this class. This
 * enables {@link CacheManager} to support individual caching of the 'include' request's responses.
 *
 * @author Andrew Mykich
 */
public abstract class IncludeResponse extends GsonObject implements Parcelable {

    public IncludeResponse() {
    }

    protected IncludeResponse(Parcel in) {
    }

    @CallSuper
    @Override
    public int describeContents() {
        return 0;
    }

    @CallSuper
    @Override
    public void writeToParcel(Parcel parcel, int flags) {
    }
}