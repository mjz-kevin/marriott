package com.marriott.mrt.core.network.services.guests.response;

import android.os.Parcel;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;

/**
 * Created by M1039916 on 4/12/2017.
 */

public class PostGuestsResponse extends NetworkResponse {

    @SerializedName("id")
    private String mGuestId;

    public PostGuestsResponse(){

    }

    protected PostGuestsResponse(Parcel in) {
        super(in);
        mGuestId = in.readString();
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(mGuestId);
    }

    public static final Creator<PostGuestsResponse> CREATOR =
            new Creator<PostGuestsResponse>() {
                @Override
                public PostGuestsResponse createFromParcel(Parcel in) {
                    return new PostGuestsResponse(in);
                }

                @Override
                public PostGuestsResponse[] newArray(int size) {
                    return new PostGuestsResponse[size];
                }
            };

    public String getGuestId() {
        return mGuestId;
    }
}
