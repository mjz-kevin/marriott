package com.marriott.mrt.core.network.services.trips.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.common.models.Conversions;

public class ConversionsResponse extends NetworkResponse implements Parcelable {

    @SerializedName("conversions")
    private Conversions conversions;

    public ConversionsResponse() {
    }

    private ConversionsResponse(Parcel in) {
        super(in);
        conversions = in.readParcelable(Conversions.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeParcelable(conversions, flags);
    }

    public static final Creator<ConversionsResponse> CREATOR = new Creator<ConversionsResponse>() {
        @Override
        public ConversionsResponse createFromParcel(Parcel in) {
            return new ConversionsResponse(in);
        }

        @Override
        public ConversionsResponse[] newArray(int size) {
            return new ConversionsResponse[size];
        }
    };

    public Conversions getConversions() {
        return conversions;
    }
}
