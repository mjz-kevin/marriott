package com.marriott.mrt.core.network.services.carts.patch.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.marriott.mrt.core.network.services.carts.post.response.PostCartsResponse;

/**
 * Created by vjoy121 on 10/08/19.
 */
public class ExtendCartSessionResponse extends PostCartsResponse implements Parcelable {

    public ExtendCartSessionResponse() {
    }

    protected ExtendCartSessionResponse(Parcel in) {
        super(in);
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
    }

    public static final Creator<ExtendCartSessionResponse> CREATOR =
            new Creator<ExtendCartSessionResponse>() {
                @Override
                public ExtendCartSessionResponse createFromParcel(Parcel in) {
                    return new ExtendCartSessionResponse(in);
                }

                @Override
                public ExtendCartSessionResponse[] newArray(int size) {
                    return new ExtendCartSessionResponse[size];
                }
            };
}