package com.marriott.mrt.core.network.services.inputs.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.inputs.common.models.Attraction;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 8/11/16.
 */
public class AttractionsResponse extends NetworkResponse implements Parcelable {

    @SerializedName("attractions")
    private List<Attraction> attractions = new ArrayList<>();

    @SerializedName("total")
    private Integer total;

    public AttractionsResponse() {
    }

    private AttractionsResponse(Parcel in) {
        super(in);
        in.readList(attractions, Attraction.class.getClassLoader());
        total = (Integer) in.readValue(Integer.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        super.writeToParcel(parcel, flags);
        parcel.writeList(attractions);
        parcel.writeValue(total);
    }

    public static final Creator<AttractionsResponse> CREATOR = new Creator<AttractionsResponse>() {
        @Override
        public AttractionsResponse createFromParcel(Parcel in) {
            return new AttractionsResponse(in);
        }

        @Override
        public AttractionsResponse[] newArray(int size) {
            return new AttractionsResponse[size];
        }
    };

    public List<Attraction> getAttractions() {
        return attractions;
    }

    public Integer getTotal() {
        return total;
    }
}
