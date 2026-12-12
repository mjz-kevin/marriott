package com.marriott.mrt.core.network.services.contents.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.Data;
import com.marriott.mrt.core.network.response.NetworkResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by amykich on 9/16/16.
 */
public class LookupTypeResponse extends NetworkResponse implements Parcelable {

    @SerializedName("label")
    private String label;

    @SerializedName("data")
    private List<Data> data = new ArrayList<>();

    public LookupTypeResponse() {
    }

    private LookupTypeResponse(Parcel in) {
        super(in);
        label = in.readString();
        in.readList(data, Data.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        super.writeToParcel(parcel, flags);
        parcel.writeString(label);
        parcel.writeList(data);
    }

    public static final Creator<LookupTypeResponse> CREATOR = new Creator<LookupTypeResponse>() {
        @Override
        public LookupTypeResponse createFromParcel(Parcel in) {
            return new LookupTypeResponse(in);
        }

        @Override
        public LookupTypeResponse[] newArray(int size) {
            return new LookupTypeResponse[size];
        }
    };
}
