package com.marriott.mrt.core.network.services.common.models.trips;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by vjoy121 (Vimal Joy) on 4/26/2017.
 */

public class Guest extends GsonObject implements Parcelable {

    @SerializedName("estimatedTimeOfArrival")
    private String estimatedTimeOfArrival;

    @SerializedName("estimatedTimeOfDeparture")
    private String estimatedTimeOfDeparture;

    public static final Creator<Guest> CREATOR = new Creator<Guest>() {
        @Override
        public Guest createFromParcel(Parcel in) {
            return new Guest(in);
        }

        @Override
        public Guest[] newArray(int size) {
            return new Guest[size];
        }
    };

    public Guest(Parcel in) {
        estimatedTimeOfArrival = in.readString();
        estimatedTimeOfDeparture = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(estimatedTimeOfArrival);
        parcel.writeString(estimatedTimeOfDeparture);
    }

    public Guest(String estimatedTimeOfArrival, String estimatedTimeOfDeparture) {
        this.estimatedTimeOfArrival = estimatedTimeOfArrival;
        this.estimatedTimeOfDeparture = estimatedTimeOfDeparture;
    }

    public String getEstimatedTimeOfArrival() {
        return estimatedTimeOfArrival;
    }

    public void setEstimatedTimeOfArrival(String estimatedTimeOfArrival) {
        this.estimatedTimeOfArrival = estimatedTimeOfArrival;
    }

    public String getEstimatedTimeOfDeparture() {
        return estimatedTimeOfDeparture;
    }

    public void setEstimatedTimeOfDeparture(String estimatedTimeOfDeparture) {
        this.estimatedTimeOfDeparture = estimatedTimeOfDeparture;
    }
}
